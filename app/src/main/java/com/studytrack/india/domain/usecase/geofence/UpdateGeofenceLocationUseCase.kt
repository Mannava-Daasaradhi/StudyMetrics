package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import javax.inject.Inject
import kotlin.math.abs

class UpdateGeofenceLocationUseCase @Inject constructor(
    private val repo: GeofenceLocationRepository,
    private val registerAll: RegisterAllGeofencesUseCase,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        id: Long,
        name: String,
        latitude: Double,
        longitude: Double
    ): GeofenceSaveResult {
        val existing = repo.getById(id) ?: return GeofenceSaveResult.NotFound
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return GeofenceSaveResult.NameRequired
        if (abs(latitude) > 90.0 || latitude.isNaN()) return GeofenceSaveResult.InvalidLatitude
        if (abs(longitude) > 180.0 || longitude.isNaN()) return GeofenceSaveResult.InvalidLongitude
        val subjId = existing.subjectId
        if (subjId != null && repo.existsByName(subjId, trimmed, excludeId = id)) return GeofenceSaveResult.DuplicateName
        return try {
            repo.update(existing.copy(name = trimmed, latitude = latitude, longitude = longitude))
            registerAll()
            GeofenceSaveResult.Success(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdateGeofenceLocationUseCase")
            GeofenceSaveResult.Error(t.message ?: "Unknown error")
        }
    }
}
