package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.GeofenceConstants
import com.studytrack.india.data.geofence.GeofenceManager
import com.studytrack.india.data.geofence.PlayServicesAvailability
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import javax.inject.Inject

class RegisterAllGeofencesUseCase @Inject constructor(
    private val repo: GeofenceLocationRepository,
    private val settingsRepo: AppSettingsRepository,
    private val geofenceManager: GeofenceManager,
    private val playServices: PlayServicesAvailability,
    private val crashReporter: CrashReporter
) {
    sealed interface Result {
        data class Success(val registered: Int) : Result
        data object PlayServicesUnavailable : Result
        data object PermissionMissing : Result
        data object EmptySet : Result
        data class Failed(val message: String) : Result
    }

    suspend operator fun invoke(): Result {
        if (!playServices.isAvailable()) return Result.PlayServicesUnavailable
        if (!playServices.hasBackgroundLocationPermission()) return Result.PermissionMissing

        val all = repo.getAll()
        if (all.isEmpty()) {
            geofenceManager.removeAll()
            return Result.EmptySet
        }

        val radius = (settingsRepo.getOnce()?.geofenceRadiusMeters
            ?: GeofenceConstants.DEFAULT_RADIUS_METERS_FALLBACK)
            .coerceIn(GeofenceConstants.MIN_RADIUS_METERS, GeofenceConstants.MAX_RADIUS_METERS)

        return try {
            geofenceManager.removeAll()
            geofenceManager.add(all, radius)
            Result.Success(all.size)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "RegisterAllGeofencesUseCase")
            Result.Failed(t.message ?: "Geofence registration failed")
        }
    }
}
