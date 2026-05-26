package com.studytrack.india.domain.usecase.prompt

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.NotificationConstants
import javax.inject.Inject

/**
 * Cancels every pending attendance-prompt worker via the shared tag.
 *
 * Required by Module 17 "Wipe all data" (CLAUDE.md rule #13) to ensure
 * no orphan worker fires a notification after the user has erased their data.
 */
class CancelAllPromptsUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val crashReporter: CrashReporter
) {
    operator fun invoke() {
        try {
            workManager.cancelAllWorkByTag(NotificationConstants.PROMPT_WORK_TAG)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CancelAllPromptsUseCase")
        }
    }
}
