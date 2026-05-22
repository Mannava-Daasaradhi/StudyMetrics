package com.studytrack.india.presentation.period

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.model.AcademicPeriod
import com.studytrack.india.domain.usecase.period.CreatePeriodUseCase
import com.studytrack.india.domain.usecase.period.GetPeriodByIdUseCase
import com.studytrack.india.domain.usecase.period.PeriodSaveResult
import com.studytrack.india.domain.usecase.period.UpdatePeriodUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PeriodEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPeriodById: GetPeriodByIdUseCase,
    private val getAppSettings: GetAppSettingsUseCase,
    private val createPeriod: CreatePeriodUseCase,
    private val updatePeriod: UpdatePeriodUseCase
) : ViewModel() {

    private val periodIdArg: Long = savedStateHandle.get<Long>(ARG_PERIOD_ID) ?: NEW_PERIOD_SENTINEL
    private val isEditingFlag: Boolean = periodIdArg != NEW_PERIOD_SENTINEL

    private val _uiState = MutableStateFlow(PeriodEditUiState(isLoading = true, isEditing = isEditingFlag))
    val uiState: StateFlow<PeriodEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PeriodEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PeriodEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val settings = getAppSettings().first()
            if (isEditingFlag) {
                val existing = getPeriodById(periodIdArg).first()
                if (existing == null) {
                    _events.tryEmit(PeriodEditEvent.PeriodNotFound)
                    return@launch
                }
                _uiState.value = PeriodEditUiState(
                    isLoading = false,
                    isEditing = true,
                    name = existing.name,
                    startDate = existing.startDate,
                    endDate = existing.endDate,
                    profileType = existing.profileType,
                    mbbsPhase = existing.mbbsPhase
                )
            } else {
                _uiState.value = PeriodEditUiState(
                    isLoading = false,
                    isEditing = false,
                    profileType = settings?.studentProfile ?: StudentProfile.ENGINEERING
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value.take(AcademicPeriod.MAX_NAME_LENGTH), nameError = null) }
    }

    fun onStartDateChange(date: LocalDate) {
        _uiState.update { it.copy(startDate = date, dateError = null) }
    }

    fun onEndDateChange(date: LocalDate) {
        _uiState.update { it.copy(endDate = date, dateError = null) }
    }

    fun onMbbsPhaseChange(phase: MbbsPhase) {
        _uiState.update { it.copy(mbbsPhase = phase, phaseError = null) }
    }

    fun onSave() {
        val state = _uiState.value
        val startDate = state.startDate
        val endDate = state.endDate
        if (startDate == null || endDate == null) {
            _uiState.update { it.copy(dateError = "Pick both dates") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result: PeriodSaveResult = if (state.isEditing) {
                updatePeriod(periodIdArg, state.name, startDate, endDate, state.mbbsPhase)
            } else {
                createPeriod(state.name, startDate, endDate, state.profileType, state.mbbsPhase)
            }
            applyResult(result)
        }
    }

    private fun applyResult(result: PeriodSaveResult) {
        when (result) {
            is PeriodSaveResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PeriodEditEvent.Saved)
            }
            PeriodSaveResult.BlankName ->
                _uiState.update { it.copy(isSubmitting = false, nameError = "Enter a name") }
            PeriodSaveResult.InvalidDateRange ->
                _uiState.update { it.copy(isSubmitting = false, dateError = "Start date must be before end date") }
            PeriodSaveResult.MissingPhase ->
                _uiState.update { it.copy(isSubmitting = false, phaseError = "Choose an MBBS phase") }
            PeriodSaveResult.UnexpectedPhase ->
                _uiState.update { it.copy(isSubmitting = false, phaseError = "Engineering periods do not have an MBBS phase") }
            PeriodSaveResult.NotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(PeriodEditEvent.PeriodNotFound)
            }
        }
    }

    companion object {
        const val ARG_PERIOD_ID: String = "periodId"
        const val NEW_PERIOD_SENTINEL: Long = -1L
    }
}
