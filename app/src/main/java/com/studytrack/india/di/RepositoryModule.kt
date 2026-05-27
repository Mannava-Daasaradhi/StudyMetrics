package com.studytrack.india.di

import com.studytrack.india.data.repository.AcademicPeriodRepositoryImpl
import com.studytrack.india.data.repository.AppSettingsRepositoryImpl
import com.studytrack.india.data.repository.AttendanceRecordRepositoryImpl
import com.studytrack.india.data.repository.ClassSlotRepositoryImpl
import com.studytrack.india.data.repository.ClinicalPostingRepositoryImpl
import com.studytrack.india.data.repository.GeofenceLocationRepositoryImpl
import com.studytrack.india.data.repository.HolidayRepositoryImpl
import com.studytrack.india.data.repository.LogbookEntryRepositoryImpl
import com.studytrack.india.data.repository.StudySessionRepositoryImpl
import com.studytrack.india.data.repository.SubjectQrCodeRepositoryImpl
import com.studytrack.india.data.repository.SubjectRepositoryImpl
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.repository.HolidayRepository
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.StudySessionRepository
import com.studytrack.india.domain.repository.SubjectQrCodeRepository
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

    @Binds @Singleton
    abstract fun bindClassSlotRepository(impl: ClassSlotRepositoryImpl): ClassSlotRepository

    @Binds @Singleton
    abstract fun bindClinicalPostingRepository(impl: ClinicalPostingRepositoryImpl): ClinicalPostingRepository

    @Binds @Singleton
    abstract fun bindAttendanceRecordRepository(impl: AttendanceRecordRepositoryImpl): AttendanceRecordRepository

    @Binds @Singleton
    abstract fun bindGeofenceLocationRepository(impl: GeofenceLocationRepositoryImpl): GeofenceLocationRepository

    @Binds @Singleton
    abstract fun bindSubjectQrCodeRepository(impl: SubjectQrCodeRepositoryImpl): SubjectQrCodeRepository

    @Binds @Singleton
    abstract fun bindLogbookEntryRepository(impl: LogbookEntryRepositoryImpl): LogbookEntryRepository

    @Binds @Singleton
    abstract fun bindStudySessionRepository(impl: StudySessionRepositoryImpl): StudySessionRepository
}
