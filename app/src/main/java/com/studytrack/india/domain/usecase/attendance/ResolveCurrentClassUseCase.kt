package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.util.GeofenceConstants
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.abs

/** A class happening now (within the attendance window): the slot + its owning subject. */
data class CurrentClass(val slot: ClassSlot, val subject: Subject)

sealed interface CurrentClassResult {
    data object Holiday : CurrentClassResult
    data object None : CurrentClassResult
    data class Single(val current: CurrentClass) : CurrentClassResult
    data class Multiple(val candidates: List<CurrentClass>) : CurrentClassResult
}

/**
 * Resolves which class is happening *now* across all active-period subjects, using the fixed
 * timetable: a slot today whose `startTime` is within ±[GeofenceConstants.TRIGGER_WINDOW_MINUTES]
 * of the current IST time, on a non-holiday. Shared by the campus geofence trigger and the manual
 * "mark current class" action. Candidates are sorted nearest-first.
 */
class ResolveCurrentClassUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val clock: IndianClock
) {
    suspend operator fun invoke(): CurrentClassResult {
        val today = clock.today()
        if (isHoliday(today)) return CurrentClassResult.Holiday
        val now = clock.currentTime()
        val dow = today.dayOfWeek
        val subjectsById = getActiveSubjects().first().associateBy { it.id }
        val candidates = slotRepo.observeByDay(dow).first()
            .filter { subjectsById.containsKey(it.subjectId) }
            .filter { abs(ChronoUnit.MINUTES.between(it.startTime, now)) <= GeofenceConstants.TRIGGER_WINDOW_MINUTES }
            .sortedBy { abs(ChronoUnit.MINUTES.between(it.startTime, now)) }
            .map { CurrentClass(it, subjectsById.getValue(it.subjectId)) }
        return when (candidates.size) {
            0 -> CurrentClassResult.None
            1 -> CurrentClassResult.Single(candidates.first())
            else -> CurrentClassResult.Multiple(candidates)
        }
    }
}
