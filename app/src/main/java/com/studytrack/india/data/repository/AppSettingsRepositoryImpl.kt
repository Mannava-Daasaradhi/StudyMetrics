package com.studytrack.india.data.repository

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.data.local.dao.AppSettingsDao
import com.studytrack.india.data.local.entity.AppSettingsEntity
import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettingsRepositoryImpl @Inject constructor(
    private val dao: AppSettingsDao
) : AppSettingsRepository {

    override fun observe(): Flow<AppSettings?> = dao.observe().map { it?.toDomain() }

    override suspend fun getOnce(): AppSettings? = dao.getOnce()?.toDomain()

    override suspend fun create(initial: AppSettings) {
        dao.upsert(initial.toEntity())
    }

    override suspend fun updateStudentProfile(profile: StudentProfile) =
        dao.updateStudentProfile(profile)

    override suspend fun updateStudentName(name: String) =
        dao.updateStudentName(name)

    override suspend fun updateAttendanceThreshold(threshold: Float) =
        dao.updateAttendanceThreshold(threshold)

    override suspend fun updateMaxCondonationPercent(percent: Float) =
        dao.updateMaxCondonationPercent(percent)

    override suspend fun updateGeofenceRadius(radius: Int) =
        dao.updateGeofenceRadius(radius)

    override suspend fun updateNotificationPreferences(
        classReminders: Boolean,
        attendanceAlerts: Boolean,
        clinicalReminders: Boolean,
        iaReminders: Boolean
    ) = dao.updateNotificationPreferences(
        classReminders, attendanceAlerts, clinicalReminders, iaReminders
    )

    override suspend fun updateActivePeriodId(periodId: Long) =
        dao.updateActivePeriodId(periodId)

    override suspend fun markHolidaysSeeded() = dao.updateHolidaysSeeded(true)

    override suspend fun dismissBatteryPrompt() = dao.updateBatteryPromptDismissed(true)

    private fun AppSettingsEntity.toDomain(): AppSettings = AppSettings(
        studentProfile = studentProfile,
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
        hasDismissedBatteryPrompt = hasDismissedBatteryPrompt
    )

    private fun AppSettings.toEntity(): AppSettingsEntity = AppSettingsEntity(
        id = AppSettingsEntity.SINGLETON_ID,
        studentProfile = studentProfile,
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
        hasDismissedBatteryPrompt = hasDismissedBatteryPrompt
    )
}
