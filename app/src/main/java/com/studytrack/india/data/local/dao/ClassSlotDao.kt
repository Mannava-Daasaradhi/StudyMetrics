package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.ClassSlotEntity
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

@Dao
interface ClassSlotDao {

    @Query("SELECT * FROM class_slots WHERE subjectId = :subjectId ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeBySubject(subjectId: Long): Flow<List<ClassSlotEntity>>

    @Query("SELECT * FROM class_slots WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ClassSlotEntity?>

    @Query("SELECT * FROM class_slots WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ClassSlotEntity?

    @Query("SELECT * FROM class_slots WHERE dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    fun observeByDay(dayOfWeek: DayOfWeek): Flow<List<ClassSlotEntity>>

    @Query("SELECT COUNT(*) FROM class_slots WHERE subjectId = :subjectId")
    fun observeCountBySubject(subjectId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: ClassSlotEntity): Long

    @Update
    suspend fun update(entity: ClassSlotEntity)

    @Query("DELETE FROM class_slots WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM class_slots WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Long): Int

    @Query("SELECT * FROM class_slots ORDER BY subjectId ASC, dayOfWeek ASC, startTime ASC")
    fun observeAll(): Flow<List<ClassSlotEntity>>

    @Query("DELETE FROM class_slots")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ClassSlotEntity>): List<Long>
}
