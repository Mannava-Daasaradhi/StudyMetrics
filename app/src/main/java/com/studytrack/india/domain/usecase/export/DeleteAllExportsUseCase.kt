package com.studytrack.india.domain.usecase.export

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.core.util.ExportPaths
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Wipe consumer for Module 17 (DPDP Act §13 / CLAUDE.md rule #13).
 * Called from WipeAllDataUseCase BEFORE the Room database wipe.
 */
class DeleteAllExportsUseCase @Inject constructor(
    private val exportPaths: ExportPaths,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(): Boolean = withContext(io) {
        runCatching {
            exportPaths.wipeAll()
        }.getOrElse {
            crashReporter.recordCrash(it, "export.wipe_all")
            false
        }
    }
}
