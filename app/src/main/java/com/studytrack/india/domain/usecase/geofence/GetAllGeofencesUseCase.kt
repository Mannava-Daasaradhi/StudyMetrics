package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllGeofencesUseCase @Inject constructor(
    private val repo: GeofenceLocationRepository
) {
    operator fun invoke(): Flow<List<GeofenceLocation>> = repo.observeAll()
}
