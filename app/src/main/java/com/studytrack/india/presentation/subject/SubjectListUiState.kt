package com.studytrack.india.presentation.subject

import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.Subject

data class SubjectListUiState(
    val isLoading: Boolean = true,
    val activePeriod: AcademicPeriod? = null,
    val subjects: List<Subject> = emptyList(),
    val errorMessage: String? = null
) {
    val hasActivePeriod: Boolean get() = activePeriod != null
}
