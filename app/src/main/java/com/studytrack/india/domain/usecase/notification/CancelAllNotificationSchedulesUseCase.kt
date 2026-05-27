package com.studytrack.india.domain.usecase.notification

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.NotificationConstants
import javax.inject.Inject

/**
 * Module 17 wipe-all consumer. Cancels every WorkManager job across
 * Modules 11 + 14. Module 13's foreground service is handled by its
 * own DeleteAllStudySessionsUseCase.
 */
class CancelAllNotificationSchedulesUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val crashReporter: CrashReporter
) {
    operator fun invoke() {
        try {
            workManager.cancelAllWorkByTag(NotificationConstants.PROMPT_WORK_TAG)
            workManager.cancelAllWorkByTag(NotificationConstants.CLASS_REMINDER_WORK_TAG)
            workManager.cancelAllWorkByTag(NotificationConstants.DAILY_ALERT_WORK_TAG)
            workManager.cancelAllWorkByTag(NotificationConstants.CLINICAL_POSTING_WORK_TAG)
            workManager.cancelAllWorkByTag(NotificationConstants.IA_COUNTDOWN_WORK_TAG)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CancelAllNotificationSchedulesUseCase")
        }
    }
}
