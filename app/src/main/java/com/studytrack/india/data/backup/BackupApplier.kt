package com.studytrack.india.data.backup

import android.content.Context
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.PhotoStorage
import com.studytrack.india.data.backup.dto.AcademicPeriodDto
import com.studytrack.india.data.backup.dto.AppSettingsDto
import com.studytrack.india.data.backup.dto.AttendanceRecordDto
import com.studytrack.india.data.backup.dto.ClassSlotDto
import com.studytrack.india.data.backup.dto.ClinicalPostingDto
import com.studytrack.india.data.backup.dto.GeofenceLocationDto
import com.studytrack.india.data.backup.dto.HolidayDto
import com.studytrack.india.data.backup.dto.LogbookEntryDto
import com.studytrack.india.data.backup.dto.StudySessionDto
import com.studytrack.india.data.backup.dto.SubjectDto
import com.studytrack.india.data.backup.dto.SubjectQrCodeDto
import com.studytrack.india.data.backup.dto.toDomain
import com.studytrack.india.di.IoDispatcher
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
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupApplier @Inject constructor(
    private val appSettingsRepo: AppSettingsRepository,
    private val academicPeriodRepo: AcademicPeriodRepository,
    private val subjectRepo: SubjectRepository,
    private val holidayRepo: HolidayRepository,
    private val classSlotRepo: ClassSlotRepository,
    private val clinicalPostingRepo: ClinicalPostingRepository,
    private val attendanceRecordRepo: AttendanceRecordRepository,
    private val geofenceLocationRepo: GeofenceLocationRepository,
    private val subjectQrCodeRepo: SubjectQrCodeRepository,
    private val logbookEntryRepo: LogbookEntryRepository,
    private val studySessionRepo: StudySessionRepository,
    private val photoStorage: PhotoStorage,
    private val serializer: BackupSerializer,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher
) {

    suspend fun apply(extractedDir: File) = withContext(io) {
        val json = serializer.json
        val dataDir = File(extractedDir, "data")
        val photosDir = File(extractedDir, "photos")

        val settings = readDto(json, File(dataDir, "settings.json"),
            AppSettingsDto.serializer())
        val periods = readList(json, File(dataDir, "academic_periods.json"),
            ListSerializer(AcademicPeriodDto.serializer()))
        val subjects = readList(json, File(dataDir, "subjects.json"),
            ListSerializer(SubjectDto.serializer()))
        val holidays = readList(json, File(dataDir, "holidays.json"),
            ListSerializer(HolidayDto.serializer()))
        val classSlots = readList(json, File(dataDir, "class_slots.json"),
            ListSerializer(ClassSlotDto.serializer()))
        val clinicalPostings = readList(json, File(dataDir, "clinical_postings.json"),
            ListSerializer(ClinicalPostingDto.serializer()))
        val attendanceRecords = readList(json, File(dataDir, "attendance_records.json"),
            ListSerializer(AttendanceRecordDto.serializer()))
        val geofenceLocations = readList(json, File(dataDir, "geofence_locations.json"),
            ListSerializer(GeofenceLocationDto.serializer()))
        val subjectQrCodes = readList(json, File(dataDir, "subject_qr_codes.json"),
            ListSerializer(SubjectQrCodeDto.serializer()))
        val logbookEntries = readList(json, File(dataDir, "logbook_entries.json"),
            ListSerializer(LogbookEntryDto.serializer()))
        val studySessions = readList(json, File(dataDir, "study_sessions.json"),
            ListSerializer(StudySessionDto.serializer()))

        // Replace photos: wipe existing, then copy from backup
        photoStorage.deleteAllPersistedPhotos()
        if (photosDir.exists()) {
            photosDir.listFiles()?.forEach { srcPhoto ->
                try { photoStorage.persistFromBackup(srcPhoto) } catch (t: Throwable) {
                    crashReporter.recordCrash(t, "BackupApplier.persistPhoto name=${srcPhoto.name}")
                }
            }
        }

        // Replace all DB tables (FK-order: periods → subjects → everything else)
        if (settings != null) appSettingsRepo.replace(settings.toDomain())
        academicPeriodRepo.replaceAll(periods.map { it.toDomain() })
        subjectRepo.replaceAll(subjects.map { it.toDomain() })
        holidayRepo.replaceAll(holidays.map { it.toDomain() })
        classSlotRepo.replaceAll(classSlots.map { it.toDomain() })
        clinicalPostingRepo.replaceAll(clinicalPostings.map { it.toDomain() })
        attendanceRecordRepo.replaceAll(attendanceRecords.map { it.toDomain() })
        geofenceLocationRepo.replaceAll(geofenceLocations.map { it.toDomain() })
        subjectQrCodeRepo.replaceAll(subjectQrCodes.map { it.toDomain() })
        logbookEntryRepo.replaceAll(logbookEntries.map { it.toDomain(context.filesDir) })
        studySessionRepo.replaceAll(studySessions.map { it.toDomain() })
    }

    private fun <T> readDto(json: Json, file: File, strategy: DeserializationStrategy<T>): T? {
        return try {
            if (!file.exists()) return null
            json.decodeFromString(strategy, file.readText())
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "BackupApplier.readDto file=${file.name}")
            null
        }
    }

    private fun <T> readList(json: Json, file: File, strategy: DeserializationStrategy<List<T>>): List<T> {
        return try {
            if (!file.exists()) return emptyList()
            json.decodeFromString(strategy, file.readText())
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "BackupApplier.readList file=${file.name}")
            emptyList()
        }
    }
}
