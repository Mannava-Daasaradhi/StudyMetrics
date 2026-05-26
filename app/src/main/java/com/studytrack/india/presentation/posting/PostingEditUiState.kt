package com.studytrack.india.presentation.posting

import com.studytrack.india.domain.model.ClinicalPosting
import java.time.LocalDate

data class PostingEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val subjectId: Long = -1L,
    val subjectName: String = "",
    val department: String = "",
    val postingStartDate: LocalDate? = null,
    val postingEndDate: LocalDate? = null,
    val minHoursText: String = "",
    val isSubmitting: Boolean = false,
    val deptError: String? = null,
    val dateError: String? = null,
    val hoursError: String? = null,
    val generalError: String? = null
) {
    val canSave: Boolean
        get() = !isLoading && !isSubmitting && subjectId > 0L &&
            department.isNotBlank() && postingStartDate != null && postingEndDate != null &&
            minHoursText.toIntOrNull()?.let { it in ClinicalPosting.MIN_HOURS..ClinicalPosting.MAX_HOURS } == true
}

sealed interface PostingEditEvent {
    data object Saved : PostingEditEvent
    data object NotFound : PostingEditEvent
    data object SubjectNotFound : PostingEditEvent
    data object NotMedical : PostingEditEvent
}
