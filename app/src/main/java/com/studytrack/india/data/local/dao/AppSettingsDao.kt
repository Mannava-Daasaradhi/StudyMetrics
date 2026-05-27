package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.data.local.entity.AppSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observe(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppSettingsEntity)

    @Query("UPDATE app_settings SET studentProfile = :profile WHERE id = 1")
    suspend fun updateStudentProfile(profile: StudentProfile)

    @Query("UPDATE app_settings SET studentName = :name WHERE id = 1")
    suspend fun updateStudentName(name: String)

    @Query("UPDATE app_settings SET attendanceThreshold = :threshold WHERE id = 1")
    suspend fun updateAttendanceThreshold(threshold: Float)

    @Query("UPDATE app_settings SET maxCondonationPercent = :percent WHERE id = 1")
    suspend fun updateMaxCondonationPercent(percent: Float)

    @Query("UPDATE app_settings SET geofenceRadiusMeters = :radius WHERE id = 1")
    suspend fun updateGeofenceRadius(radius: Int)

    @Query("""UPDATE app_settings SET
                notifyClassReminders = :classReminders,
                notifyAttendanceAlerts = :attendanceAlerts,
                notifyClinicalReminders = :clinicalReminders,
                notifyIaReminders = :iaReminders
              WHERE id = 1""")
    suspend fun updateNotificationPreferences(
        classReminders: Boolean,
        attendanceAlerts: Boolean,
        clinicalReminders: Boolean,
        iaReminders: Boolean
    )

    @Query("UPDATE app_settings SET activeAcademicPeriodId = :periodId WHERE id = 1")
    suspend fun updateActivePeriodId(periodId: Long)

    @Query("UPDATE app_settings SET hasSeededHolidays = :seeded WHERE id = 1")
    suspend fun updateHolidaysSeeded(seeded: Boolean)

    @Query("UPDATE app_settings SET hasDismissedBatteryPrompt = :dismissed WHERE id = 1")
    suspend fun updateBatteryPromptDismissed(dismissed: Boolean)

    // Module 14 — individual per-channel toggle setters
    @Query("UPDATE app_settings SET attendancePromptEnabled = :enabled WHERE id = 1")
    suspend fun updateAttendancePromptEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET notifyClassReminders = :enabled WHERE id = 1")
    suspend fun updateClassReminderEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET notifyAttendanceAlerts = :enabled WHERE id = 1")
    suspend fun updateDailyAttendanceAlertEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET notifyClinicalReminders = :enabled WHERE id = 1")
    suspend fun updateClinicalPostingReminderEnabled(enabled: Boolean)

    @Query("UPDATE app_settings SET notifyIaReminders = :enabled WHERE id = 1")
    suspend fun updateIaCountdownEnabled(enabled: Boolean)

    @Query("DELETE FROM app_settings")
    suspend fun deleteAll()
}
