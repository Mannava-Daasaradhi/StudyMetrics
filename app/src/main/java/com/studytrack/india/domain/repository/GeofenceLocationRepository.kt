package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.GeofenceLocation
import kotlinx.coroutines.flow.Flow

interface GeofenceLocationRepository {
    suspend fun getById(id: Long): GeofenceLocation?
    fun observeById(id: Long): Flow<GeofenceLocation?>
    fun observeBySubject(subjectId: Long): Flow<List<GeofenceLocation>>
    suspend fun getBySubject(subjectId: Long): List<GeofenceLocation>
    fun observeAll(): Flow<List<GeofenceLocation>>
    suspend fun getAll(): List<GeofenceLocation>
    /** The single campus-wide geofence (subjectId == null), or null if none set. */
    fun observeCampus(): Flow<GeofenceLocation?>
    suspend fun getCampus(): GeofenceLocation?
    /** Replaces any existing campus geofence with a new one; returns its id. */
    suspend fun setCampus(name: String, latitude: Double, longitude: Double): Long
    suspend fun deleteCampus()
    suspend fun existsByName(subjectId: Long, name: String, excludeId: Long = 0): Boolean
    suspend fun create(location: GeofenceLocation): Long
    suspend fun update(location: GeofenceLocation)
    suspend fun deleteById(id: Long)
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<GeofenceLocation>)
}
