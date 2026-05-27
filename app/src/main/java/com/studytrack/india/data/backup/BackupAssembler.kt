package com.studytrack.india.data.backup

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat
import com.studytrack.india.core.model.BackupCounts
import com.studytrack.india.core.model.BackupManifest
import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.IntegrityHasher
import com.studytrack.india.core.util.PhotoStorage
import com.studytrack.india.data.backup.dto.AcademicPeriodDto
import com.studytrack.india.data.backup.dto.AttendanceRecordDto
import com.studytrack.india.data.backup.dto.ClassSlotDto
import com.studytrack.india.data.backup.dto.ClinicalPostingDto
import com.studytrack.india.data.backup.dto.GeofenceLocationDto
import com.studytrack.india.data.backup.dto.HolidayDto
import com.studytrack.india.data.backup.dto.LogbookEntryDto
import com.studytrack.india.data.backup.dto.StudySessionDto
import com.studytrack.india.data.backup.dto.SubjectDto
import com.studytrack.india.data.backup.dto.SubjectQrCodeDto
import com.studytrack.india.data.backup.dto.toDto
import com.studytrack.india.data.local.AppDatabase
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import java.io.File
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupAssembler @Inject constructor(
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
    private val hasher: IntegrityHasher,
    private val clock: IndianClock,
    private val paths: BackupPaths,
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher
) {

    suspend fun assemble(): File = withContext(io) {
        val stagingDir = paths.newStagingSubdir("bk")
        val dataDir = File(stagingDir, "data").apply { mkdirs() }

        val settings = appSettingsRepo.getOnce()
            ?: throw IllegalStateException("AppSettings not initialized")
        val periods = academicPeriodRepo.observeAll().first()
        val subjects = subjectRepo.observeAll().first()
        val holidays = holidayRepo.observeAll().first()
        val classSlots = classSlotRepo.observeAll().first()
        val clinicalPostings = clinicalPostingRepo.observeAll().first()
        val attendanceRecords = attendanceRecordRepo.observeAll().first()
        val geofenceLocations = geofenceLocationRepo.observeAll().first()
        val subjectQrCodes = subjectQrCodeRepo.observeAll().first()
        val logbookEntries = logbookEntryRepo.observeAll().first()
        val studySessions = studySessionRepo.observeAll().first()

        val json = serializer.json
        File(dataDir, "settings.json")
            .writeText(json.encodeToString(settings.toDto()))
        File(dataDir, "academic_periods.json")
            .writeText(json.encodeToString(ListSerializer(AcademicPeriodDto.serializer()), periods.map { it.toDto() }))
        File(dataDir, "subjects.json")
            .writeText(json.encodeToString(ListSerializer(SubjectDto.serializer()), subjects.map { it.toDto() }))
        File(dataDir, "holidays.json")
            .writeText(json.encodeToString(ListSerializer(HolidayDto.serializer()), holidays.map { it.toDto() }))
        File(dataDir, "class_slots.json")
            .writeText(json.encodeToString(ListSerializer(ClassSlotDto.serializer()), classSlots.map { it.toDto() }))
        File(dataDir, "clinical_postings.json")
            .writeText(json.encodeToString(ListSerializer(ClinicalPostingDto.serializer()), clinicalPostings.map { it.toDto() }))
        File(dataDir, "attendance_records.json")
            .writeText(json.encodeToString(ListSerializer(AttendanceRecordDto.serializer()), attendanceRecords.map { it.toDto() }))
        File(dataDir, "geofence_locations.json")
            .writeText(json.encodeToString(ListSerializer(GeofenceLocationDto.serializer()), geofenceLocations.map { it.toDto() }))
        File(dataDir, "subject_qr_codes.json")
            .writeText(json.encodeToString(ListSerializer(SubjectQrCodeDto.serializer()), subjectQrCodes.map { it.toDto() }))
        File(dataDir, "logbook_entries.json")
            .writeText(json.encodeToString(ListSerializer(LogbookEntryDto.serializer()), logbookEntries.map { it.toDto() }))
        File(dataDir, "study_sessions.json")
            .writeText(json.encodeToString(ListSerializer(StudySessionDto.serializer()), studySessions.map { it.toDto() }))

        val photosDir = File(stagingDir, "photos").apply { mkdirs() }
        val photos = photoStorage.listAllPersistedPhotos()
        photos.forEach { src ->
            try { src.copyTo(File(photosDir, src.name), overwrite = true) }
            catch (_: Exception) { /* skip unreadable file */ }
        }

        val hashHex = hasher.computeForDataDir(dataDir)

        val pm = context.packageManager.getPackageInfo(context.packageName, 0)
        val manifest = BackupManifest(
            schemaVersion = BackupManifest.CURRENT_SCHEMA_VERSION,
            dbVersion = AppDatabase.VERSION,
            appVersionName = pm.versionName ?: "1.0",
            appVersionCode = PackageInfoCompat.getLongVersionCode(pm).toInt(),
            generatedAtIso = clock.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            studentProfile = settings.studentProfile.name,
            counts = BackupCounts(
                academicPeriods = periods.size,
                subjects = subjects.size,
                holidays = holidays.size,
                classSlots = classSlots.size,
                clinicalPostings = clinicalPostings.size,
                attendanceRecords = attendanceRecords.size,
                geofenceLocations = geofenceLocations.size,
                subjectQrCodes = subjectQrCodes.size,
                logbookEntries = logbookEntries.size,
                studySessions = studySessions.size,
                photos = photos.size
            ),
            integrityHashHex = hashHex
        )
        File(stagingDir, "manifest.json").writeText(json.encodeToString(manifest))

        stagingDir
    }
}
