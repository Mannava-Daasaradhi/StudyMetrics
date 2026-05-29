package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

sealed interface MarkAllTodayResult {
    /** [marked] newly marked Present; [skipped] already-marked or rejected. */
    data class Done(val marked: Int, val skipped: Int) : MarkAllTodayResult
    data object Holiday : MarkAllTodayResult
    data object NoClassesToday : MarkAllTodayResult
}

/**
 * Batch action for the medical batch (who attend together): marks PRESENT (source = MANUAL) for
 * every one of today's scheduled class slots across all active-period subjects. Already-marked
 * slots are skipped (no duplicates); holidays are a no-op.
 */
class MarkAllTodayUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val clock: IndianClock
) {
    suspend operator fun invoke(): MarkAllTodayResult {
        val today = clock.today()
        if (isHoliday(today)) return MarkAllTodayResult.Holiday
        val dow = today.dayOfWeek
        val subjectsById = getActiveSubjects().first().associateBy { it.id }
        val slots = slotRepo.observeByDay(dow).first()
            .filter { subjectsById.containsKey(it.subjectId) }
        if (slots.isEmpty()) return MarkAllTodayResult.NoClassesToday

        var marked = 0
        var skipped = 0
        slots.forEach { slot ->
            val result = markAttendance(
                subjectId = slot.subjectId,
                date = today,
                slotId = slot.id,
                postingId = null,
                status = AttendanceStatus.PRESENT,
                hoursAttended = null,
                markedSource = MarkedSource.MANUAL,
                notes = null
            )
            if (result is AttendanceSaveResult.Success) marked++ else skipped++
        }
        return MarkAllTodayResult.Done(marked, skipped)
    }
}
