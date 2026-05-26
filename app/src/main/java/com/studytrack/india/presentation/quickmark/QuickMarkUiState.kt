package com.studytrack.india.presentation.quickmark

import com.studytrack.india.core.model.AttendanceStatus
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

data class QuickMarkUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val slot: ClassSlot? = null,
    val date: LocalDate? = null,
    val selectedStatus: AttendanceStatus = AttendanceStatus.PRESENT,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val alreadyMarked: Boolean = false
)

sealed interface QuickMarkEvent {
    data class ShowMessage(val text: String) : QuickMarkEvent
    data object NavigateBack : QuickMarkEvent
}
