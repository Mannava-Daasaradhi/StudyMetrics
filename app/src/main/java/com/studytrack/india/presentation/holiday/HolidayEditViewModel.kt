package com.studytrack.india.presentation.holiday

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.model.Holiday
import com.studytrack.india.domain.usecase.holiday.AddCustomHolidayUseCase
import com.studytrack.india.domain.usecase.holiday.GetHolidayByIdUseCase
import com.studytrack.india.domain.usecase.holiday.HolidaySaveResult
import com.studytrack.india.domain.usecase.holiday.UpdateCustomHolidayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HolidayEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getById: GetHolidayByIdUseCase,
    private val addCustom: AddCustomHolidayUseCase,
    private val updateCustom: UpdateCustomHolidayUseCase
) : ViewModel() {

    private val holidayIdArg: Long = savedStateHandle.get<Long>(ARG_HOLIDAY_ID) ?: NEW_HOLIDAY_SENTINEL
    private val isEditingFlag: Boolean = holidayIdArg != NEW_HOLIDAY_SENTINEL

    private val _uiState = MutableStateFlow(HolidayEditUiState(isLoading = true, isEditing = isEditingFlag))
    val uiState: StateFlow<HolidayEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HolidayEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<HolidayEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            if (isEditingFlag) {
                val existing = getById(holidayIdArg)
                if (existing == null) {
                    _events.tryEmit(HolidayEditEvent.NotFound)
                    return@launch
                }
                if (!existing.isCustom) {
                    _events.tryEmit(HolidayEditEvent.NotEditable)
                    return@launch
                }
                _uiState.value = HolidayEditUiState(
                    isLoading = false,
                    isEditing = true,
                    isCustom = true,
                    name = existing.name,
                    date = existing.date,
                    state = existing.state.orEmpty()
                )
            } else {
                _uiState.value = HolidayEditUiState(isLoading = false, isEditing = false, isCustom = true)
            }
        }
    }

    fun onNameChange(v: String) {
        _uiState.update { it.copy(name = v.take(Holiday.MAX_NAME_LENGTH), nameError = null) }
    }

    fun onDateChange(d: LocalDate) {
        _uiState.update { it.copy(date = d, dateError = null) }
    }

    fun onStateChange(v: String) {
        _uiState.update { it.copy(state = v.take(Holiday.MAX_STATE_LENGTH)) }
    }

    fun onSave() {
        val state = _uiState.value
        val date = state.date ?: run {
            _uiState.update { it.copy(dateError = "Pick a date") }; return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result: HolidaySaveResult = if (state.isEditing) {
                updateCustom(holidayIdArg, state.name, date, state.state.takeIf { it.isNotBlank() })
            } else {
                addCustom(state.name, date, state.state.takeIf { it.isNotBlank() })
            }
            apply(result)
        }
    }

    private fun apply(result: HolidaySaveResult) {
        when (result) {
            is HolidaySaveResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(HolidayEditEvent.Saved)
            }
            HolidaySaveResult.BlankName ->
                _uiState.update { it.copy(isSubmitting = false, nameError = "Enter a name") }
            HolidaySaveResult.NotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(HolidayEditEvent.NotFound)
            }
            HolidaySaveResult.NotEditable -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(HolidayEditEvent.NotEditable)
            }
            HolidaySaveResult.DuplicateOnDate ->
                _uiState.update { it.copy(isSubmitting = false,
                    saveError = "A holiday with this name already exists on this date") }
        }
    }

    companion object {
        const val ARG_HOLIDAY_ID: String = "holidayId"
        const val NEW_HOLIDAY_SENTINEL: Long = -1L
    }
}
