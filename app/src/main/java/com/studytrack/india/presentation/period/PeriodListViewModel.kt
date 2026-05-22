package com.studytrack.india.presentation.period

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.period.DeletePeriodUseCase
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.period.GetAllPeriodsUseCase
import com.studytrack.india.domain.usecase.period.SetActivePeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PeriodListViewModel @Inject constructor(
    getAllPeriods: GetAllPeriodsUseCase,
    getActivePeriod: GetActivePeriodUseCase,
    private val setActivePeriod: SetActivePeriodUseCase,
    private val deletePeriod: DeletePeriodUseCase
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val uiState: StateFlow<PeriodListUiState> = combine(
        getAllPeriods(),
        getActivePeriod()
    ) { periods, active ->
        PeriodListUiState(
            isLoading = false,
            periods = periods,
            activePeriodId = active?.id
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PeriodListUiState(isLoading = true)
    )

    fun onSetActive(periodId: Long) {
        viewModelScope.launch {
            when (setActivePeriod(periodId)) {
                SetActivePeriodUseCase.Result.Success -> { }
                SetActivePeriodUseCase.Result.NotFound -> _errorMessage.value = "Period no longer exists"
                SetActivePeriodUseCase.Result.ProfileMismatch -> _errorMessage.value = "Period does not match current profile"
                SetActivePeriodUseCase.Result.NoSettings -> _errorMessage.value = "Settings not initialised"
            }
        }
    }

    fun onDelete(periodId: Long) {
        viewModelScope.launch {
            when (deletePeriod(periodId)) {
                DeletePeriodUseCase.Result.Success -> { }
                DeletePeriodUseCase.Result.NotFound -> _errorMessage.value = "Period no longer exists"
                DeletePeriodUseCase.Result.NoSettings -> _errorMessage.value = "Settings not initialised"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }
}
