package com.studytrack.india.domain.usecase.study

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.data.session.StudySessionService
import com.studytrack.india.data.session.StudySessionServiceCommands
import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.repository.StudySessionRepository
import com.studytrack.india.domain.repository.SubjectRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class StartStudySessionUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(
        subjectId: Long?,
        notes: String
    ): StudySessionResult {
        return try {
            if (repo.getActive() != null) return StudySessionResult.AlreadyActive
            if (subjectId != null && subjectRepo.getById(subjectId) == null) {
                return StudySessionResult.SubjectNotFound
            }
            if (notes.length > StudySessionConstants.MAX_NOTES_LENGTH) {
                return StudySessionResult.NotesTooLong
            }
            val nowMs = clock.now().toInstant().toEpochMilli()
            val draft = StudySession(
                id = 0L,
                subjectId = subjectId,
                startTimeMs = nowMs,
                endTimeMs = null,
                pauseAccumulatedMs = 0L,
                notes = notes.trim(),
                createdAt = nowMs,
                updatedAt = nowMs
            )
            val newId = repo.insert(draft)
            if (newId <= 0L) return StudySessionResult.Error("Insert returned $newId")
            val intent = Intent(context, StudySessionService::class.java).apply {
                action = StudySessionServiceCommands.ACTION_START
                putExtra(StudySessionConstants.EXTRA_SESSION_ID, newId)
            }
            ContextCompat.startForegroundService(context, intent)
            StudySessionResult.Started(newId)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StartStudySessionUseCase")
            StudySessionResult.Error(t.message ?: "Unknown")
        }
    }
}
