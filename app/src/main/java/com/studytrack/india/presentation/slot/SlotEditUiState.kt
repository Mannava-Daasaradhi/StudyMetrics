package com.studytrack.india.presentation.slot

import com.studytrack.india.core.model.SessionType
import java.time.DayOfWeek
import java.time.LocalTime

data class SlotEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val subjectId: Long = -1L,
    val subjectName: String = "",
    val dayOfWeek: DayOfWeek? = null,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val roomNumber: String = "",
    val sessionType: SessionType = SessionType.REGULAR,
    val isSubmitting: Boolean = false,
    val timeError: String? = null,
    val dayError: String? = null,
    val generalError: String? = null
) {
    val canSave: Boolean
        get() = !isLoading && !isSubmitting && subjectId > 0L &&
            dayOfWeek != null && startTime != null && endTime != null
}

sealed interface SlotEditEvent {
    data object Saved : SlotEditEvent
    data object NotFound : SlotEditEvent
    data object SubjectNotFound : SlotEditEvent
}
