package com.studytrack.india.presentation.subject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.data.seed.MbbsCurriculum
import com.studytrack.india.domain.usecase.period.GetActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import com.studytrack.india.domain.usecase.subject.QuickAddMbbsSubjectsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MbbsQuickAddViewModel @Inject constructor(
    getActivePeriod: GetActivePeriodUseCase,
    getAllSubjectsForActivePeriod: GetAllSubjectsForActivePeriodUseCase,
    private val quickAdd: QuickAddMbbsSubjectsUseCase
) : ViewModel() {

    private val selectedCodes = MutableStateFlow<Set<String>>(emptySet())
    private val isSubmitting = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<MbbsQuickAddEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<MbbsQuickAddEvent> = _events.asSharedFlow()

    val uiState: StateFlow<MbbsQuickAddUiState> = combine(
        getActivePeriod(),
        getAllSubjectsForActivePeriod(),
        selectedCodes,
        isSubmitting,
        errorMessage
    ) { period, subjects, selected, submitting, error ->
        val phase = period?.mbbsPhase
        if (period == null || !period.isMedical || phase == null) {
            MbbsQuickAddUiState(
                isLoading = false,
                phase = phase,
                periodId = null,
                periodName = period?.name.orEmpty(),
                items = emptyList(),
                isSubmitting = submitting,
                errorMessage = error
            )
        } else {
            val templates = MbbsCurriculum.forPhase(phase)
            val existingCodes: Set<String> = subjects.map { it.code.uppercase() }.toSet()
            val items = templates.map { tmpl ->
                MbbsQuickAddUiState.TemplateItem(
                    template = tmpl,
                    alreadyAdded = existingCodes.contains(tmpl.code.uppercase()),
                    isSelected = selected.contains(tmpl.code)
                )
            }
            MbbsQuickAddUiState(
                isLoading = false,
                phase = phase,
                periodId = period.id,
                periodName = period.name,
                items = items,
                isSubmitting = submitting,
                errorMessage = error
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MbbsQuickAddUiState(isLoading = true)
    )

    fun onToggleTemplate(code: String) {
        selectedCodes.update { current ->
            if (current.contains(code)) current - code else current + code
        }
    }

    fun onSelectAll() {
        val state = uiState.value
        val all = state.items.filter { !it.alreadyAdded }.map { it.template.code }.toSet()
        selectedCodes.value = all
    }

    fun onClearSelection() {
        selectedCodes.value = emptySet()
    }

    fun onSubmit() {
        val state = uiState.value
        val periodId = state.periodId ?: return
        val selectedTemplates = state.items
            .filter { it.isSelected && !it.alreadyAdded }
            .map { it.template }
        if (selectedTemplates.isEmpty()) return

        viewModelScope.launch {
            isSubmitting.value = true
            try {
                when (val r = quickAdd(periodId, selectedTemplates)) {
                    is QuickAddMbbsSubjectsUseCase.Result.Success -> {
                        selectedCodes.value = emptySet()
                        errorMessage.value = null
                        _events.tryEmit(MbbsQuickAddEvent.Completed(r.inserted, r.skipped))
                    }
                    QuickAddMbbsSubjectsUseCase.Result.PeriodNotFound -> {
                        errorMessage.value = "Active period no longer exists"
                        _events.tryEmit(MbbsQuickAddEvent.NotApplicable)
                    }
                    QuickAddMbbsSubjectsUseCase.Result.NotMedical -> {
                        errorMessage.value = "Active period is not medical"
                        _events.tryEmit(MbbsQuickAddEvent.NotApplicable)
                    }
                    QuickAddMbbsSubjectsUseCase.Result.NoPhase -> {
                        errorMessage.value = "MBBS phase not set on the active period"
                    }
                    QuickAddMbbsSubjectsUseCase.Result.NoSettings -> {
                        errorMessage.value = "Settings not initialised"
                    }
                    QuickAddMbbsSubjectsUseCase.Result.NothingToAdd -> {
                        errorMessage.value = "Nothing selected"
                    }
                }
            } finally {
                isSubmitting.value = false
            }
        }
    }

    fun consumeError() { errorMessage.value = null }
}
