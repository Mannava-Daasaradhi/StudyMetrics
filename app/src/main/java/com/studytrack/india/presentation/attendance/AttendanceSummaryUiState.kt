package com.studytrack.india.presentation.attendance

import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.PillarSummary

data class AttendanceSummaryUiState(
    val isLoading: Boolean = true,
    val activePeriod: AcademicPeriod? = null,
    val isMedical: Boolean = false,
    val subjects: List<AttendanceSummary> = emptyList(),
    val pillars: List<PillarSummary> = emptyList(),
    val errorMessage: String? = null
) {
    val hasActivePeriod: Boolean get() = activePeriod != null
}
