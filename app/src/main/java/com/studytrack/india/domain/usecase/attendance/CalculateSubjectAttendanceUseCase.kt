package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.model.AttendanceCategoryStatus
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.PostingProgress
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.AppSettingsRepository
import com.studytrack.india.domain.repository.AttendanceRecordRepository
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.ClinicalPostingRepository
import com.studytrack.india.domain.repository.HolidayRepository
import com.studytrack.india.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class CalculateSubjectAttendanceUseCase @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    private val slotRepo: ClassSlotRepository,
    private val postingRepo: ClinicalPostingRepository,
    private val attendanceRepo: AttendanceRecordRepository,
    private val holidayRepo: HolidayRepository,
    private val settingsRepo: AppSettingsRepository,
    private val clock: IndianClock
) {
    suspend operator fun invoke(subjectId: Long, asOfDate: LocalDate? = null): AttendanceSummary? {
        val subject = subjectRepo.getById(subjectId) ?: return null
        val period = periodRepo.getById(subject.academicPeriodId) ?: return null
        val settings = settingsRepo.getOnce() ?: return null

        val today = asOfDate ?: clock.today()
        val cappedAsOf = when {
            today.isBefore(period.startDate) -> period.startDate
            today.isAfter(period.endDate) -> period.endDate
            else -> today
        }

        val slots = slotRepo.observeBySubject(subjectId).first()
        val holidaysInPeriod = holidayRepo
            .observeInRange(period.startDate, period.endDate)
            .first()
            .map { it.date }
            .toSet()

        val heldFromSlots = slots.sumOf { slot ->
            countSlotOccurrencesInRange(slot, period.startDate, cappedAsOf) -
                holidayHits(slot, period.startDate, cappedAsOf, holidaysInPeriod)
        }
        val remainingFromSlots: Int = if (cappedAsOf.isBefore(period.endDate)) {
            slots.sumOf { slot ->
                countSlotOccurrencesInRange(slot, cappedAsOf.plusDays(1), period.endDate) -
                    holidayHits(slot, cappedAsOf.plusDays(1), period.endDate, holidaysInPeriod)
            }
        } else 0

        val records = attendanceRepo.getBySubjectInRange(subjectId, period.startDate, cappedAsOf)
        val adHocPast = records.count { it.slotId == null && it.postingId == null }

        // Mid-year opening balance: classes already held/attended before app tracking began.
        // Added to both held and attended so the running % reflects the student's true standing.
        val priorHeld = subject.priorHeld.coerceAtLeast(0)
        val priorAttended = subject.priorAttended.coerceIn(0, priorHeld)

        val totalAttended = records.count { it.countsAsAttended } + priorAttended

        val totalHeld = heldFromSlots + adHocPast + priorHeld
        val totalScheduled = totalHeld + remainingFromSlots

        // Float division per rule #3.
        val currentPercent: Float =
            if (totalHeld > 0) totalAttended.toFloat() / totalHeld.toFloat() * 100f else 0f
        val maxAchievablePercent: Float =
            if (totalScheduled > 0) (totalAttended + remainingFromSlots).toFloat() / totalScheduled.toFloat() * 100f else 100f

        val postings = postingRepo.observeBySubject(subjectId).first()
        val postingProgress: List<PostingProgress> = postings.map { posting ->
            val hoursDone = records
                .filter { it.postingId == posting.id }
                .sumOf { it.hoursAttended ?: 0 }
            PostingProgress(
                postingId = posting.id,
                department = posting.department,
                minHours = posting.minHours,
                hoursDone = hoursDone,
                hoursShort = (posting.minHours - hoursDone).coerceAtLeast(0)
            )
        }
        val totalHoursShort = postingProgress.sumOf { it.hoursShort }

        val threshold = settings.attendanceThreshold
        // Rule #4: DETAINED gated on maxAchievable, NOT current.
        val status: AttendanceCategoryStatus = when {
            totalScheduled > 0 && maxAchievablePercent < threshold -> AttendanceCategoryStatus.DETAINED
            totalHeld > 0 && currentPercent < threshold -> AttendanceCategoryStatus.AT_RISK
            else -> AttendanceCategoryStatus.OK
        }

        return AttendanceSummary(
            subjectId = subjectId,
            subjectName = subject.name,
            subjectCode = subject.code,
            subjectColor = subject.subjectColor,
            subjectType = subject.subjectType,
            classType = subject.classType,
            totalHeld = totalHeld,
            totalAttended = totalAttended,
            totalScheduled = totalScheduled,
            currentPercent = currentPercent,
            maxAchievablePercent = maxAchievablePercent,
            status = status,
            thresholdPercent = threshold,
            postingProgress = postingProgress,
            totalHoursShort = totalHoursShort
        )
    }

    private fun countSlotOccurrencesInRange(slot: ClassSlot, start: LocalDate, end: LocalDate): Int {
        if (start.isAfter(end)) return 0
        var count = 0
        var date = start
        while (!date.isAfter(end)) {
            if (date.dayOfWeek == slot.dayOfWeek) count++
            date = date.plusDays(1)
        }
        return count
    }

    private fun holidayHits(
        slot: ClassSlot, start: LocalDate, end: LocalDate, holidays: Set<LocalDate>
    ): Int = holidays.count { d ->
        d.dayOfWeek == slot.dayOfWeek && !d.isBefore(start) && !d.isAfter(end)
    }
}
