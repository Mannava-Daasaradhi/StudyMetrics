package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.ClassSlot
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

interface ClassSlotRepository {
    fun observeBySubject(subjectId: Long): Flow<List<ClassSlot>>
    fun observeAll(): Flow<List<ClassSlot>>
    fun observeById(id: Long): Flow<ClassSlot?>
    suspend fun getById(id: Long): ClassSlot?
    fun observeByDay(dayOfWeek: DayOfWeek): Flow<List<ClassSlot>>
    fun observeCountBySubject(subjectId: Long): Flow<Int>
    suspend fun create(slot: ClassSlot): Long
    suspend fun update(slot: ClassSlot)
    suspend fun deleteById(id: Long): Int
    suspend fun deleteBySubject(subjectId: Long): Int
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<ClassSlot>)
}
