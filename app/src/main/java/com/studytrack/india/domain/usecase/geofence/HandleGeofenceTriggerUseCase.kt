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
import com.studytrack.india.domain.usecase.attendance.MarkAttendanceUseCase
import com.studytrack.india.domain.usecase.holiday.IsHolidayUseCase
import kotlinx.coroutines.flow.first
import timber.log.Timber
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.abs

class HandleGeofenceTriggerUseCase @Inject constructor(
    private val geofenceRepo: GeofenceLocationRepository,
    private val subjectRepo: SubjectRepository,
    private val slotRepo: ClassSlotRepository,
    private val isHoliday: IsHolidayUseCase,
    private val markAttendance: MarkAttendanceUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) {
    suspend operator fun invoke(geofenceId: Long): GeofenceTriggerResult {
        return try {
            val geofence = geofenceRepo.getById(geofenceId)
                ?: return GeofenceTriggerResult.GeofenceNotFound.also {
                    Timber.w("Geofence trigger for missing id=$geofenceId — was the row deleted?")
                }
            val subject = subjectRepo.getById(geofence.subjectId)
                ?: return GeofenceTriggerResult.SubjectNotFound

            val today = clock.today()
            if (isHoliday(today)) {
                Timber.i("Geofence ENTER for ${subject.name} dropped — today ($today) is a holiday")
                return GeofenceTriggerResult.HolidayDropped
            }

            val nowTime = clock.currentTime()
            val dayOfWeek = today.dayOfWeek
            val slotsToday = slotRepo.observeBySubject(subject.id).first()
                .filter { it.dayOfWeek == dayOfWeek }

            val matched = slotsToday.firstOrNull { slot ->
                val diff = abs(ChronoUnit.MINUTES.between(slot.startTime, nowTime))
                diff <= GeofenceConstants.TRIGGER_WINDOW_MINUTES
            } ?: return GeofenceTriggerResult.NoSlotInWindow.also {
                Timber.i("Geofence ENTER for ${subject.name} at $nowTime: no slot in ±15 min on $dayOfWeek")
            }

            val saveResult = markAttendance(
                subjectId = subject.id,
                date = today,
                slotId = matched.id,
                postingId = null,
                status = AttendanceStatus.PRESENT,
                hoursAttended = null,
                markedSource = MarkedSource.GEOFENCE,
                notes = "Auto-marked at ${geofence.name}"
            )
            when (saveResult) {
                is AttendanceSaveResult.DuplicateRecord -> {
                    Timber.i("Geofence ENTER for slot=${matched.id}: already marked today")
                    GeofenceTriggerResult.AlreadyMarked
                }
                is AttendanceSaveResult.DateOutOfPeriod -> {
                    Timber.w("Geofence ENTER on $today fell outside period — subject=${subject.id}")
                    GeofenceTriggerResult.NoActivePeriod
                }
                else -> GeofenceTriggerResult.Marked(saveResult)
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "HandleGeofenceTriggerUseCase id=$geofenceId")
            GeofenceTriggerResult.Marked(AttendanceSaveResult.Error(t.message ?: "Unknown"))
        }
    }
}
