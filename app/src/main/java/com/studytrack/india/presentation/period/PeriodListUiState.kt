package com.studytrack.india.presentation.period

import com.studytrack.india.domain.model.AcademicPeriod

data class PeriodListUiState(
    val isLoading: Boolean = true,
    val periods: List<AcademicPeriod> = emptyList(),
    val activePeriodId: Long? = null,
    val errorMessage: String? = null
)
