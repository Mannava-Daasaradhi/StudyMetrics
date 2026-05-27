package com.studytrack.india.domain.usecase.notification

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.data.work.IaCountdownWorker
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleIaCountdownUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    operator fun invoke(subjectId: Long, iaDate: LocalDate) {
        try {
            val triggerDate = iaDate.minusDays(NotificationConstants.IA_COUNTDOWN_LEAD_DAYS)
            val now = clock.now()
            val trigger = ZonedDateTime.of(
                triggerDate,
                LocalTime.of(
                    NotificationConstants.IA_COUNTDOWN_HOUR_IST,
                    NotificationConstants.IA_COUNTDOWN_MINUTE_IST
                ),
                now.zone
            )
            val delayMs = Duration.between(now, trigger).toMillis()
            if (delayMs <= 0L) return

            val input = workDataOf(
                IaCountdownWorker.KEY_SUBJECT_ID to subjectId,
                IaCountdownWorker.KEY_IA_DATE to iaDate.toString()
            )
            val req = OneTimeWorkRequestBuilder<IaCountdownWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .addTag(NotificationConstants.IA_COUNTDOWN_WORK_TAG)
                .build()
            workManager.enqueueUniqueWork(
                uniqueWorkName(subjectId, iaDate),
                ExistingWorkPolicy.KEEP,
                req
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "ScheduleIaCountdownUseCase subjectId=$subjectId iaDate=$iaDate"
            )
        }
    }

    companion object {
        fun uniqueWorkName(subjectId: Long, iaDate: LocalDate): String =
            "${NotificationConstants.IA_COUNTDOWN_WORK_PREFIX}_${subjectId}_$iaDate"
    }
}
