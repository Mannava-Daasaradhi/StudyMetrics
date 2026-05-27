package com.studytrack.india.domain.usecase.study

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.domain.repository.StudySessionRepository
import javax.inject.Inject

class UpdateStudySessionNotesUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(id: Long, notes: String): StudySessionResult {
        return try {
            if (notes.length > StudySessionConstants.MAX_NOTES_LENGTH) {
                return StudySessionResult.NotesTooLong
            }
            val existing = repo.getById(id) ?: return StudySessionResult.NoActiveSession
            repo.update(existing.copy(
                notes = notes.trim(),
                updatedAt = clock.now().toInstant().toEpochMilli()
            ))
            StudySessionResult.Stopped(id, existing.activeDurationMs ?: 0L)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "UpdateStudySessionNotesUseCase id=$id")
            StudySessionResult.Error(t.message ?: "Unknown")
        }
    }
}
