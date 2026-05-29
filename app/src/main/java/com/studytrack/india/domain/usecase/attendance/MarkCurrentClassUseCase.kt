package com.studytrack.india.domain.usecase.attendance

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.IndianClock
import javax.inject.Inject

sealed interface MarkCurrentResult {
    data class Marked(val subjectName: String) : MarkCurrentResult
    /** Multiple classes overlap the window — caller should let the user pick, then call [MarkCurrentClassUseCase.markChosen]. */
    data class NeedsChoice(val candidates: List<CurrentClass>) : MarkCurrentResult
    data object NoClassNow : MarkCurrentResult
    data object Holiday : MarkCurrentResult
    data object AlreadyMarked : MarkCurrentResult
    data class Error(val message: String) : MarkCurrentResult
}

/**
 * Manual counterpart to the geofence: marks PRESENT (source = MANUAL) for whichever class the
 * fixed timetable says is happening now. Resolves first; if exactly one class is in-window it
 * marks it, if several overlap it returns [MarkCurrentResult.NeedsChoice].
 */
class MarkCurrentClassUseCase @Inject constructor(
    private val resolve: ResolveCurrentClassUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val clock: IndianClock
) {
    suspend operator fun invoke(): MarkCurrentResult = when (val r = resolve()) {
        is CurrentClassResult.Holiday -> MarkCurrentResult.Holiday
        is CurrentClassResult.None -> MarkCurrentResult.NoClassNow
        is CurrentClassResult.Single -> mark(r.current)
        is CurrentClassResult.Multiple -> MarkCurrentResult.NeedsChoice(r.candidates)
    }

    /** Mark a specific candidate after the user picks from [MarkCurrentResult.NeedsChoice]. */
    suspend fun markChosen(current: CurrentClass): MarkCurrentResult = mark(current)

    private suspend fun mark(c: CurrentClass): MarkCurrentResult {
        val result = markAttendance(
            subjectId = c.subject.id,
            date = clock.today(),
            slotId = c.slot.id,
            postingId = null,
            status = AttendanceStatus.PRESENT,
            hoursAttended = null,
            markedSource = MarkedSource.MANUAL,
            notes = null
        )
        return when (result) {
            is AttendanceSaveResult.Success -> MarkCurrentResult.Marked(c.subject.name)
            is AttendanceSaveResult.DuplicateRecord -> MarkCurrentResult.AlreadyMarked
            is AttendanceSaveResult.DateOutOfPeriod -> MarkCurrentResult.Error("Date is outside the active period")
            is AttendanceSaveResult.Error -> MarkCurrentResult.Error(result.message)
            else -> MarkCurrentResult.Error("Couldn't mark (${result::class.simpleName})")
        }
    }
}
