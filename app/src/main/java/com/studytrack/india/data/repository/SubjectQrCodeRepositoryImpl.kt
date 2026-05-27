package com.studytrack.india.data.repository

import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.data.local.dao.SubjectQrCodeDao
import com.studytrack.india.data.local.entity.SubjectQrCodeEntity
import com.studytrack.india.domain.model.SubjectQrCode
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectQrCodeRepositoryImpl @Inject constructor(
    private val dao: SubjectQrCodeDao,
    @IoDispatcher private val io: CoroutineDispatcher
) : SubjectQrCodeRepository {

    override suspend fun getBySubject(subjectId: Long): SubjectQrCode? =
        withContext(io) { dao.getBySubject(subjectId)?.toDomain() }

    override fun observeBySubject(subjectId: Long): Flow<SubjectQrCode?> =
        dao.observeBySubject(subjectId).map { it?.toDomain() }.flowOn(io)

    override suspend fun getAll(): List<SubjectQrCode> =
        withContext(io) { dao.getAll().map { it.toDomain() } }

    override fun observeAll(): Flow<List<SubjectQrCode>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }.flowOn(io)

    override suspend fun upsert(code: SubjectQrCode): Long =
        withContext(io) { dao.upsert(code.toEntity()) }

    override suspend fun deleteBySubject(subjectId: Long) {
        withContext(io) { dao.deleteBySubject(subjectId) }
    }

    override suspend fun hasCodeForSubject(subjectId: Long): Boolean =
        withContext(io) { dao.hasCodeForSubject(subjectId) }

    override suspend fun deleteAll() = withContext(io) { dao.deleteAll() }

    override suspend fun replaceAll(items: List<SubjectQrCode>): Unit = withContext(io) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity() })
    }

    private fun SubjectQrCodeEntity.toDomain() = SubjectQrCode(
        id = id,
        subjectId = subjectId,
        code = code,
        rotatedAt = rotatedAt,
        createdAt = createdAt
    )

    private fun SubjectQrCode.toEntity() = SubjectQrCodeEntity(
        id = id,
        subjectId = subjectId,
        code = code,
        rotatedAt = rotatedAt,
        createdAt = createdAt
    )
}
