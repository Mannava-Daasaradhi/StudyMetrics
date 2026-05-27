package com.studytrack.india.data.repository

import com.studytrack.india.data.local.dao.AttendanceRecordDao
import com.studytrack.india.data.local.entity.AttendanceRecordEntity
import com.studytrack.india.domain.model.AttendanceRecord
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRecordRepositoryImpl @Inject constructor(
    private val dao: AttendanceRecordDao
) : AttendanceRecordRepository {

    override fun observeBySubject(subjectId: Long): Flow<List<AttendanceRecord>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override fun observeInRange(start: LocalDate, end: LocalDate): Flow<List<AttendanceRecord>> =
        dao.observeInRange(start, end).map { list -> list.map { it.toDomain() } }

    override fun observeBySubjectInRange(
        subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate
    ): Flow<List<AttendanceRecord>> =
        dao.observeBySubjectInRange(subjectId, startInclusive, endInclusive)
            .map { list -> list.map { it.toDomain() } }

    override suspend fun getBySubjectInRange(
        subjectId: Long, startInclusive: LocalDate, endInclusive: LocalDate
    ): List<AttendanceRecord> =
        dao.getBySubjectInRange(subjectId, startInclusive, endInclusive).map { it.toDomain() }

    override fun observeByDay(date: LocalDate): Flow<List<AttendanceRecord>> =
        dao.observeByDay(date).map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<AttendanceRecord?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): AttendanceRecord? = dao.getById(id)?.toDomain()

    override suspend fun findExisting(
        subjectId: Long, date: LocalDate, slotId: Long?, postingId: Long?
    ): AttendanceRecord? =
        dao.findExisting(subjectId, date, slotId, postingId)?.toDomain()

    override suspend fun create(record: AttendanceRecord): Long =
        dao.insert(record.toEntity(forceNewId = true))

    override suspend fun update(record: AttendanceRecord) =
        dao.update(record.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)
    override suspend fun deleteBySubject(subjectId: Long): Int = dao.deleteBySubject(subjectId)
    override suspend fun deleteAll() = dao.deleteAll()
    override fun observeCountBySubject(subjectId: Long): Flow<Int> = dao.observeCountBySubject(subjectId)
    override fun observeAll(): Flow<List<AttendanceRecord>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun replaceAll(items: List<AttendanceRecord>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun AttendanceRecordEntity.toDomain(): AttendanceRecord = AttendanceRecord(
        id = id, subjectId = subjectId, date = date, slotId = slotId, postingId = postingId,
        status = status, hoursAttended = hoursAttended, markedAt = markedAt,
        markedSource = markedSource, notes = notes, createdAt = createdAt
    )

    private fun AttendanceRecord.toEntity(forceNewId: Boolean): AttendanceRecordEntity = AttendanceRecordEntity(
        id = if (forceNewId) 0L else id,
        subjectId = subjectId, date = date, slotId = slotId, postingId = postingId,
        status = status, hoursAttended = hoursAttended, markedAt = markedAt,
        markedSource = markedSource, notes = notes, createdAt = createdAt
    )
}
