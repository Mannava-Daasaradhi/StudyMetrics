package com.studytrack.india.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.studytrack.india.data.local.AppDatabase
import com.studytrack.india.data.local.dao.AcademicPeriodDao
import com.studytrack.india.data.local.dao.AppSettingsDao
import com.studytrack.india.data.local.dao.AttendanceRecordDao
import com.studytrack.india.data.local.dao.ClassSlotDao
import com.studytrack.india.data.local.dao.ClinicalPostingDao
import com.studytrack.india.data.local.dao.GeofenceLocationDao
import com.studytrack.india.data.local.dao.HolidayDao
import com.studytrack.india.data.local.dao.SubjectDao
import com.studytrack.india.data.local.dao.LogbookEntryDao
import com.studytrack.india.data.local.dao.StudySessionDao
import com.studytrack.india.data.local.dao.SubjectQrCodeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        sqlCipherFactory: SupportSQLiteOpenHelper.Factory
    ): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .openHelperFactory(sqlCipherFactory)
            .addMigrations(*AppDatabase.MIGRATIONS)
            // Why: NO destructive fallback. This app holds irreplaceable medical-logbook
            // data and is sideloaded (update = install new APK over old, rule #2 forbids
            // OTA). A missing/broken migration must crash loudly in testing rather than
            // silently wipe a student's term of data on update. Every schema bump MUST
            // ship a matching migration in AppDatabase.MIGRATIONS.
            .build()

    @Provides fun provideAppSettingsDao(db: AppDatabase): AppSettingsDao = db.appSettingsDao()
    @Provides fun provideAcademicPeriodDao(db: AppDatabase): AcademicPeriodDao = db.academicPeriodDao()
    @Provides fun provideHolidayDao(db: AppDatabase): HolidayDao = db.holidayDao()
    @Provides fun provideSubjectDao(db: AppDatabase): SubjectDao = db.subjectDao()
    @Provides fun provideClassSlotDao(db: AppDatabase): ClassSlotDao = db.classSlotDao()
    @Provides fun provideClinicalPostingDao(db: AppDatabase): ClinicalPostingDao = db.clinicalPostingDao()
    @Provides fun provideAttendanceRecordDao(db: AppDatabase): AttendanceRecordDao = db.attendanceRecordDao()
    @Provides fun provideGeofenceLocationDao(db: AppDatabase): GeofenceLocationDao = db.geofenceLocationDao()
    @Provides fun provideSubjectQrCodeDao(db: AppDatabase): SubjectQrCodeDao = db.subjectQrCodeDao()
    @Provides @Singleton fun provideLogbookEntryDao(db: AppDatabase): LogbookEntryDao = db.logbookEntryDao()
    @Provides @Singleton fun provideStudySessionDao(db: AppDatabase): StudySessionDao = db.studySessionDao()
}
