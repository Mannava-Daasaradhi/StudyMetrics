package com.studytrack.india.domain.usecase.study

import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.StudySessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class CalculateDailyStudyMinutesUseCase @Inject constructor(
    private val repo: StudySessionRepository,
    private val clock: IndianClock
) {
    operator fun invoke(date: LocalDate = clock.today()): Flow<Int> {
        val zone = clock.now().zone
        val fromMs = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val toMs = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return repo.observeActiveMillisInRange(fromMs, toMs).map { ms ->
            (ms / 60_000L).toInt()
        }
    }
}
