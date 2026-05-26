package com.studytrack.india.presentation.slot

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.SessionType
import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.slot.CreateSlotUseCase
import com.studytrack.india.domain.usecase.slot.GetSlotByIdUseCase
import com.studytrack.india.domain.usecase.slot.SlotSaveResult
import com.studytrack.india.domain.usecase.slot.UpdateSlotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class SlotEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val subjectRepo: SubjectRepository,
    private val getSlotById: GetSlotByIdUseCase,
    private val createSlot: CreateSlotUseCase,
    private val updateSlot: UpdateSlotUseCase
) : ViewModel() {

    private val subjectIdArg: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L
    private val slotIdArg: Long = savedStateHandle.get<Long>(ARG_SLOT_ID) ?: NEW_SLOT_SENTINEL
    private val isEditingFlag: Boolean = slotIdArg != NEW_SLOT_SENTINEL

    private val _uiState = MutableStateFlow(SlotEditUiState(isLoading = true, isEditing = isEditingFlag))
    val uiState: StateFlow<SlotEditUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SlotEditEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<SlotEditEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectIdArg)
            if (subject == null) {
                _events.tryEmit(SlotEditEvent.SubjectNotFound)
                return@launch
            }
            if (isEditingFlag) {
                val existing = getSlotById.once(slotIdArg)
                if (existing == null) {
                    _events.tryEmit(SlotEditEvent.NotFound)
                    return@launch
                }
                _uiState.value = SlotEditUiState(
                    isLoading = false,
                    isEditing = true,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    dayOfWeek = existing.dayOfWeek,
                    startTime = existing.startTime,
                    endTime = existing.endTime,
                    roomNumber = existing.roomNumber.orEmpty(),
                    sessionType = existing.sessionType
                )
            } else {
                _uiState.value = SlotEditUiState(
                    isLoading = false,
                    isEditing = false,
                    subjectId = subject.id,
                    subjectName = subject.name,
                    sessionType = SessionType.REGULAR
                )
            }
        }
    }

    fun onDayChange(day: DayOfWeek) { _uiState.update { it.copy(dayOfWeek = day, dayError = null) } }
    fun onStartTimeChange(time: LocalTime) { _uiState.update { it.copy(startTime = time, timeError = null) } }
    fun onEndTimeChange(time: LocalTime) { _uiState.update { it.copy(endTime = time, timeError = null) } }
    fun onRoomChange(value: String) {
        _uiState.update { it.copy(roomNumber = value.take(ClassSlot.MAX_ROOM_LENGTH)) }
    }
    fun onSessionTypeChange(type: SessionType) {
        _uiState.update { it.copy(sessionType = type) }
    }

    fun onSave() {
        val state = _uiState.value
        val day = state.dayOfWeek
        val start = state.startTime
        val end = state.endTime
        if (day == null || start == null || end == null) {
            _uiState.update { it.copy(timeError = "Pick day, start and end") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generalError = null) }
            val result: SlotSaveResult = if (state.isEditing) {
                updateSlot(slotIdArg, day, start, end, state.roomNumber, state.sessionType)
            } else {
                createSlot(state.subjectId, day, start, end, state.roomNumber, state.sessionType)
            }
            applyResult(result)
        }
    }

    private fun applyResult(result: SlotSaveResult) {
        when (result) {
            is SlotSaveResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(SlotEditEvent.Saved)
            }
            SlotSaveResult.InvalidTimeRange ->
                _uiState.update { it.copy(isSubmitting = false, timeError = "Start time must be before end time") }
            SlotSaveResult.SubjectNotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(SlotEditEvent.SubjectNotFound)
            }
            SlotSaveResult.DuplicateSlot ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        timeError = "A slot already exists at this day and start time"
                    )
                }
            SlotSaveResult.NotFound -> {
                _uiState.update { it.copy(isSubmitting = false) }
                _events.tryEmit(SlotEditEvent.NotFound)
            }
            is SlotSaveResult.Error ->
                _uiState.update { it.copy(isSubmitting = false, generalError = result.message) }
        }
    }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
        const val ARG_SLOT_ID: String = "slotId"
        const val NEW_SLOT_SENTINEL: Long = -1L
    }
}
