package com.studytrack.india.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.studytrack.india.data.local.entity.HolidayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HolidayDao {

    @Query("SELECT * FROM holidays ORDER BY date ASC")
    fun observeAll(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE date BETWEEN :startMillis AND :endMillis ORDER BY date ASC")
    fun observeInRange(startMillis: Long, endMillis: Long): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): HolidayEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM holidays WHERE date = :dateMillis)")
    suspend fun isHoliday(dateMillis: Long): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM holidays WHERE date = :dateMillis)")
    fun observeIsHoliday(dateMillis: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: HolidayEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<HolidayEntity>): List<Long>

    @Update
    suspend fun update(entity: HolidayEntity)

    @Query("DELETE FROM holidays WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM holidays")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM holidays")
    suspend fun count(): Int
}
