package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.TodayScheduleItem
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Today's [TodayScheduleItem]s — one per `ClassSlot` whose `dayOfWeek` equals
 * `clock.today().dayOfWeek` across all subjects in the active period. Each item is
 * enriched with the owning Subject, the already-recorded AttendanceStatus (if any)
 * for the (subject, today, slot) triple, and the holiday flag for today.
 *
 * Why combine(): this is a REACTIVE stream — it re-emits whenever the active subjects,
 * today's slots, or today's attendance change, so creating a slot or marking attendance
 * updates the Home screen live (the previous flow{}+first() implementation emitted once
 * and completed, leaving Home stale until an app restart).
 */
class ObserveTodayScheduleUseCase @Inject constructor(
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val slotRepo: ClassSlotRepository,
    @Suppress("UnusedPrivateMember")
    private val subjectRepo: SubjectRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val isHoliday: IsHolidayUseCase,
    private val clock: IndianClock
) {
    operator fun invoke(): Flow<List<TodayScheduleItem>> {
        val today = clock.today()
        val todayDow = today.dayOfWeek
        return combine(
            getActiveSubjects(),
            slotRepo.observeByDay(todayDow),
            attendanceRepo.observeByDay(today)
        ) { subjects, slots, dayAttendance ->
            val isHol = isHoliday(today)
            val subjectsById = subjects.associateBy { it.id }
            slots
                .mapNotNull { slot ->
                    val subject = subjectsById[slot.subjectId] ?: return@mapNotNull null
                    val existing = dayAttendance.firstOrNull {
                        it.subjectId == subject.id && it.slotId == slot.id && it.postingId == null
                    }
                    TodayScheduleItem(
                        slot = slot,
                        subject = subject,
                        markedStatus = existing?.status,
                        isHoliday = isHol
                    )
                }
                .sortedBy { it.slot.startTime }
        }.flowOn(Dispatchers.IO)
    }
}
