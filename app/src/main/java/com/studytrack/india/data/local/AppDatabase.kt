package com.studytrack.india.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import com.studytrack.india.data.local.dao.AcademicPeriodDao
import com.studytrack.india.data.local.dao.AppSettingsDao
import com.studytrack.india.data.local.dao.AttendanceRecordDao
import com.studytrack.india.data.local.dao.ClassSlotDao
import com.studytrack.india.data.local.dao.ClinicalPostingDao
import com.studytrack.india.data.local.dao.GeofenceLocationDao
import com.studytrack.india.data.local.dao.HolidayDao
import com.studytrack.india.data.local.dao.LogbookEntryDao
import com.studytrack.india.data.local.dao.SubjectDao
import com.studytrack.india.data.local.dao.SubjectQrCodeDao
import com.studytrack.india.data.local.entity.AcademicPeriodEntity
import com.studytrack.india.data.local.entity.AppSettingsEntity
import com.studytrack.india.data.local.entity.AttendanceRecordEntity
import com.studytrack.india.data.local.entity.ClassSlotEntity
import com.studytrack.india.data.local.entity.ClinicalPostingEntity
import com.studytrack.india.data.local.entity.GeofenceLocationEntity
import com.studytrack.india.data.local.entity.HolidayEntity
import com.studytrack.india.data.local.entity.LogbookEntryEntity
import com.studytrack.india.data.local.entity.SubjectEntity
import com.studytrack.india.data.local.entity.SubjectQrCodeEntity
import com.studytrack.india.data.local.migration.MIGRATION_1_2
import com.studytrack.india.data.local.migration.MIGRATION_2_3
import com.studytrack.india.data.local.migration.MIGRATION_3_4
import com.studytrack.india.data.local.migration.MIGRATION_4_5
import com.studytrack.india.data.local.migration.MIGRATION_5_6
import com.studytrack.india.data.local.migration.MIGRATION_6_7
import com.studytrack.india.data.local.migration.MIGRATION_7_8
import com.studytrack.india.data.local.dao.StudySessionDao
import com.studytrack.india.data.local.entity.StudySessionEntity
import com.studytrack.india.data.local.migration.MIGRATION_8_9
import com.studytrack.india.data.local.migration.MIGRATION_9_10
import com.studytrack.india.data.local.migration.MIGRATION_10_11
import com.studytrack.india.data.local.migration.MIGRATION_11_12
import com.studytrack.india.data.local.migration.MIGRATION_12_13

@Database(
    entities = [
        AppSettingsEntity::class,
        AcademicPeriodEntity::class,
        HolidayEntity::class,
        SubjectEntity::class,
        ClassSlotEntity::class,
        ClinicalPostingEntity::class,
        AttendanceRecordEntity::class,
        GeofenceLocationEntity::class,
        SubjectQrCodeEntity::class,
        LogbookEntryEntity::class,
        StudySessionEntity::class
    ],
    version = AppDatabase.VERSION,
    exportSchema = true
)
@TypeConverters(CommonTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun academicPeriodDao(): AcademicPeriodDao
    abstract fun holidayDao(): HolidayDao
    abstract fun subjectDao(): SubjectDao
    abstract fun classSlotDao(): ClassSlotDao
    abstract fun clinicalPostingDao(): ClinicalPostingDao
    abstract fun attendanceRecordDao(): AttendanceRecordDao
    abstract fun geofenceLocationDao(): GeofenceLocationDao
    abstract fun subjectQrCodeDao(): SubjectQrCodeDao
    abstract fun logbookEntryDao(): LogbookEntryDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        const val NAME: String = "studytrack.db"
        const val VERSION: Int = 13

        val MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13
        )
    }
}
