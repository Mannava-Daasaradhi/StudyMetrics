package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.core.model.MarkedSource
import com.studytrack.india.core.util.GeofenceConstants
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.repository.ClassSlotRepository
import com.studytrack.india.domain.repository.GeofenceLocationRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.attendance.AttendanceSaveResult
import com.studytrack.india.domain.usecase.attendance.CurrentClass
import com.studytrack.india.domain.usecase.attendance.CurrentClassResult
import com.studytrack.india.domain.usecase.attendance.MarkAttendanceUseCase
import com.studytrack.india.domain.usecase.attendance.ResolveCurrentClassUseCase
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.abs

class HandleGeofenceTriggerUseCase @Inject constructor(
    private val geofenceRepo: GeofenceLocationRepository,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val resolveCurrentClass: ResolveCurrentClassUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(geofenceId: Long): GeofenceTriggerResult {
        return try {
            val geofence = geofenceRepo.getById(geofenceId)
                ?: return GeofenceTriggerResult.GeofenceNotFound.also {
                    Timber.w("Geofence trigger for missing id=$geofenceId — was the row deleted?")
                }

            val today = clock.today()
            if (isHoliday(today)) {
                Timber.i("Geofence ENTER dropped — today ($today) is a holiday")
                return GeofenceTriggerResult.HolidayDropped
            }

            // Campus geofence (no subject): resolve the current class across ALL active-period
            // subjects from the timetable; auto-marks the nearest if several overlap.
            if (geofence.subjectId == null) {
                return when (val r = resolveCurrentClass()) {
                    CurrentClassResult.Holiday -> GeofenceTriggerResult.HolidayDropped
                    CurrentClassResult.None -> GeofenceTriggerResult.NoSlotInWindow.also {
                        Timber.i("Campus geofence ENTER: no class within window now")
                    }
                    is CurrentClassResult.Single -> markFor(r.current, geofence.name, today)
                    is CurrentClassResult.Multiple -> markFor(r.candidates.first(), geofence.name, today)
                }
            }

            // Per-subject geofence: only that subject's slot within the window.
            val subject = subjectRepo.getById(geofence.subjectId!!)
                ?: return GeofenceTriggerResult.SubjectNotFound

            val nowTime = clock.currentTime()
            val dayOfWeek = today.dayOfWeek
            val matched = slotRepo.observeBySubject(subject.id).first()
                .filter { it.dayOfWeek == dayOfWeek }
                .firstOrNull { slot ->
                    abs(ChronoUnit.MINUTES.between(slot.startTime, nowTime)) <= GeofenceConstants.TRIGGER_WINDOW_MINUTES
                } ?: return GeofenceTriggerResult.NoSlotInWindow.also {
                    Timber.i("Geofence ENTER for ${subject.name} at $nowTime: no slot in ±15 min on $dayOfWeek")
                }

            markFor(CurrentClass(matched, subject), geofence.name, today)
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleGeofenceTriggerUseCase id=$geofenceId")
            GeofenceTriggerResult.Marked(AttendanceSaveResult.Error(t.message ?: "Unknown"))
        }
    }

    private suspend fun markFor(
        c: CurrentClass,
        geofenceName: String,
        today: LocalDate
    ): GeofenceTriggerResult {
        val saveResult = markAttendance(
            subjectId = c.subject.id,
            date = today,
            slotId = c.slot.id,
            postingId = null,
            status = AttendanceStatus.PRESENT,
            hoursAttended = null,
            markedSource = MarkedSource.GEOFENCE,
            notes = "Auto-marked at $geofenceName"
        )
        return when (saveResult) {
            is AttendanceSaveResult.DuplicateRecord -> GeofenceTriggerResult.AlreadyMarked
            is AttendanceSaveResult.DateOutOfPeriod -> GeofenceTriggerResult.NoActivePeriod
            else -> GeofenceTriggerResult.Marked(saveResult)
        }
    }
}
