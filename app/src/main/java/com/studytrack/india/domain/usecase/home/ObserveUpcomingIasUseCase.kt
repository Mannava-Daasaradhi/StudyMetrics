package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.UpcomingIa
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Returns IA dates within the next [windowDays] (default 14)
 * across all active-period subjects, sorted ascending by date.
 *
 * Both `internalAssessmentDate1` and `internalAssessmentDate2` are
 * considered. Past dates are filtered out.
 */
class ObserveUpcomingIasUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val clock: IndianClock
) {
    operator fun invoke(windowDays: Long = 14L): Flow<List<UpcomingIa>> = flow {
        val today = clock.today()
        val cutoff = today.plusDays(windowDays)
        val subjects = getActiveSubjects().first()
        val out = mutableListOf<UpcomingIa>()
        subjects.forEach { subj ->
            subj.internalAssessmentDate1
                ?.takeIf { !it.isBefore(today) && !it.isAfter(cutoff) }
                ?.let { d ->
                    val days = ChronoUnit.DAYS.between(today, d).toInt()
                    out.add(UpcomingIa(subj, d, days))
                }
            subj.internalAssessmentDate2
                ?.takeIf { !it.isBefore(today) && !it.isAfter(cutoff) }
                ?.let { d ->
                    val days = ChronoUnit.DAYS.between(today, d).toInt()
                    out.add(UpcomingIa(subj, d, days))
                }
        }
        emit(out.sortedBy { it.date })
    }.flowOn(Dispatchers.IO)
}
