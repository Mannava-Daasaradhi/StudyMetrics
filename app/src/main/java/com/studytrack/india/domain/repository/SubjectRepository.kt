package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.Subject
import kotlinx.coroutines.flow.Flow

interface SubjectRepository {
    fun observeByPeriod(periodId: Long): Flow<List<Subject>>
    fun observeAll(): Flow<List<Subject>>
    fun observeById(id: Long): Flow<Subject?>
    suspend fun getById(id: Long): Subject?
    suspend fun create(subject: Subject): Long
    suspend fun update(subject: Subject)
    suspend fun deleteById(id: Long): Int
    suspend fun deleteByPeriod(periodId: Long): Int
    fun observeCountByPeriod(periodId: Long): Flow<Int>
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<Subject>)
}
