package com.studytrack.india.domain.usecase.notification

import com.studytrack.india.core.util.NotificationChannelIds
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

/**
 * Driven by the Settings subscreen Switch. Persists the per-channel
 * master toggle AND, when disabling, calls the matching Cancel use
 * case so in-flight periodic workers stop. When enabling, triggers
 * the matching Schedule (best-effort — IA + class reminder
 * reconciles also cover this on next cold start).
 */
class UpdateChannelEnabledUseCase @Inject constructor(
    private val appSettings: AppSettingsRepository,
    private val scheduleDailyAlert: ScheduleDailyAttendanceAlertUseCase,
    private val cancelDailyAlert: CancelDailyAttendanceAlertUseCase,
    private val scheduleClinical: ScheduleClinicalPostingReminderUseCase,
    private val cancelClinical: CancelClinicalPostingReminderUseCase,
    private val reconcileIa: ReconcileIaCountdownsUseCase,
    private val reconcileClass: ReconcileClassRemindersUseCase
) {
    suspend operator fun invoke(channelId: String, enabled: Boolean) {
        when (channelId) {
            NotificationChannelIds.ATTENDANCE_PROMPT -> {
                appSettings.setAttendancePromptEnabled(enabled)
            }
            NotificationChannelIds.CLASS_REMINDER -> {
                appSettings.setClassReminderEnabled(enabled)
                if (enabled) reconcileClass()
            }
            NotificationChannelIds.DAILY_ATTENDANCE_ALERT -> {
                appSettings.setDailyAttendanceAlertEnabled(enabled)
                if (enabled) scheduleDailyAlert() else cancelDailyAlert()
            }
            NotificationChannelIds.CLINICAL_POSTING -> {
                appSettings.setClinicalPostingReminderEnabled(enabled)
                if (enabled) scheduleClinical() else cancelClinical()
            }
            NotificationChannelIds.IA_COUNTDOWN -> {
                appSettings.setIaCountdownEnabled(enabled)
                if (enabled) reconcileIa()
            }
        }
    }
}
