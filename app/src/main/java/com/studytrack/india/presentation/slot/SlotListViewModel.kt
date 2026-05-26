package com.studytrack.india.presentation.slot

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.slot.DeleteSlotUseCase
import com.studytrack.india.domain.usecase.slot.GetSlotsForSubjectUseCase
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
class SlotListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    subjectRepo: SubjectRepository,
    getSlotsForSubject: GetSlotsForSubjectUseCase,
    private val deleteSlot: DeleteSlotUseCase
) : ViewModel() {

    private val subjectId: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val uiState: StateFlow<SlotListUiState> = combine(
        subjectRepo.observeById(subjectId),
        getSlotsForSubject(subjectId)
    ) { subject, slots ->
        if (subjectId <= 0L || subject == null) {
            SlotListUiState(isLoading = false, notFound = true)
        } else {
            SlotListUiState(
                isLoading = false,
                subject = subject,
                slotsByDay = slots.groupBy { it.dayOfWeek },
                totalSlots = slots.size
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SlotListUiState(isLoading = true)
    )

    fun onDelete(slotId: Long) {
        viewModelScope.launch {
            when (deleteSlot(slotId)) {
                DeleteSlotUseCase.Result.Success -> { }
                DeleteSlotUseCase.Result.NotFound -> _errorMessage.value = "Slot no longer exists"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
    }
}
