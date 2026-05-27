package com.studytrack.india.domain.usecase.study

import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.repository.StudySessionRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class ObserveStudySessionsInRangeUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val clock: IndianClock
) {
    operator fun invoke(from: LocalDate, to: LocalDate): Flow<List<StudySession>> {
        val zone = clock.now().zone
        val fromMs = from.atStartOfDay(zone).toInstant().toEpochMilli()
        val toMs = to.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return repo.observeInRange(fromMs, toMs - 1)
    }
}
