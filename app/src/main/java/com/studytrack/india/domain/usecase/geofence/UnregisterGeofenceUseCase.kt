package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.geofence.GeofenceManager
import javax.inject.Inject

class UnregisterGeofenceUseCase @Inject constructor(
    private val geofenceManager: GeofenceManager,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(ids: List<Long>) {
        if (ids.isEmpty()) return
        try {
            geofenceManager.remove(ids)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UnregisterGeofenceUseCase ids=$ids")
        }
    }
}
