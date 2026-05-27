package com.studytrack.india.domain.usecase.notification

sealed interface NotificationDispatchResult {
    data object Prompted : NotificationDispatchResult
    data object Suppressed : NotificationDispatchResult
    data object SuppressedHoliday : NotificationDispatchResult
    data object SuppressedNoMatch : NotificationDispatchResult
    data object SubjectNotFound : NotificationDispatchResult
    data object SlotNotFound : NotificationDispatchResult
    data object PostingNotFound : NotificationDispatchResult
    data object WrongDay : NotificationDispatchResult
    data object StaleDate : NotificationDispatchResult
    data object NotMedical : NotificationDispatchResult
    data class Error(val message: String) : NotificationDispatchResult
}
