package com.studytrack.india.domain.usecase.geofence

import com.studytrack.india.domain.usecase.attendance.AttendanceSaveResult

sealed interface GeofenceTriggerResult {
    data class Marked(val saveResult: AttendanceSaveResult) : GeofenceTriggerResult
    data object GeofenceNotFound : GeofenceTriggerResult
    data object SubjectNotFound : GeofenceTriggerResult
    data object HolidayDropped : GeofenceTriggerResult
    data object NoSlotInWindow : GeofenceTriggerResult
    data object NoActivePeriod : GeofenceTriggerResult
    data object AlreadyMarked : GeofenceTriggerResult
}
