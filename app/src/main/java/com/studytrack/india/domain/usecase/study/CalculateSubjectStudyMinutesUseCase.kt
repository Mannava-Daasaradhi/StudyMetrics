package com.studytrack.india.domain.usecase.study

import com.studytrack.india.domain.repository.StudySessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CalculateSubjectStudyMinutesUseCase @Inject constructor(
    private val repo: StudySessionRepository
) {
    operator fun invoke(subjectId: Long): Flow<Int> =
        repo.observeActiveMillisForSubject(subjectId).map { ms -> (ms / 60_000L).toInt() }
}
