package com.studytrack.india.domain.usecase.study

import android.content.Context
import android.content.Intent
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.data.session.StudySessionService
import com.studytrack.india.data.session.StudySessionServiceCommands
import com.studytrack.india.data.session.StudySessionTickStateHolder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class StopStudySessionUseCase @Inject constructor(
    private val stateHolder: StudySessionTickStateHolder,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) {
    operator fun invoke(): StudySessionResult {
        return try {
            val curr = stateHolder.current()
            if (curr is StudySessionState.Idle) return StudySessionResult.NoActiveSession
            val sessionId = curr.sessionId ?: -1L
            val nowMs = clock.now().toInstant().toEpochMilli()
            val activeMs = curr.elapsedMs(nowMs)
            val intent = Intent(context, StudySessionService::class.java)
                .setAction(StudySessionServiceCommands.ACTION_STOP)
            context.startService(intent)
            StudySessionResult.Stopped(sessionId, activeMs)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "StopStudySessionUseCase")
            StudySessionResult.Error(t.message ?: "Unknown")
        }
    }
}
