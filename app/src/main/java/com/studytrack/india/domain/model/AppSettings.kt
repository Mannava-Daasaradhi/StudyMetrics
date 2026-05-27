package com.studytrack.india.domain.model

import com.studytrack.india.core.model.StudentProfile

data class AppSettings(
    val studentProfile: StudentProfile,
    val studentName: String,
    val attendanceThreshold: Float,
    val maxCondonationPercent: Float,
    val geofenceRadiusMeters: Int,
    val notifyClassReminders: Boolean,
    val notifyAttendanceAlerts: Boolean,
    val notifyClinicalReminders: Boolean,
    val notifyIaReminders: Boolean,
    val activeAcademicPeriodId: Long,
    val hasSeededHolidays: Boolean,
    val hasDismissedBatteryPrompt: Boolean,

    // Module 14 — retroactive toggle for Module 11's ATTENDANCE_PROMPT channel
    val attendancePromptEnabled: Boolean = true
) {
    // Aliases for Module 14 use-case naming conventions
    val classReminderEnabled: Boolean get() = notifyClassReminders
    val dailyAttendanceAlertEnabled: Boolean get() = notifyAttendanceAlerts
    val clinicalPostingReminderEnabled: Boolean get() = notifyClinicalReminders
    val iaCountdownEnabled: Boolean get() = notifyIaReminders
    companion object {
        const val DEFAULT_ATTENDANCE_THRESHOLD: Float = 75f
        const val DEFAULT_MAX_CONDONATION_PERCENT: Float = 10f
        const val DEFAULT_GEOFENCE_RADIUS_METERS: Int = 100
        const val NO_ACTIVE_PERIOD_ID: Long = 0L

        const val MIN_ATTENDANCE_THRESHOLD: Float = 50f
        const val MAX_ATTENDANCE_THRESHOLD: Float = 100f
        const val MIN_CONDONATION_PERCENT: Float = 0f
        const val MAX_CONDONATION_PERCENT: Float = 25f
        const val MIN_GEOFENCE_RADIUS_METERS: Int = 50
        const val MAX_GEOFENCE_RADIUS_METERS: Int = 500
        const val MAX_STUDENT_NAME_LENGTH: Int = 50

        fun defaults(profile: StudentProfile, name: String): AppSettings = AppSettings(
            studentProfile = profile,
            studentName = name,
            attendanceThreshold = DEFAULT_ATTENDANCE_THRESHOLD,
            maxCondonationPercent = DEFAULT_MAX_CONDONATION_PERCENT,
            geofenceRadiusMeters = DEFAULT_GEOFENCE_RADIUS_METERS,
            notifyClassReminders = true,
            notifyAttendanceAlerts = true,
            notifyClinicalReminders = true,
            notifyIaReminders = true,
            activeAcademicPeriodId = NO_ACTIVE_PERIOD_ID,
            hasSeededHolidays = false,
            hasDismissedBatteryPrompt = false,
            attendancePromptEnabled = true
        )
    }
}
