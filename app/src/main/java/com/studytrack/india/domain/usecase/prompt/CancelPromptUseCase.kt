package com.studytrack.india.domain.usecase.prompt

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.notification.NotificationHelper
import java.time.LocalDate
import javax.inject.Inject

/**
 * Cancels a pending worker AND any already-posted notification for
 * (slot, date). Safe to call when nothing is scheduled.
 */
class CancelPromptUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val notifications: NotificationHelper,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(slotId: Long, date: LocalDate) {
        try {
            val uniqueName = SchedulePromptUseCase.uniqueWorkName(slotId, date)
            workManager.cancelUniqueWork(uniqueName)
            notifications.cancelAttendancePrompt(slotId, date)
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "CancelPromptUseCase slotId=$slotId date=$date"
            )
        }
    }
}
