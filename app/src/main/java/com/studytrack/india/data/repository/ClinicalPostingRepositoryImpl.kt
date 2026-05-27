package com.studytrack.india.data.repository

import com.studytrack.india.data.local.dao.ClinicalPostingDao
import com.studytrack.india.data.local.entity.ClinicalPostingEntity
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClinicalPostingRepositoryImpl @Inject constructor(
    private val dao: ClinicalPostingDao
) : ClinicalPostingRepository {

    override fun observeBySubject(subjectId: Long): Flow<List<ClinicalPosting>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override fun observeAll(): Flow<List<ClinicalPosting>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<ClinicalPosting?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): ClinicalPosting? = dao.getById(id)?.toDomain()

    override fun observeCountBySubject(subjectId: Long): Flow<Int> =
        dao.observeCountBySubject(subjectId)

    override suspend fun create(posting: ClinicalPosting): Long =
        dao.insert(posting.toEntity(forceNewId = true))

    override suspend fun update(posting: ClinicalPosting) =
        dao.update(posting.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)
    override suspend fun deleteBySubject(subjectId: Long): Int = dao.deleteBySubject(subjectId)
    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun replaceAll(items: List<ClinicalPosting>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun ClinicalPostingEntity.toDomain(): ClinicalPosting = ClinicalPosting(
        id = id,
        subjectId = subjectId,
        department = department,
        postingStartDate = postingStartDate,
        postingEndDate = postingEndDate,
        minHours = minHours,
        createdAt = createdAt
    )

    private fun ClinicalPosting.toEntity(forceNewId: Boolean): ClinicalPostingEntity = ClinicalPostingEntity(
        id = if (forceNewId) 0L else id,
        subjectId = subjectId,
        department = department,
        postingStartDate = postingStartDate,
        postingEndDate = postingEndDate,
        minHours = minHours,
        createdAt = createdAt
    )
}
