package com.studytrack.india.presentation.logbook

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.domain.model.LogbookFilter
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.logbook.ObserveLogbookEntriesUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LogbookListViewModel @Inject constructor(
    private val observeEntries: ObserveLogbookEntriesUseCase,
    private val subjectRepo: SubjectRepository,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val scopedSubjectId: Long =
        savedState[Destinations.LogbookList.ARG_SUBJECT_ID] ?: -1L

    private val _state = MutableStateFlow(LogbookListUiState())
    val state: StateFlow<LogbookListUiState> = _state.asStateFlow()

    private val _events = Channel<LogbookListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _filter = MutableStateFlow(
        LogbookFilter(subjectId = scopedSubjectId.takeIf { it > 0 })
    )

    init {
        viewModelScope.launch {
            try {
                if (scopedSubjectId > 0) {
                    val subject = subjectRepo.getById(scopedSubjectId)
                    _state.update { it.copy(scopedSubject = subject) }
                }
                val activeSubjects = getActiveSubjects().first()
                _state.update { it.copy(allSubjects = activeSubjects) }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "LogbookListViewModel.init.subjects")
            }
        }
        viewModelScope.launch {
            try {
                _filter.flatMapLatest { f -> observeEntries(f) }
                    .collectLatest { list ->
                        _state.update { it.copy(isLoading = false, entries = list) }
                    }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "LogbookListViewModel.observeEntries")
                _state.update {
                    it.copy(isLoading = false, errorMessage = t.message ?: "Could not load entries")
                }
            }
        }
    }

    fun onCaseTypeFilter(type: CaseType?) {
        _filter.update { it.copy(caseType = type) }
        _state.update { it.copy(filter = _filter.value) }
    }

    fun onLogEntryTypeFilter(type: LogEntryType?) {
        _filter.update { it.copy(logEntryType = type) }
        _state.update { it.copy(filter = _filter.value) }
    }

    fun onDateRangeSelected(from: LocalDate?, to: LocalDate?) {
        _filter.update { it.copy(fromDate = from, toDate = to) }
        _state.update { it.copy(filter = _filter.value, showDateRangePicker = false) }
    }

    fun onClearDateRange() {
        _filter.update { it.copy(fromDate = null, toDate = null) }
        _state.update { it.copy(filter = _filter.value) }
    }

    fun onShowDateRangePicker(show: Boolean) {
        _state.update { it.copy(showDateRangePicker = show) }
    }

    fun onClearAllFilters() {
        val keepSubject = _filter.value.subjectId
        _filter.update { LogbookFilter(subjectId = keepSubject) }
        _state.update { it.copy(filter = _filter.value) }
    }

    fun onAddClick() {
        val scoped = _state.value.scopedSubject
        if (scoped != null) {
            _events.trySend(LogbookListEvent.NavigateToEdit(scoped.id, entryId = null))
        } else if (_state.value.allSubjects.isEmpty()) {
            _events.trySend(LogbookListEvent.ShowMessage(
                "Create a subject before logging cases."
            ))
        } else {
            _state.update { it.copy(showSubjectPicker = true) }
        }
    }

    fun onSubjectPicked(subjectId: Long) {
        _state.update { it.copy(showSubjectPicker = false) }
        _events.trySend(LogbookListEvent.NavigateToEdit(subjectId, entryId = null))
    }

    fun onSubjectPickerDismiss() {
        _state.update { it.copy(showSubjectPicker = false) }
    }

    fun onEntryClick(entryId: Long) {
        _events.trySend(LogbookListEvent.NavigateToDetail(entryId))
    }
}
