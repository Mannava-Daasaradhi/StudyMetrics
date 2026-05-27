package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class HandleIaCountdownFireUseCase @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val appSettings: AppSettingsRepository,
    private val notifications: NotificationHelper,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        subjectId: Long, iaDate: LocalDate
    ): NotificationDispatchResult {
        return try {
            val settings = appSettings.observe().first() ?: return NotificationDispatchResult.Suppressed
            if (!settings.iaCountdownEnabled) return NotificationDispatchResult.Suppressed
            val subject = subjectRepo.getById(subjectId)
                ?: return NotificationDispatchResult.SubjectNotFound
            val today = clock.today()
            val daysAway = ChronoUnit.DAYS.between(today, iaDate).toInt().coerceAtLeast(0)
            notifications.showIaCountdown(subject, iaDate, daysAway)
            NotificationDispatchResult.Prompted
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleIaCountdownFireUseCase")
            NotificationDispatchResult.Error(t.message ?: "Unknown")
        }
    }
}
