package com.studytrack.india.domain.repository

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    /** Emits null until the user completes onboarding (first launch). */
    fun observe(): Flow<AppSettings?>
    suspend fun getOnce(): AppSettings?
    suspend fun create(initial: AppSettings)
    suspend fun updateStudentProfile(profile: StudentProfile)
    suspend fun updateStudentName(name: String)
    suspend fun updateAttendanceThreshold(threshold: Float)
    suspend fun updateMaxCondonationPercent(percent: Float)
    suspend fun updateGeofenceRadius(radius: Int)
    suspend fun updateNotificationPreferences(
        classReminders: Boolean,
        attendanceAlerts: Boolean,
        clinicalReminders: Boolean,
        iaReminders: Boolean
    )
    suspend fun updateActivePeriodId(periodId: Long)
    suspend fun markHolidaysSeeded()
    suspend fun dismissBatteryPrompt()

    // Module 14 — per-channel master toggle setters
    suspend fun setAttendancePromptEnabled(enabled: Boolean)
    suspend fun setClassReminderEnabled(enabled: Boolean)
    suspend fun setDailyAttendanceAlertEnabled(enabled: Boolean)
    suspend fun setClinicalPostingReminderEnabled(enabled: Boolean)
    suspend fun setIaCountdownEnabled(enabled: Boolean)

    // Module 17 — Backup / Wipe
    /** Overwrites the single settings row with [settings]. */
    suspend fun replace(settings: AppSettings)
    /** Wipes app settings row back to factory defaults (ENGINEERING, no name). */
    suspend fun reset()
}
