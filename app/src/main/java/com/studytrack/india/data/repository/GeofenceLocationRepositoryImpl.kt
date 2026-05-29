package com.studytrack.india.data.repository

import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.data.local.dao.GeofenceLocationDao
import com.studytrack.india.data.local.entity.GeofenceLocationEntity
import com.studytrack.india.domain.model.GeofenceLocation
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeofenceLocationRepositoryImpl @Inject constructor(
    private val dao: GeofenceLocationDao,
    private val clock: IndianClock
) : GeofenceLocationRepository {

    override suspend fun getById(id: Long): GeofenceLocation? =
        dao.getById(id)?.toDomain()

    override fun observeById(id: Long): Flow<GeofenceLocation?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun observeBySubject(subjectId: Long): Flow<List<GeofenceLocation>> =
        dao.observeBySubject(subjectId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getBySubject(subjectId: Long): List<GeofenceLocation> =
        dao.getBySubject(subjectId).map { it.toDomain() }

    override fun observeAll(): Flow<List<GeofenceLocation>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun getAll(): List<GeofenceLocation> =
        dao.getAll().map { it.toDomain() }

    override fun observeCampus(): Flow<GeofenceLocation?> =
        dao.observeCampus().map { it?.toDomain() }

    override suspend fun getCampus(): GeofenceLocation? =
        dao.getCampus()?.toDomain()

    override suspend fun setCampus(name: String, latitude: Double, longitude: Double): Long {
        val now = clock.now().toInstant().toEpochMilli()
        dao.deleteCampus()
        return dao.insert(
            GeofenceLocationEntity(
                id = 0,
                subjectId = null,
                name = name.trim(),
                latitude = latitude,
                longitude = longitude,
                createdAt = now
            )
        )
    }

    override suspend fun deleteCampus() = dao.deleteCampus()

    override suspend fun existsByName(subjectId: Long, name: String, excludeId: Long): Boolean =
        dao.existsByName(subjectId, name.trim(), excludeId)

    override suspend fun create(location: GeofenceLocation): Long {
        val now = clock.now().toInstant().toEpochMilli()
        val entity = GeofenceLocationEntity(
            id = 0,
            subjectId = location.subjectId,
            name = location.name.trim(),
            latitude = location.latitude,
            longitude = location.longitude,
            createdAt = now
        )
        return dao.insert(entity)
    }

    override suspend fun update(location: GeofenceLocation) {
        dao.update(
            GeofenceLocationEntity(
                id = location.id,
                subjectId = location.subjectId,
                name = location.name.trim(),
                latitude = location.latitude,
                longitude = location.longitude,
                createdAt = location.createdAt
            )
        )
    }

    override suspend fun deleteById(id: Long) = dao.deleteById(id)

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun replaceAll(items: List<GeofenceLocation>) {
        dao.deleteAll()
        dao.insertAll(items.map { location ->
            GeofenceLocationEntity(
                id = location.id,
                subjectId = location.subjectId,
                name = location.name,
                latitude = location.latitude,
                longitude = location.longitude,
                createdAt = location.createdAt
            )
        })
    }

    private fun GeofenceLocationEntity.toDomain() = GeofenceLocation(
        id = id, subjectId = subjectId, name = name,
        latitude = latitude, longitude = longitude, createdAt = createdAt
    )
}
