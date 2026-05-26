package com.studytrack.india.presentation.attendance

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class AttendanceRecordEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val subject: Subject? = null,
    val availableSlots: List<ClassSlot> = emptyList(),
    val availablePostings: List<ClinicalPosting> = emptyList(),
    val date: LocalDate? = null,
    val selectedSlotId: Long? = null,
    val selectedPostingId: Long? = null,
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val hoursText: String = "",
    val notes: String = "",
    val isSubmitting: Boolean = false,
    val dateError: String? = null,
    val linkError: String? = null,
    val hoursError: String? = null,
    val generalError: String? = null
) {
    val isPostingLinked: Boolean get() = selectedPostingId != null
    val canSave: Boolean
        get() = !isLoading && !isSubmitting && subject != null && date != null
}

sealed interface AttendanceRecordEditEvent {
    data object Saved : AttendanceRecordEditEvent
    data object NotFound : AttendanceRecordEditEvent
    data object SubjectNotFound : AttendanceRecordEditEvent
}
