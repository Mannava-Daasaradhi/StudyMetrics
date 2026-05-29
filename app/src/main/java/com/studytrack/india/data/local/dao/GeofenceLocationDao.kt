package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.GeofenceLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GeofenceLocationDao {

    @Query("SELECT * FROM geofence_locations WHERE id = :id")
    suspend fun getById(id: Long): GeofenceLocationEntity?

    @Query("SELECT * FROM geofence_locations WHERE id = :id")
    fun observeById(id: Long): Flow<GeofenceLocationEntity?>

    @Query("SELECT * FROM geofence_locations WHERE subjectId = :subjectId ORDER BY name ASC")
    fun observeBySubject(subjectId: Long): Flow<List<GeofenceLocationEntity>>

    @Query("SELECT * FROM geofence_locations WHERE subjectId = :subjectId ORDER BY name ASC")
    suspend fun getBySubject(subjectId: Long): List<GeofenceLocationEntity>

    @Query("SELECT * FROM geofence_locations ORDER BY subjectId ASC, name ASC")
    fun observeAll(): Flow<List<GeofenceLocationEntity>>

    @Query("SELECT * FROM geofence_locations ORDER BY subjectId ASC, name ASC")
    suspend fun getAll(): List<GeofenceLocationEntity>

    // Campus geofence = not tied to a subject (subjectId IS NULL). At most one is kept.
    @Query("SELECT * FROM geofence_locations WHERE subjectId IS NULL ORDER BY id ASC LIMIT 1")
    fun observeCampus(): Flow<GeofenceLocationEntity?>

    @Query("SELECT * FROM geofence_locations WHERE subjectId IS NULL ORDER BY id ASC LIMIT 1")
    suspend fun getCampus(): GeofenceLocationEntity?

    @Query("DELETE FROM geofence_locations WHERE subjectId IS NULL")
    suspend fun deleteCampus()

    @Query("SELECT EXISTS(SELECT 1 FROM geofence_locations WHERE subjectId = :subjectId AND LOWER(name) = LOWER(:name) AND id != :excludeId)")
    suspend fun existsByName(subjectId: Long, name: String, excludeId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: GeofenceLocationEntity): Long

    @Update
    suspend fun update(entity: GeofenceLocationEntity)

    @Query("DELETE FROM geofence_locations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM geofence_locations")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<GeofenceLocationEntity>): List<Long>
}
