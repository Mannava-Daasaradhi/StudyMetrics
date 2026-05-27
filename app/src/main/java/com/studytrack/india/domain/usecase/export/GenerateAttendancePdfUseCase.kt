package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.core.util.PdfExporter
import com.studytrack.india.domain.model.AttendancePdfModel
import com.studytrack.india.domain.model.AttendancePdfPosting
import com.studytrack.india.domain.model.AttendancePdfRecord
import com.studytrack.india.domain.model.AttendancePdfSubject
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.PillarSummary
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.CalculatePillarAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.CalculatePostingProgressUseCase
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.ZonedDateTime
import javax.inject.Inject

class GenerateAttendancePdfUseCase @Inject constructor(
    private val getActivePeriod: GetActivePeriodUseCase,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val calcSubject: CalculateSubjectAttendanceUseCase,
    private val calcPillar: CalculatePillarAttendanceUseCase,
    private val calcPosting: CalculatePostingProgressUseCase,
    private val appSettings: AppSettingsRepository,
    private val pdfExporter: PdfExporter,
    private val exportPaths: ExportPaths,
    private val exportNamer: ExportNamer,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(): ExportResult = withContext(io) {
        runCatching {
            val period = getActivePeriod().first()
                ?: return@withContext ExportResult.NoActivePeriod
            val settings = appSettings.observe().first()
                ?: return@withContext ExportResult.NoActivePeriod
            val subjects = subjectRepo.observeByPeriod(period.id).first()

            val pdfSubjects = subjects.map { s ->
                val summary = calcSubject(s.id)
                val records = attendanceRepo.observeBySubject(s.id).first()
                val slotsById = slotRepo.observeBySubject(s.id).first().associateBy { it.id }
                val postingProgress = calcPosting(s.id)

                AttendancePdfSubject(
                    code = s.code,
                    name = s.name,
                    held = summary?.totalHeld ?: 0,
                    attended = summary?.totalAttended ?: 0,
                    currentPercent = summary?.currentPercent ?: 0f,
                    maxAchievablePercent = summary?.maxAchievablePercent ?: 0f,
                    categoryStatus = summary?.status
                        ?: com.studytrack.india.core.model.AttendanceCategoryStatus.OK,
                    records = records.sortedBy { it.date }.map { rec ->
                        AttendancePdfRecord(
                            dateLabel = rec.date.format(IstFormatters.PRETTY_DATE),
                            slotLabel = labelFor(rec, slotsById),
                            statusLabel = rec.status.name,
                            markedSourceLabel = rec.markedSource.name,
                            notes = rec.notes
                        )
                    },
                    clinicalPostings = postingProgress.map { pp ->
                        AttendancePdfPosting(
                            department = pp.department,
                            hoursDone = pp.hoursDone,
                            minHours = pp.minHours,
                            hoursShort = pp.hoursShort
                        )
                    }
                )
            }

            val pillarList: List<PillarSummary> =
                if (settings.studentProfile == StudentProfile.MEDICAL) calcPillar()
                else emptyList()
            val theoryP = pillarList.find { it.pillar == PillarSummary.Pillar.THEORY }
            val practicalP = pillarList.find { it.pillar == PillarSummary.Pillar.PRACTICAL }
            val clinicalP = pillarList.find { it.pillar == PillarSummary.Pillar.CLINICAL }

            val model = AttendancePdfModel(
                studentProfile = settings.studentProfile,
                studentProfileLabel = when (settings.studentProfile) {
                    StudentProfile.ENGINEERING -> "Engineering"
                    StudentProfile.MEDICAL -> "Medical (MBBS/BDS)"
                },
                periodName = period.name,
                attendanceThreshold = settings.attendanceThreshold.toInt(),
                generatedAtPretty = clock.now().format(IstFormatters.PRETTY_DATE_TIME),
                subjects = pdfSubjects,
                pillarHeld = pillarList.sumOf { it.totalHeld },
                pillarHeldTheory = theoryP?.totalHeld ?: 0,
                pillarAttendedTheory = theoryP?.totalAttended ?: 0,
                pillarPercentTheory = theoryP?.currentPercent ?: 0f,
                pillarHeldPractical = practicalP?.totalHeld ?: 0,
                pillarAttendedPractical = practicalP?.totalAttended ?: 0,
                pillarPercentPractical = practicalP?.currentPercent ?: 0f,
                pillarHeldClinical = clinicalP?.totalHeld ?: 0,
                pillarAttendedClinical = clinicalP?.totalAttended ?: 0,
                pillarPercentClinical = clinicalP?.currentPercent ?: 0f
            )

            val file = exportPaths.fileFor(exportNamer.name(ExportType.ATTENDANCE_PDF))
            pdfExporter.renderAttendancePdf(model, file)

            ExportResult.Success(
                ExportFile(
                    absolutePath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(file.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = ExportType.ATTENDANCE_PDF
                )
            )
        }.getOrElse { t ->
            crashReporter.recordCrash(t, "export.pdf.attendance")
            when {
                t is IOException && t.message?.contains("No space", true) == true ->
                    ExportResult.StorageFull
                t is IOException -> ExportResult.WriteFailed
                else -> ExportResult.Error(t.message ?: "PDF export failed")
            }
        }
    }

    private fun labelFor(
        rec: AttendanceRecord,
        slotsById: Map<Long, ClassSlot>
    ): String = when {
        rec.slotId != null -> {
            val slot = slotsById[rec.slotId]
            if (slot != null) {
                "${slot.dayOfWeek.shortLabel()} ${slot.startTime}–${slot.endTime}"
            } else "Slot deleted"
        }
        rec.postingId != null -> "Clinical posting"
        else -> "Ad-hoc"
    }
}

private fun java.time.DayOfWeek.shortLabel(): String = when (this) {
    java.time.DayOfWeek.MONDAY -> "Mon"
    java.time.DayOfWeek.TUESDAY -> "Tue"
    java.time.DayOfWeek.WEDNESDAY -> "Wed"
    java.time.DayOfWeek.THURSDAY -> "Thu"
    java.time.DayOfWeek.FRIDAY -> "Fri"
    java.time.DayOfWeek.SATURDAY -> "Sat"
    java.time.DayOfWeek.SUNDAY -> "Sun"
}
