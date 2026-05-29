package com.studytrack.india.domain.usecase.wipe

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.WipeResult
import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.core.util.ExportPaths
import com.studytrack.india.core.util.PhotoStorage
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
import com.studytrack.india.domain.usecase.notification.CancelAllNotificationSchedulesUseCase
import com.studytrack.india.domain.usecase.prompt.CancelAllPromptsUseCase
import com.studytrack.india.domain.usecase.security.ResetDbEncryptionKeyUseCase
import com.studytrack.india.domain.usecase.study.CancelStudySessionUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WipeAllDataUseCase @Inject constructor(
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
    private val exportPaths: ExportPaths,
    private val backupPaths: BackupPaths,
    private val cancelAllPrompts: CancelAllPromptsUseCase,
    private val cancelStudySession: CancelStudySessionUseCase,
    private val cancelAllNotifications: CancelAllNotificationSchedulesUseCase,
    private val resetDbEncryptionKey: ResetDbEncryptionKeyUseCase,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(): WipeResult = withContext(io) {
        val failedSteps = mutableListOf<String>()

        // Cancel background workers and foreground services first
        try { cancelAllPrompts() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "WipeAllData.cancelPrompts")
            failedSteps += "cancel_prompts"
        }
        try { cancelStudySession() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "WipeAllData.cancelStudySession")
            failedSteps += "cancel_study_session"
        }
        try { cancelAllNotifications() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "WipeAllData.cancelNotifications")
            failedSteps += "cancel_notifications"
        }

        // Wipe DB tables (reverse FK order to avoid constraint violations)
        runStep("logbook", failedSteps) { logbookEntryRepo.deleteAll() }
        runStep("attendance", failedSteps) { attendanceRecordRepo.deleteAll() }
        runStep("study_sessions", failedSteps) { studySessionRepo.deleteAll() }
        runStep("qr_codes", failedSteps) { subjectQrCodeRepo.deleteAll() }
        runStep("geofences", failedSteps) { geofenceLocationRepo.deleteAll() }
        runStep("clinical_postings", failedSteps) { clinicalPostingRepo.deleteAll() }
        runStep("class_slots", failedSteps) { classSlotRepo.deleteAll() }
        runStep("subjects", failedSteps) { subjectRepo.deleteAll() }
        runStep("holidays", failedSteps) { holidayRepo.deleteAll() }
        runStep("academic_periods", failedSteps) { academicPeriodRepo.deleteAll() }

        // Wipe ALL filesDir contents (rule #13 / DPDP §13 right-to-erase): photos, exports,
        // backup staging, the backups/ dir itself, and crash logs. The dialog promises
        // "every byte of your study data on this device is gone" — including the encrypted
        // backup ZIP, which otherwise still holds a full copy of the user's data.
        runStep("photos", failedSteps) { photoStorage.wipeAll() }
        runStep("exports", failedSteps) { exportPaths.wipeAll() }
        runStep("backup_staging", failedSteps) { backupPaths.wipeStaging() }
        runStep("backups", failedSteps) { backupPaths.wipeBackups() }

        // Reset settings last (so error recovery can detect an incomplete wipe)
        runStep("settings_reset", failedSteps) { appSettingsRepo.reset() }

        // Module 18 — delete Keystore alias + .db file after clearAllTables.
        // The next launch generates a fresh AES key and a fresh encrypted DB.
        runStep("encryption_key", failedSteps) { resetDbEncryptionKey() }

        // Crash logs LAST: any crash recorded by runStep() during the wipe above is also
        // purged, so no diagnostic data survives the erase.
        runStep("crash_logs", failedSteps) { crashReporter.clearAllLogs() }

        if (failedSteps.isEmpty()) WipeResult.Success
        else WipeResult.PartialSuccess(failedSteps = failedSteps)
    }

    private suspend inline fun runStep(
        name: String,
        failed: MutableList<String>,
        block: () -> Unit
    ) {
        try { block() } catch (t: Throwable) {
            crashReporter.recordCrash(t, "WipeAllData.$name")
            failed += name
        }
    }
}
