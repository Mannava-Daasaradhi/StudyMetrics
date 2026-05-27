package com.studytrack.india.domain.usecase.study

import android.content.Context
import android.content.Intent
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.data.session.StudySessionService
import com.studytrack.india.data.session.StudySessionServiceCommands
import com.studytrack.india.data.session.StudySessionTickStateHolder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ResumeStudySessionUseCase @Inject constructor(
    private val stateHolder: StudySessionTickStateHolder,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) {
    operator fun invoke(): StudySessionResult {
        return try {
            val curr = stateHolder.current()
            if (curr !is StudySessionState.Paused) return StudySessionResult.NotPaused
            val intent = Intent(context, StudySessionService::class.java)
                .setAction(StudySessionServiceCommands.ACTION_RESUME)
            context.startService(intent)
            StudySessionResult.Resumed(curr.id)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "ResumeStudySessionUseCase")
            StudySessionResult.Error(t.message ?: "Unknown")
        }
    }
}
