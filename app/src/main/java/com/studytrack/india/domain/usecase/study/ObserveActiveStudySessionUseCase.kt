package com.studytrack.india.domain.usecase.study

import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.repository.StudySessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveActiveStudySessionUseCase @Inject constructor(
    private val repo: StudySessionRepository
) {
    operator fun invoke(): Flow<StudySession?> = repo.observeActive()
}
