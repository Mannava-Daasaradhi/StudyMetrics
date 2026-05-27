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
import com.studytrack.india.domain.model.StudySessionCsvRow
import com.studytrack.india.domain.repository.StudySessionRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

class GenerateStudySessionCsvUseCase @Inject constructor(
    private val sessionRepo: StudySessionRepository,
    private val subjectRepo: SubjectRepository,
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
            val startMs = start.atStartOfDay(IndianClock.ZONE).toInstant().toEpochMilli()
            val endMs = end.plusDays(1).atStartOfDay(IndianClock.ZONE).toInstant().toEpochMilli()
            val sessions = sessionRepo.observeInRange(startMs, endMs).first()
            if (sessions.isEmpty()) return@withContext ExportResult.NoData

            val subjectsById = subjectRepo.observeAll().first().associateBy { it.id }

            val rows = sessions.sortedBy { it.startTimeMs }.map { s ->
                val subj = s.subjectId?.let { subjectsById[it] }
                val startZdt = ZonedDateTime.ofInstant(
                    Instant.ofEpochMilli(s.startTimeMs), IndianClock.ZONE
                )
                val endZdt = s.endTimeMs?.let {
                    ZonedDateTime.ofInstant(Instant.ofEpochMilli(it), IndianClock.ZONE)
                }
                val durationMs = (s.endTimeMs ?: 0L) - s.startTimeMs - s.pauseAccumulatedMs
                StudySessionCsvRow(
                    startTime = startZdt.format(IstFormatters.ZONED_DATE_TIME),
                    endTime = endZdt?.format(IstFormatters.ZONED_DATE_TIME).orEmpty(),
                    durationMinutes = (durationMs.coerceAtLeast(0L) / 60_000L).toString(),
                    subjectCode = subj?.code.orEmpty(),
                    subjectName = subj?.name ?: "General study",
                    notes = s.notes
                ).toArray()
            }

            val file = exportPaths.fileFor(
                exportNamer.name(ExportType.STUDY_SESSION_CSV, start, end)
            )
            csvExporter.write(file, StudySessionCsvRow.HEADERS, rows)

            ExportResult.Success(
                ExportFile(
                    absolutePath = file.absolutePath,
                    fileName = file.name,
                    sizeBytes = file.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(file.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = ExportType.STUDY_SESSION_CSV
                )
            )
        }.getOrElse { t ->
            crashReporter.recordCrash(t, "export.csv.study_session")
            when {
                t is IOException && t.message?.contains("No space", true) == true ->
                    ExportResult.StorageFull
                t is IOException -> ExportResult.WriteFailed
                else -> ExportResult.Error(t.message ?: "Study session CSV export failed")
            }
        }
    }
}
