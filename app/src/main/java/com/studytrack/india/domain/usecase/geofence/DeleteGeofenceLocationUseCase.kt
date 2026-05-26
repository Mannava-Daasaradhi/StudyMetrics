package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import javax.inject.Inject

class DeleteGeofenceLocationUseCase @Inject constructor(
    private val repo: GeofenceLocationRepository,
    private val unregister: UnregisterGeofenceUseCase,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(id: Long): GeofenceSaveResult {
        return try {
            val existing = repo.getById(id) ?: return GeofenceSaveResult.NotFound
            unregister(listOf(id))
            repo.deleteById(id)
            GeofenceSaveResult.Success(existing.id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DeleteGeofenceLocationUseCase")
            GeofenceSaveResult.Error(t.message ?: "Unknown error")
        }
    }
}
