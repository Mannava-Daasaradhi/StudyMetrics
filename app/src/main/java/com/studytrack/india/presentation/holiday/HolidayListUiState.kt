package com.studytrack.india.presentation.holiday

import com.studytrack.india.domain.model.Holiday
import java.time.YearMonth

data class HolidayListUiState(
    val isLoading: Boolean = true,
    val grouped: List<MonthGroup> = emptyList(),
    val errorMessage: String? = null
)

data class MonthGroup(val month: YearMonth, val holidays: List<Holiday>)
