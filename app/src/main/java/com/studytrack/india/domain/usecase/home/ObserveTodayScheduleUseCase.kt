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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Today's [TodayScheduleItem]s — one per `ClassSlot` whose
 * `dayOfWeek` equals `clock.today().dayOfWeek` across all subjects
 * in the active period. Each item is enriched with:
 *   - the owning Subject
 *   - the already-recorded AttendanceStatus (if any) for the
 *     (subject, today, slot) triple
 *   - the holiday flag for today (single computation, applied to
 *     every item)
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
    operator fun invoke(): Flow<List<TodayScheduleItem>> = flow {
        val today = clock.today()
        val todayDow = today.dayOfWeek
        val isHol = isHoliday(today)
        val subjects = getActiveSubjects().first()
        val items = mutableListOf<TodayScheduleItem>()
        subjects.forEach { subject ->
            // Why: ClassSlotRepository exposes observeBySubject (Flow), not a suspend getBySubject.
            val slots = slotRepo.observeBySubject(subject.id).first()
                .filter { it.dayOfWeek == todayDow }
            slots.forEach { slot ->
                val existing = attendanceRepo.findExisting(
                    subjectId = subject.id,
                    date = today,
                    slotId = slot.id,
                    postingId = null
                )
                items.add(
                    TodayScheduleItem(
                        slot = slot,
                        subject = subject,
                        markedStatus = existing?.status,
                        isHoliday = isHol
                    )
                )
            }
        }
        // Sort by start time
        emit(items.sortedBy { it.slot.startTime })
    }.flowOn(Dispatchers.IO)
}
