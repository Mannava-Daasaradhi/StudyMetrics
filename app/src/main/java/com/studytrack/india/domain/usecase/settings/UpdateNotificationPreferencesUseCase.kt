package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateNotificationPreferencesUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(
        classReminders: Boolean,
        attendanceAlerts: Boolean,
        clinicalReminders: Boolean,
        iaReminders: Boolean
    ) = repo.updateNotificationPreferences(
        classReminders, attendanceAlerts, clinicalReminders, iaReminders
    )
}
