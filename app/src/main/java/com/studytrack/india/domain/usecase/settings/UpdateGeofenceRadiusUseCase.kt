package com.studytrack.india.domain.usecase.settings

import com.studytrack.india.domain.model.AppSettings
import com.studytrack.india.domain.repository.AppSettingsRepository
import javax.inject.Inject

class UpdateGeofenceRadiusUseCase @Inject constructor(
    private val repo: AppSettingsRepository
) {
    suspend operator fun invoke(radiusMeters: Int) {
        val clamped = radiusMeters.coerceIn(
            AppSettings.MIN_GEOFENCE_RADIUS_METERS,
            AppSettings.MAX_GEOFENCE_RADIUS_METERS
        )
        repo.updateGeofenceRadius(clamped)
    }
}
