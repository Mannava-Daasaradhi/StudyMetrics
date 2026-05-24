package com.studytrack.india.presentation.holiday

import java.time.LocalDate

data class HolidayEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val isCustom: Boolean = true,
    val name: String = "",
    val date: LocalDate? = null,
    val state: String = "",
    val isSubmitting: Boolean = false,
    val nameError: String? = null,
    val dateError: String? = null,
    val saveError: String? = null
) {
    val canSave: Boolean
        get() = !isLoading && !isSubmitting && isCustom &&
            name.isNotBlank() && date != null
}

sealed interface HolidayEditEvent {
    data object Saved : HolidayEditEvent
    data object NotFound : HolidayEditEvent
    data object NotEditable : HolidayEditEvent
}
