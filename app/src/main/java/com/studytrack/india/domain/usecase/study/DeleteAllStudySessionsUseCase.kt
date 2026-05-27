package com.studytrack.india.domain.usecase.study

import android.content.Context
import android.content.Intent
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.session.StudySessionService
import com.studytrack.india.data.session.StudySessionServiceCommands
import com.studytrack.india.domain.repository.StudySessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class DeleteAllStudySessionsUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val crashReporter: CrashReporter,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke() {
        try {
            val cancel = Intent(context, StudySessionService::class.java)
                .setAction(StudySessionServiceCommands.ACTION_CANCEL)
            context.startService(cancel)
            repo.deleteAll()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DeleteAllStudySessionsUseCase")
        }
    }
}
