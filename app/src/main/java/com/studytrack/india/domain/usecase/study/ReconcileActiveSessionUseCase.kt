package com.studytrack.india.domain.usecase.study

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.data.session.StudySessionService
import com.studytrack.india.data.session.StudySessionServiceCommands
import com.studytrack.india.data.session.StudySessionTickStateHolder
import com.studytrack.india.domain.repository.StudySessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ReconcileActiveSessionUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val stateHolder: StudySessionTickStateHolder,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke() {
        try {
            val active = repo.getActive() ?: return
            stateHolder.set(
                StudySessionState.Running(
                    id = active.id,
                    subject = active.subjectId,
                    startTimeMs = active.startTimeMs,
                    accumulatedPauseMs = active.pauseAccumulatedMs
                )
            )
            val intent = Intent(context, StudySessionService::class.java).apply {
                action = StudySessionServiceCommands.ACTION_START
                putExtra(StudySessionConstants.EXTRA_SESSION_ID, active.id)
            }
            ContextCompat.startForegroundService(context, intent)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ReconcileActiveSessionUseCase")
        }
    }
}
