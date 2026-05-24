package com.studytrack.india.presentation.holiday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.holiday.DeleteHolidayUseCase
import com.studytrack.india.domain.usecase.holiday.GetAllHolidaysUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class HolidayListViewModel @Inject constructor(
    getAllHolidays: GetAllHolidaysUseCase,
    private val deleteHoliday: DeleteHolidayUseCase
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val uiState: StateFlow<HolidayListUiState> = getAllHolidays()
        .map { holidays ->
            HolidayListUiState(
                isLoading = false,
                grouped = holidays
                    .groupBy { YearMonth.from(it.date) }
                    .map { (ym, list) -> MonthGroup(ym, list.sortedBy { it.date }) }
                    .sortedBy { it.month }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HolidayListUiState(isLoading = true)
        )

    fun onDelete(holidayId: Long) {
        viewModelScope.launch {
            when (deleteHoliday(holidayId)) {
                DeleteHolidayUseCase.Result.Success -> { }
                DeleteHolidayUseCase.Result.NotFound -> _errorMessage.value = "Holiday no longer exists"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }
}
