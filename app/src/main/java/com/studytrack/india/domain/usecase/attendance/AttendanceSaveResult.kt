package com.studytrack.india.domain.usecase.attendance

sealed interface AttendanceSaveResult {
    data class Success(val recordId: Long) : AttendanceSaveResult
    data object SubjectNotFound : AttendanceSaveResult
    data object SlotMismatch : AttendanceSaveResult
    data object PostingMismatch : AttendanceSaveResult
    data object ExclusivityViolation : AttendanceSaveResult
    data object HoursRequired : AttendanceSaveResult
    data object HoursForbidden : AttendanceSaveResult
    data object InvalidHours : AttendanceSaveResult
    data object DuplicateRecord : AttendanceSaveResult
    data object DateOutOfPeriod : AttendanceSaveResult
    data object NotFound : AttendanceSaveResult
    data class Error(val message: String) : AttendanceSaveResult
}
