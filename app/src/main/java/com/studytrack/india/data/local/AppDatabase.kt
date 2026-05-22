package com.studytrack.india.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import com.studytrack.india.data.local.dao.AcademicPeriodDao
import com.studytrack.india.data.local.dao.AppSettingsDao
import com.studytrack.india.data.local.entity.AcademicPeriodEntity
import com.studytrack.india.data.local.entity.AppSettingsEntity
import com.studytrack.india.data.local.migration.MIGRATION_1_2

@Database(
    entities = [
        AppSettingsEntity::class,
        AcademicPeriodEntity::class
    ],
    version = AppDatabase.VERSION,
    exportSchema = true
)
@TypeConverters(CommonTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun academicPeriodDao(): AcademicPeriodDao

    companion object {
        const val NAME: String = "studytrack.db"
        const val VERSION: Int = 2

        val MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
    }
}
