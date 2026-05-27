package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.SubjectQrCodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectQrCodeDao {

    @Query("SELECT * FROM subject_qr_codes WHERE id = :id")
    suspend fun getById(id: Long): SubjectQrCodeEntity?

    @Query("SELECT * FROM subject_qr_codes WHERE subjectId = :subjectId LIMIT 1")
    suspend fun getBySubject(subjectId: Long): SubjectQrCodeEntity?

    @Query("SELECT * FROM subject_qr_codes WHERE subjectId = :subjectId LIMIT 1")
    fun observeBySubject(subjectId: Long): Flow<SubjectQrCodeEntity?>

    @Query("SELECT * FROM subject_qr_codes ORDER BY subjectId ASC")
    fun observeAll(): Flow<List<SubjectQrCodeEntity>>

    @Query("SELECT * FROM subject_qr_codes ORDER BY subjectId ASC")
    suspend fun getAll(): List<SubjectQrCodeEntity>

    /**
     * Upsert via Replace strategy. We rely on the unique index on subjectId
     * — Room interprets ON CONFLICT REPLACE as "delete the conflicting row
     * then insert", which is acceptable here because the row's only
     * meaningful state is (code, rotatedAt, createdAt) and we re-compute
     * those in the use case.
     *
     * Why not @Upsert: Room's @Upsert annotation (since 2.5) works on
     * primary keys, not unique indices. Manual handling is unambiguous.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SubjectQrCodeEntity): Long

    @Update
    suspend fun update(entity: SubjectQrCodeEntity)

    @Query("DELETE FROM subject_qr_codes WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Long)

    @Query("DELETE FROM subject_qr_codes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM subject_qr_codes WHERE subjectId = :subjectId)")
    suspend fun hasCodeForSubject(subjectId: Long): Boolean

    @Query("DELETE FROM subject_qr_codes")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<SubjectQrCodeEntity>): List<Long>
}
