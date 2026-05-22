package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.studytrack.india.core.model.StudentProfile

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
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
    val hasDismissedBatteryPrompt: Boolean
) {
    companion object {
        const val SINGLETON_ID: Int = 1
    }
}
