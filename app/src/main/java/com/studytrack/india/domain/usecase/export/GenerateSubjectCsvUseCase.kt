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
import com.studytrack.india.domain.model.SubjectCsvRow
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import java.time.ZonedDateTime
import javax.inject.Inject

class GenerateSubjectCsvUseCase @Inject constructor(
    private val getActivePeriod: GetActivePeriodUseCase,
    private val subjectRepo: SubjectRepository,
    private val csvExporter: CsvExporter,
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
            val subjects = subjectRepo.observeByPeriod(period.id).first()
            if (subjects.isEmpty()) return@withContext ExportResult.NoData

            val rows = subjects.map { s ->
                SubjectCsvRow(
                    code = s.code,
                    name = s.name,
                    subjectType = s.subjectType?.name.orEmpty(),
                    medicalClassType = s.classType?.name.orEmpty(),
                    credits = s.credits.toString(),
                    teacherName = s.teacherName.orEmpty(),
                    department = s.department.orEmpty(),
                    minPostingHours = s.minPostingHours?.toString().orEmpty(),
                    ia1Date = s.internalAssessmentDate1?.format(IstFormatters.ISO_DATE).orEmpty(),
                    ia2Date = s.internalAssessmentDate2?.format(IstFormatters.ISO_DATE).orEmpty()
                ).toArray()
            }

            val file = exportPaths.fileFor(exportNamer.name(ExportType.SUBJECT_CSV))
            csvExporter.write(file, SubjectCsvRow.HEADERS, rows)

            ExportResult.Success(
                ExportFile(
                    absolutePath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(file.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = ExportType.SUBJECT_CSV
                )
            )
        }.getOrElse { t ->
            crashReporter.recordCrash(t, "export.csv.subjects")
            when {
                t is IOException && t.message?.contains("No space", true) == true ->
                    ExportResult.StorageFull
                t is IOException -> ExportResult.WriteFailed
                else -> ExportResult.Error(t.message ?: "Subjects CSV export failed")
            }
        }
    }
}
