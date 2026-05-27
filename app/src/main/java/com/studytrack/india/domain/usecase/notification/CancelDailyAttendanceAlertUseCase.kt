package com.studytrack.india.domain.usecase.notification

import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.NotificationConstants
import javax.inject.Inject

class CancelDailyAttendanceAlertUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val crashReporter: CrashReporter
) {
    operator fun invoke() {
        try {
            workManager.cancelUniqueWork(NotificationConstants.DAILY_ALERT_WORK_NAME)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CancelDailyAttendanceAlertUseCase")
        }
    }
}
