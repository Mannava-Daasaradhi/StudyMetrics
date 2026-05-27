package com.studytrack.india.domain.repository

import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AcademicPeriod
import kotlinx.coroutines.flow.Flow

interface AcademicPeriodRepository {
    fun observeAll(): Flow<List<AcademicPeriod>>
    fun observeByProfile(profileType: StudentProfile): Flow<List<AcademicPeriod>>
    fun observeById(id: Long): Flow<AcademicPeriod?>
    suspend fun getById(id: Long): AcademicPeriod?
    suspend fun create(period: AcademicPeriod): Long
    suspend fun update(period: AcademicPeriod)
    suspend fun deleteById(id: Long): Int
    suspend fun count(): Int
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<AcademicPeriod>)
}
