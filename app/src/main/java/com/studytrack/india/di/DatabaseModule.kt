package com.studytrack.india.di

import android.content.Context
import androidx.room.Room
import com.studytrack.india.data.local.AppDatabase
import com.studytrack.india.data.local.dao.AcademicPeriodDao
import com.studytrack.india.data.local.dao.AppSettingsDao
import com.studytrack.india.data.local.dao.HolidayDao
import com.studytrack.india.data.local.dao.SubjectDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(*AppDatabase.MIGRATIONS)
            .build()

    @Provides fun provideAppSettingsDao(db: AppDatabase): AppSettingsDao = db.appSettingsDao()
    @Provides fun provideAcademicPeriodDao(db: AppDatabase): AcademicPeriodDao = db.academicPeriodDao()
    @Provides fun provideHolidayDao(db: AppDatabase): HolidayDao = db.holidayDao()
    @Provides fun provideSubjectDao(db: AppDatabase): SubjectDao = db.subjectDao()
}
