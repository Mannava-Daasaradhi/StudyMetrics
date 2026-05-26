package com.studytrack.india.domain.usecase.posting

sealed interface PostingSaveResult {
    data class Success(val postingId: Long) : PostingSaveResult
    data object BlankDepartment : PostingSaveResult
    data object InvalidDateRange : PostingSaveResult
    data object InvalidHours : PostingSaveResult
    data object SubjectNotFound : PostingSaveResult
    data object NotMedical : PostingSaveResult
    data object PeriodNotFound : PostingSaveResult
    data object NotFound : PostingSaveResult
    data class Error(val message: String) : PostingSaveResult
}
