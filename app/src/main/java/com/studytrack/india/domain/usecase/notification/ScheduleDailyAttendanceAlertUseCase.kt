package com.studytrack.india.domain.usecase.notification

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.data.work.DailyAttendanceAlertWorker
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleDailyAttendanceAlertUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    operator fun invoke() {
        try {
            val now = clock.now()
            val zone = now.zone
            val targetToday = ZonedDateTime.of(
                clock.today(),
                LocalTime.of(
                    NotificationConstants.DAILY_ALERT_HOUR_IST,
                    NotificationConstants.DAILY_ALERT_MINUTE_IST
                ),
                zone
            )
            val first = if (now < targetToday) targetToday else targetToday.plusDays(1)
            val initialDelay = Duration.between(now, first).toMillis()
            val req = PeriodicWorkRequestBuilder<DailyAttendanceAlertWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag(NotificationConstants.DAILY_ALERT_WORK_TAG)
                .build()
            workManager.enqueueUniquePeriodicWork(
                NotificationConstants.DAILY_ALERT_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ScheduleDailyAttendanceAlertUseCase")
        }
    }
}
