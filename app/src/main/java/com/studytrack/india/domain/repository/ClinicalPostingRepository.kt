package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.ClinicalPosting
import kotlinx.coroutines.flow.Flow

interface ClinicalPostingRepository {
    fun observeBySubject(subjectId: Long): Flow<List<ClinicalPosting>>
    fun observeAll(): Flow<List<ClinicalPosting>>
    fun observeById(id: Long): Flow<ClinicalPosting?>
    suspend fun getById(id: Long): ClinicalPosting?
    fun observeCountBySubject(subjectId: Long): Flow<Int>
    suspend fun create(posting: ClinicalPosting): Long
    suspend fun update(posting: ClinicalPosting)
    suspend fun deleteById(id: Long): Int
    suspend fun deleteBySubject(subjectId: Long): Int
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<ClinicalPosting>)
}
