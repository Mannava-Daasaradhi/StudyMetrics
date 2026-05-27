package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.CsvExporter
import com.studytrack.india.core.util.ExportNamer
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.domain.model.LogbookCsvRow
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

class GenerateLogbookCsvUseCase @Inject constructor(
    private val logbookRepo: LogbookEntryRepository,
    private val subjectRepo: SubjectRepository,
    private val appSettings: AppSettingsRepository,
    private val csvExporter: CsvExporter,
    private val exportPaths: ExportPaths,
    private val exportNamer: ExportNamer,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(start: LocalDate, end: LocalDate): ExportResult = withContext(io) {
        val settings = appSettings.observe().first()
            ?: return@withContext ExportResult.NotMedical
        // Rule #8 — defensive medical gate. Should be unreachable via UI.
        if (settings.studentProfile != StudentProfile.MEDICAL) {
            return@withContext ExportResult.NotMedical
        }
        if (start > end || end > clock.today()) return@withContext ExportResult.InvalidRange

        runCatching {
            val entries = logbookRepo.observeInRange(start, end).first()
            if (entries.isEmpty()) return@withContext ExportResult.NoData

            val subjectsById = subjectRepo.observeAll().first().associateBy { it.id }

            val rows = entries.sortedBy { it.date }.map { e ->
                val subj = subjectsById[e.subjectId]
                val diagOrProc = when (e.logEntryType) {
                    LogEntryType.CASE -> e.diagnosis.orEmpty()
                    LogEntryType.PROCEDURE -> e.procedureName.orEmpty()
                }
                LogbookCsvRow(
                    date = e.date.format(IstFormatters.ISO_DATE),
                    subjectCode = subj?.code.orEmpty(),
                    subjectName = subj?.name.orEmpty(),
                    logEntryType = e.logEntryType.name,
                    caseType = e.caseType.name,
                    patientInitials = e.patientInitials,
                    diagnosisOrProcedure = diagOrProc,
                    caseNotes = e.caseNotes.orEmpty(),
                    facultyName = e.facultyName.orEmpty(),
                    hasPhoto = if (e.photoAbsolutePath != null) "yes" else "no"
                ).toArray()
            }

            val file = exportPaths.fileFor(
                exportNamer.name(ExportType.LOGBOOK_CSV, start, end)
            )
            csvExporter.write(file, LogbookCsvRow.HEADERS, rows)

            ExportResult.Success(
                ExportFile(
                    absolutePath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(file.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = ExportType.LOGBOOK_CSV
                )
            )
        }.getOrElse { t ->
            crashReporter.recordCrash(t, "export.csv.logbook")
            when {
                t is IOException && t.message?.contains("No space", true) == true ->
                    ExportResult.StorageFull
                t is IOException -> ExportResult.WriteFailed
                else -> ExportResult.Error(t.message ?: "Logbook CSV export failed")
            }
        }
    }
}
