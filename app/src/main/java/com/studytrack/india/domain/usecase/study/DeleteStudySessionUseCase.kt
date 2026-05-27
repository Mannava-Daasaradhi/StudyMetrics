package com.studytrack.india.domain.usecase.study

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.StudySessionRepository
import javax.inject.Inject

class DeleteStudySessionUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(id: Long): Boolean {
        return try { repo.deleteById(id) > 0 } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DeleteStudySessionUseCase id=$id"); false
        }
    }
}
