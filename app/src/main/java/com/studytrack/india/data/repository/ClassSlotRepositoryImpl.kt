package com.studytrack.india.data.repository

import com.studytrack.india.data.local.dao.ClassSlotDao
import com.studytrack.india.data.local.entity.ClassSlotEntity
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.repository.ClassSlotRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClassSlotRepositoryImpl @Inject constructor(
    private val dao: ClassSlotDao
) : ClassSlotRepository {

    override fun observeBySubject(subjectId: Long): Flow<List<ClassSlot>> =
        dao.observeBySubject(subjectId).map { list -> list.map { it.toDomain() } }

    override fun observeAll(): Flow<List<ClassSlot>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<ClassSlot?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getById(id: Long): ClassSlot? = dao.getById(id)?.toDomain()

    override fun observeByDay(dayOfWeek: DayOfWeek): Flow<List<ClassSlot>> =
        dao.observeByDay(dayOfWeek).map { list -> list.map { it.toDomain() } }

    override fun observeCountBySubject(subjectId: Long): Flow<Int> =
        dao.observeCountBySubject(subjectId)

    override suspend fun create(slot: ClassSlot): Long =
        dao.insert(slot.toEntity(forceNewId = true))

    override suspend fun update(slot: ClassSlot) =
        dao.update(slot.toEntity(forceNewId = false))

    override suspend fun deleteById(id: Long): Int = dao.deleteById(id)
    override suspend fun deleteBySubject(subjectId: Long): Int = dao.deleteBySubject(subjectId)
    override suspend fun deleteAll() = dao.deleteAll()

    override suspend fun replaceAll(items: List<ClassSlot>) {
        dao.deleteAll()
        dao.insertAll(items.map { it.toEntity(forceNewId = false) })
    }

    private fun ClassSlotEntity.toDomain(): ClassSlot = ClassSlot(
        id = id,
        subjectId = subjectId,
        dayOfWeek = dayOfWeek,
        startTime = startTime,
        endTime = endTime,
        roomNumber = roomNumber,
        sessionType = sessionType,
        createdAt = createdAt
    )

    private fun ClassSlot.toEntity(forceNewId: Boolean): ClassSlotEntity = ClassSlotEntity(
        id = if (forceNewId) 0L else id,
        subjectId = subjectId,
        dayOfWeek = dayOfWeek,
        startTime = startTime,
        endTime = endTime,
        roomNumber = roomNumber,
        sessionType = sessionType,
        createdAt = createdAt
    )
}
