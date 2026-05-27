package com.studytrack.india.data.backup.dto

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AppSettings
import kotlinx.serialization.Serializable

@Serializable
data class AppSettingsDto(
    val studentProfile: String,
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
    val attendancePromptEnabled: Boolean
)

fun AppSettings.toDto(): AppSettingsDto = AppSettingsDto(
    studentProfile = studentProfile.name,
    studentName = studentName,
    attendanceThreshold = attendanceThreshold,
    maxCondonationPercent = maxCondonationPercent,
    geofenceRadiusMeters = geofenceRadiusMeters,
    notifyClassReminders = notifyClassReminders,
    notifyAttendanceAlerts = notifyAttendanceAlerts,
    notifyClinicalReminders = notifyClinicalReminders,
    notifyIaReminders = notifyIaReminders,
    activeAcademicPeriodId = activeAcademicPeriodId,
    hasSeededHolidays = hasSeededHolidays,
    hasDismissedBatteryPrompt = hasDismissedBatteryPrompt,
    attendancePromptEnabled = attendancePromptEnabled
)

fun AppSettingsDto.toDomain(): AppSettings = AppSettings(
    studentProfile = StudentProfile.valueOf(studentProfile),
    studentName = studentName,
    attendanceThreshold = attendanceThreshold,
    maxCondonationPercent = maxCondonationPercent,
    geofenceRadiusMeters = geofenceRadiusMeters,
    notifyClassReminders = notifyClassReminders,
    notifyAttendanceAlerts = notifyAttendanceAlerts,
    notifyClinicalReminders = notifyClinicalReminders,
    notifyIaReminders = notifyIaReminders,
    activeAcademicPeriodId = activeAcademicPeriodId,
    hasSeededHolidays = hasSeededHolidays,
    hasDismissedBatteryPrompt = hasDismissedBatteryPrompt,
    attendancePromptEnabled = attendancePromptEnabled
)
