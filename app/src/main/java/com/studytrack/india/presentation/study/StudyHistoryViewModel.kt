package com.studytrack.india.presentation.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.domain.model.StudySession
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.study.ObserveStudySessionsInRangeUseCase
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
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
class StudyHistoryViewModel @Inject constructor(
    private val observeRange: ObserveStudySessionsInRangeUseCase,
    private val getSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter
) : ViewModel() {

    private val _state = MutableStateFlow(
        StudyHistoryUiState(
            fromDate = clock.today().minusDays(30),
            toDate = clock.today()
        )
    )
    val state: StateFlow<StudyHistoryUiState> = _state.asStateFlow()

    private val _events = Channel<StudyHistoryEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val rangeFlow = MutableStateFlow(_state.value.fromDate!! to _state.value.toDate!!)

    init {
        viewModelScope.launch {
            try {
                val subjects = getSubjects().first().associateBy { it.id }
                _state.update { it.copy(subjects = subjects) }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyHistoryViewModel.init.subjects")
            }
        }
        viewModelScope.launch {
            try {
                rangeFlow.flatMapLatest { (from, to) -> observeRange(from, to) }
                    .collectLatest { sessions ->
                        val filtered = _state.value.subjectFilterId?.let { sid ->
                            sessions.filter { it.subjectId == sid }
                        } ?: sessions
                        val totals = computeDailyTotals(filtered)
                        _state.update {
                            it.copy(
                                isLoading = false,
                                sessions = filtered,
                                dailyTotalsMinutes = totals
                            )
                        }
                    }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudyHistoryViewModel.observeRange")
                _state.update {
                    it.copy(isLoading = false, errorMessage = t.message ?: "Load failed")
                }
            }
        }
    }

    fun onDateRangeSelected(from: LocalDate?, to: LocalDate?) {
        val f = from ?: _state.value.fromDate ?: clock.today().minusDays(30)
        val t = to ?: _state.value.toDate ?: clock.today()
        _state.update { it.copy(fromDate = f, toDate = t, showDateRangePicker = false) }
        rangeFlow.value = f to t
    }

    fun onShowDateRangePicker(show: Boolean) {
        _state.update { it.copy(showDateRangePicker = show) }
    }

    fun onSubjectFilter(subjectId: Long?) {
        _state.update { it.copy(subjectFilterId = subjectId) }
        rangeFlow.value = rangeFlow.value
    }

    fun onSessionClick(id: Long) {
        _events.trySend(StudyHistoryEvent.NavigateToDetail(id))
    }

    private fun computeDailyTotals(sessions: List<StudySession>): Map<LocalDate, Int> {
        val zone = clock.now().zone
        return sessions.groupBy { it.startDateInZone(zone) }
            .mapValues { (_, list) ->
                list.sumOf { (it.activeDurationMs ?: 0L) / 60_000L }.toInt()
            }
    }
}
