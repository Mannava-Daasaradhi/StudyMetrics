package com.studytrack.india.domain.usecase.notification

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.NotificationConstants
import com.studytrack.india.data.work.ClinicalPostingReminderWorker
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleClinicalPostingReminderUseCase @Inject constructor(
    private val workManager: WorkManager,
    private val appSettings: AppSettingsRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke() {
        try {
            val settings = appSettings.observe().first() ?: return
            if (settings.studentProfile != StudentProfile.MEDICAL) return
            if (!settings.clinicalPostingReminderEnabled) return
            val now = clock.now()
            val zone = now.zone
            val targetToday = ZonedDateTime.of(
                clock.today(),
                LocalTime.of(
                    NotificationConstants.CLINICAL_POSTING_HOUR_IST,
                    NotificationConstants.CLINICAL_POSTING_MINUTE_IST
                ),
                zone
            )
            val first = if (now < targetToday) targetToday else targetToday.plusDays(1)
            val initialDelay = Duration.between(now, first).toMillis()
            val req = PeriodicWorkRequestBuilder<ClinicalPostingReminderWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag(NotificationConstants.CLINICAL_POSTING_WORK_TAG)
                .build()
            workManager.enqueueUniquePeriodicWork(
                NotificationConstants.CLINICAL_POSTING_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                req
            )
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ScheduleClinicalPostingReminderUseCase")
        }
    }
}
