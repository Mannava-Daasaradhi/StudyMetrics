package com.studytrack.india.di

import com.studytrack.india.data.repository.AcademicPeriodRepositoryImpl
import com.studytrack.india.data.repository.AppSettingsRepositoryImpl
import com.studytrack.india.data.repository.HolidayRepositoryImpl
import com.studytrack.india.data.repository.SubjectRepositoryImpl
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.HolidayRepository
import com.studytrack.india.domain.repository.SubjectRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAppSettingsRepository(impl: AppSettingsRepositoryImpl): AppSettingsRepository

    @Binds @Singleton
    abstract fun bindAcademicPeriodRepository(impl: AcademicPeriodRepositoryImpl): AcademicPeriodRepository

    @Binds @Singleton
    abstract fun bindHolidayRepository(impl: HolidayRepositoryImpl): HolidayRepository

    @Binds @Singleton
    abstract fun bindSubjectRepository(impl: SubjectRepositoryImpl): SubjectRepository
}
