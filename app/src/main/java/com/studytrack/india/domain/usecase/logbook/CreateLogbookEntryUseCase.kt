package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.LogbookConstants
import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import java.time.LocalDate
import javax.inject.Inject

class CreateLogbookEntryUseCase @Inject constructor(
    private val repo: LogbookEntryRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {

    suspend operator fun invoke(
        subjectId: Long,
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

            if (subjectRepo.getById(subjectId) == null) {
                return LogbookSaveResult.SubjectNotFound
            }

            val now = clock.now().toInstant().toEpochMilli()
            val entry = LogbookEntry(
                id = 0L,
                subjectId = subjectId,
                date = date,
                logEntryType = logEntryType,
                caseType = caseType,
                patientInitials = patientInitials.trim(),
                diagnosis = diagnosis.trim(),
                procedureName = procedureName.trim(),
                caseNotes = caseNotes.trim(),
                facultyName = facultyName.trim(),
                photoAbsolutePath = photoAbsolutePath,
                createdAt = now,
                updatedAt = now
            )
            val newId = repo.insert(entry)
            if (newId <= 0L) {
                LogbookSaveResult.Error("Database returned invalid id")
            } else {
                LogbookSaveResult.Success(newId)
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "CreateLogbookEntryUseCase")
            LogbookSaveResult.Error(t.message ?: "Unknown")
        }
    }
}

internal fun validate(
    logEntryType: LogEntryType,
    patientInitials: String,
    diagnosis: String,
    procedureName: String,
    caseNotes: String,
    facultyName: String,
    date: LocalDate
): LogbookSaveResult? {
    val initials = patientInitials.trim()
    if (initials.isBlank()) return LogbookSaveResult.PatientInitialsBlank
    if (initials.length > LogbookConstants.MAX_PATIENT_INITIALS_LENGTH) {
        return LogbookSaveResult.PatientInitialsTooLong
    }
    val initialsPattern = Regex("^[A-Za-z.]+\$")
    if (!initials.matches(initialsPattern)) {
        return LogbookSaveResult.PatientInitialsContainsName
    }

    when (logEntryType) {
        LogEntryType.CASE -> {
            val d = diagnosis.trim()
            if (d.isBlank()) return LogbookSaveResult.DiagnosisRequired
            if (d.length > LogbookConstants.MAX_DIAGNOSIS_LENGTH) {
                return LogbookSaveResult.DiagnosisTooLong
            }
        }
        LogEntryType.PROCEDURE -> {
            val p = procedureName.trim()
            if (p.isBlank()) return LogbookSaveResult.ProcedureNameRequired
            if (p.length > LogbookConstants.MAX_PROCEDURE_NAME_LENGTH) {
                return LogbookSaveResult.ProcedureNameTooLong
            }
        }
    }

    if (caseNotes.length > LogbookConstants.MAX_CASE_NOTES_LENGTH) {
        return LogbookSaveResult.CaseNotesTooLong
    }
    if (facultyName.length > LogbookConstants.MAX_FACULTY_NAME_LENGTH) {
        return LogbookSaveResult.FacultyNameTooLong
    }

    return null
}
