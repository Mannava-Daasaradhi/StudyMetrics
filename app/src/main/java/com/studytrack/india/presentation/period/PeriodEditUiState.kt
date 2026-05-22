package com.studytrack.india.presentation.period

import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import java.time.LocalDate

data class PeriodEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val name: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val profileType: StudentProfile = StudentProfile.ENGINEERING,
    val mbbsPhase: MbbsPhase? = null,
    val isSubmitting: Boolean = false,
    val nameError: String? = null,
    val dateError: String? = null,
    val phaseError: String? = null
) {
    val isMedical: Boolean get() = profileType == StudentProfile.MEDICAL
    val canSave: Boolean
        get() = !isLoading && !isSubmitting &&
            name.isNotBlank() && startDate != null && endDate != null &&
            (!isMedical || mbbsPhase != null)
}

sealed interface PeriodEditEvent {
    data object Saved : PeriodEditEvent
    data object PeriodNotFound : PeriodEditEvent
}
