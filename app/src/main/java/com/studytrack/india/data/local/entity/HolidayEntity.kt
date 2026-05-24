package com.studytrack.india.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Date is stored as Long epoch millis representing IST start-of-day
 * (IndianClock.toEpochMillis(LocalDate) — never UTC, never device timezone).
 *
 * The unique compound index on (date, name) prevents duplicate seeding if
 * SeedNationalHolidaysUseCase is invoked more than once. OnConflictStrategy.IGNORE
 * in the DAO makes such calls a no-op rather than an error.
 *
 * state column is null for nation-wide holidays and the state name (e.g. "Tamil Nadu")
 * for state-specific custom holidays the user adds.
 */
@Entity(
    tableName = "holidays",
    indices = [
        Index(value = ["date"]),
        Index(value = ["date", "name"], unique = true)
    ]
)
data class HolidayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val name: String,
    val isCustom: Boolean,
    val state: String?
)
