package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class UpdateLogbookEntryUseCase @Inject constructor(
    private val repo: LogbookEntryRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {

    suspend operator fun invoke(
        id: Long,
        date: LocalDate,
        logEntryType: LogEntryType,
        caseType: CaseType,
        patientInitials: String,
        diagnosis: String,
        procedureName: String,
        caseNotes: String,
        facultyName: String,
        photoAbsolutePath: String?
    ): LogbookSaveResult {
        return try {
            val validation = validate(
                logEntryType, patientInitials, diagnosis,
                procedureName, caseNotes, facultyName, date
            )
            if (validation != null) return validation

            if (date.isAfter(clock.today())) {
                return LogbookSaveResult.DateInFuture
            }

            val existing = repo.getById(id)
                ?: return LogbookSaveResult.Error("Entry not found (id=$id)")

            if (subjectRepo.getById(existing.subjectId) == null) {
                return LogbookSaveResult.SubjectNotFound
            }

            val updated = existing.copy(
                date = date,
                logEntryType = logEntryType,
                caseType = caseType,
                patientInitials = patientInitials.trim(),
                diagnosis = diagnosis.trim(),
                procedureName = procedureName.trim(),
                caseNotes = caseNotes.trim(),
                facultyName = facultyName.trim(),
                photoAbsolutePath = photoAbsolutePath,
                updatedAt = clock.now().toInstant().toEpochMilli()
            )
            repo.update(updated)
            LogbookSaveResult.Success(id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdateLogbookEntryUseCase id=$id")
            LogbookSaveResult.Error(t.message ?: "Unknown")
        }
    }
}
