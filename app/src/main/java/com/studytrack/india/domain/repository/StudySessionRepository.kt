package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.StudySession
import kotlinx.coroutines.flow.Flow

interface StudySessionRepository {

    suspend fun getById(id: Long): StudySession?
    fun observeById(id: Long): Flow<StudySession?>

    suspend fun getActive(): StudySession?
    fun observeActive(): Flow<StudySession?>

    fun observeInRange(fromMs: Long, toMs: Long): Flow<List<StudySession>>
    fun observeBySubject(subjectId: Long?): Flow<List<StudySession>>

    fun observeActiveMillisInRange(fromMs: Long, toMs: Long): Flow<Long>
    fun observeActiveMillisForSubject(subjectId: Long): Flow<Long>

    suspend fun insert(session: StudySession): Long
    suspend fun update(session: StudySession)
    suspend fun deleteById(id: Long): Int
    suspend fun deleteAll()
    fun observeAll(): Flow<List<StudySession>>
    suspend fun replaceAll(items: List<StudySession>)
}
