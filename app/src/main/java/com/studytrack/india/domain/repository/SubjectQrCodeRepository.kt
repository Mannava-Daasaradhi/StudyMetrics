package com.studytrack.india.domain.repository

import com.studytrack.india.domain.model.SubjectQrCode
import kotlinx.coroutines.flow.Flow

interface SubjectQrCodeRepository {

    suspend fun getBySubject(subjectId: Long): SubjectQrCode?

    fun observeBySubject(subjectId: Long): Flow<SubjectQrCode?>

    suspend fun getAll(): List<SubjectQrCode>

    fun observeAll(): Flow<List<SubjectQrCode>>

    /** Upsert by subjectId (unique index). Returns rowId of the new/replaced row. */
    suspend fun upsert(code: SubjectQrCode): Long

    suspend fun deleteBySubject(subjectId: Long)

    suspend fun hasCodeForSubject(subjectId: Long): Boolean
    suspend fun deleteAll()
    suspend fun replaceAll(items: List<SubjectQrCode>)
}
