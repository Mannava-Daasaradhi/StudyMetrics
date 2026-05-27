package com.studytrack.india.data.repository

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.data.local.dao.AcademicPeriodDao
import com.studytrack.india.data.local.entity.AcademicPeriodEntity
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AcademicPeriodRepositoryImpl @Inject constructor(
    private val dao: AcademicPeriodDao
) : AcademicPeriodRepository {

    override fun observeAll(): Flow<List<AcademicPeriod>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByProfile(profileType: StudentProfile): Flow<List<AcademicPeriod>> =
        dao.observeByProfile(profileType).map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<AcademicPeriod?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): AcademicPeriod? = dao.getById(id)?.toDomain()

    override suspend fun create(period: AcademicPeriod): Long =
        dao.insert(period.toEntity(forceNewId = true))

    override suspend fun update(period: AcademicPeriod) = dao.update(period.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)

    override suspend fun count(): Int = dao.count()

    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun replaceAll(items: List<AcademicPeriod>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun AcademicPeriodEntity.toDomain(): AcademicPeriod = AcademicPeriod(
        id = id, name = name, startDate = startDate, endDate = endDate,
        profileType = profileType, mbbsPhase = mbbsPhase, createdAt = createdAt
    )

    private fun AcademicPeriod.toEntity(forceNewId: Boolean): AcademicPeriodEntity = AcademicPeriodEntity(
        id = if (forceNewId) 0L else id,
        name = name, startDate = startDate, endDate = endDate,
        profileType = profileType, mbbsPhase = mbbsPhase, createdAt = createdAt
    )
}
