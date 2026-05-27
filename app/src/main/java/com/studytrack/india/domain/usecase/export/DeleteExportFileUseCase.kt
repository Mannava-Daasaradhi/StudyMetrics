package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.util.ExportPaths
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Deletes a single file from `filesDir/exports/`. Refuses to delete
 * files whose canonical parent is outside the exports directory.
 */
class DeleteExportFileUseCase @Inject constructor(
    private val exportPaths: ExportPaths,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(absolutePath: String): Boolean = withContext(io) {
        runCatching {
            val target = File(absolutePath).canonicalFile
            val expectedParent = exportPaths.exportsDir.canonicalFile
            if (target.parentFile != expectedParent) {
                crashReporter.recordCrash(
                    IllegalStateException("Refused to delete outside exports dir: $absolutePath"),
                    "export.delete.guard"
                )
                return@runCatching false
            }
            target.delete()
        }.getOrElse {
            crashReporter.recordCrash(it, "export.delete")
            false
        }
    }
}
