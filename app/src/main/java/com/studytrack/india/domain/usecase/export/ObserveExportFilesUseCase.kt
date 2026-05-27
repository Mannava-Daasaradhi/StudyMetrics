package com.studytrack.india.domain.usecase.export

import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.core.model.ExportType
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.IndianClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.time.Instant
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * Snapshot-and-refresh model rather than a true Flow over filesystem events.
 * Each call lists `filesDir/exports/` once and emits a single list.
 */
class ObserveExportFilesUseCase @Inject constructor(
    private val exportPaths: ExportPaths,
    private val clock: IndianClock,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    operator fun invoke(): Flow<List<ExportFile>> = flow {
        val dir = exportPaths.exportsDir
        if (!dir.exists()) {
            emit(emptyList()); return@flow
        }
        val files = dir.listFiles()?.toList().orEmpty()
            .filter { it.isFile }
            .sortedByDescending { it.lastModified() }
            .map { f ->
                ExportFile(
                    absolutePath = f.absolutePath,
                    fileName = f.name,
                    sizeBytes = f.length(),
                    modifiedAt = ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(f.lastModified()),
                        IndianClock.ZONE
                    ),
                    exportType = inferType(f)
                )
            }
        emit(files)
    }.flowOn(io)

    private fun inferType(file: File): ExportType? = when {
        file.name.startsWith("studytrack-attendance-summary-") && file.extension == "pdf" ->
            ExportType.ATTENDANCE_PDF
        file.name.startsWith("studytrack-attendance-records-") && file.extension == "csv" ->
            ExportType.ATTENDANCE_CSV
        file.name.startsWith("studytrack-study-sessions-") && file.extension == "csv" ->
            ExportType.STUDY_SESSION_CSV
        file.name.startsWith("studytrack-logbook-") && file.extension == "csv" ->
            ExportType.LOGBOOK_CSV
        file.name.startsWith("studytrack-subjects-") && file.extension == "csv" ->
            ExportType.SUBJECT_CSV
        else -> null
    }
}
