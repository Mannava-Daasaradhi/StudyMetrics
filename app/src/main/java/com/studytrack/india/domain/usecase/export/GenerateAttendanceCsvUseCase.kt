package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.util.CsvExporter
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.domain.model.AttendanceCsvRow
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

class GenerateAttendanceCsvUseCase @Inject constructor(
    private val attendanceRepo: AttendanceRecordRepository,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val csvExporter: CsvExporter,
    private val exportPaths: ExportPaths,
    private val exportNamer: ExportNamer,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(start: LocalDate, end: LocalDate): ExportResult = withContext(io) {
        if (start > end || end > clock.today()) return@withContext ExportResult.InvalidRange

        runCatching {
            val records = attendanceRepo.observeInRange(start, end).first()
            if (records.isEmpty()) return@withContext ExportResult.NoData

            val subjectsById = subjectRepo.observeAll().first().associateBy { it.id }
            val slotsById = slotRepo.observeAll().first().associateBy { it.id }
            val postingsById = postingRepo.observeAll().first().associateBy { it.id }

            val rows = records
                .sortedWith(compareBy({ it.date }, { slotsById[it.slotId]?.startTime }))
                .map { rec ->
                    val subj = subjectsById[rec.subjectId]
                    val slot = rec.slotId?.let { slotsById[it] }
                    val posting = rec.postingId?.let { postingsById[it] }
                    AttendanceCsvRow(
                        date = rec.date.format(IstFormatters.ISO_DATE),
                        subjectCode = subj?.code.orEmpty(),
                        subjectName = subj?.name.orEmpty(),
                        slotDay = slot?.dayOfWeek?.name.orEmpty(),
                        slotStart = slot?.startTime?.toString().orEmpty(),
                        slotEnd = slot?.endTime?.toString().orEmpty(),
                        postingDept = posting?.department.orEmpty(),
                        status = rec.status.name,
                        markedSource = rec.markedSource.name,
                        hoursAttended = rec.hoursAttended?.let { "%.1f".format(it) }.orEmpty(),
                        notes = rec.notes.orEmpty()
                    ).toArray()
                }

            val file = exportPaths.fileFor(
                exportNamer.name(ExportType.ATTENDANCE_CSV, start, end)
            )
            csvExporter.write(file, AttendanceCsvRow.HEADERS, rows)

            ExportResult.Success(
                ExportFile(
                    absolutePath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(file.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = ExportType.ATTENDANCE_CSV
                )
            )
        }.getOrElse { t ->
            crashReporter.recordCrash(t, "export.csv.attendance")
            when {
                t is IOException && t.message?.contains("No space", true) == true ->
                    ExportResult.StorageFull
                t is IOException -> ExportResult.WriteFailed
                else -> ExportResult.Error(t.message ?: "CSV export failed")
            }
        }
    }
}
