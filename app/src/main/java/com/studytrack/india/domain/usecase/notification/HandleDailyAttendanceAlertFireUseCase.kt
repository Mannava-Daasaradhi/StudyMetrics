package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.notification.NotificationHelper
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.usecase.attendance.CalculateSubjectAttendanceUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class HandleDailyAttendanceAlertFireUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val calculate: CalculateSubjectAttendanceUseCase,
    private val notifications: NotificationHelper,
    private val appSettings: AppSettingsRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(): NotificationDispatchResult {
        return try {
            val settings = appSettings.observe().first() ?: return NotificationDispatchResult.Suppressed
            if (!settings.dailyAttendanceAlertEnabled) {
                return NotificationDispatchResult.Suppressed
            }
            val subjects = getActiveSubjects().first()
            val summaries = subjects.mapNotNull { subj ->
                runCatching {
                    val sum = calculate(subj.id)
                    if (sum != null) subj to sum else null
                }.getOrNull()
            }
            val atRisk = summaries.filter { (_, sum) ->
                sum.status == AttendanceCategoryStatus.AT_RISK ||
                sum.status == AttendanceCategoryStatus.DETAINED
            }
            if (atRisk.isEmpty()) return NotificationDispatchResult.SuppressedNoMatch
            val topThree = atRisk.sortedBy { it.second.currentPercent }
                .take(3)
                .map { (s, sum) -> "${s.name} ${sum.currentPercent.toInt()}%" }
            notifications.showDailyAttendanceAlert(atRisk.size, topThree)
            NotificationDispatchResult.Prompted
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleDailyAttendanceAlertFireUseCase")
            NotificationDispatchResult.Error(t.message ?: "Unknown")
        }
    }
}
