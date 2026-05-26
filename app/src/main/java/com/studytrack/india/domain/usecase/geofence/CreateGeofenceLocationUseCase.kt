package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.repository.SubjectRepository
import javax.inject.Inject
import kotlin.math.abs

class CreateGeofenceLocationUseCase @Inject constructor(
    private val repo: GeofenceLocationRepository,
    private val subjectRepo: SubjectRepository,
    private val registerAll: RegisterAllGeofencesUseCase,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(
        subjectId: Long,
        name: String,
        latitude: Double,
        longitude: Double
    ): GeofenceSaveResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return GeofenceSaveResult.NameRequired
        if (abs(latitude) > 90.0 || latitude.isNaN()) return GeofenceSaveResult.InvalidLatitude
        if (abs(longitude) > 180.0 || longitude.isNaN()) return GeofenceSaveResult.InvalidLongitude
        val subject = subjectRepo.getById(subjectId) ?: return GeofenceSaveResult.SubjectNotFound
        if (repo.existsByName(subject.id, trimmed, excludeId = 0)) return GeofenceSaveResult.DuplicateName
        return try {
            val newId = repo.create(
                GeofenceLocation(
                    id = 0, subjectId = subject.id, name = trimmed,
                    latitude = latitude, longitude = longitude, createdAt = 0
                )
            )
            registerAll()
            GeofenceSaveResult.Success(newId)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CreateGeofenceLocationUseCase")
            GeofenceSaveResult.Error(t.message ?: "Unknown error")
        }
    }
}
