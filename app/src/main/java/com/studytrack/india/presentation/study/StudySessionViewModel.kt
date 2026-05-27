package com.studytrack.india.presentation.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.StudySessionState
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.StudySessionConstants
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.study.CancelStudySessionUseCase
import com.studytrack.india.domain.usecase.study.ObserveStudySessionStateUseCase
import com.studytrack.india.domain.usecase.study.PauseStudySessionUseCase
import com.studytrack.india.domain.usecase.study.ResumeStudySessionUseCase
import com.studytrack.india.domain.usecase.study.StartStudySessionUseCase
import com.studytrack.india.domain.usecase.study.StopStudySessionUseCase
import com.studytrack.india.domain.usecase.study.StudySessionResult
import com.studytrack.india.domain.usecase.subject.GetAllSubjectsForActivePeriodUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudySessionViewModel @Inject constructor(
    private val observeState: ObserveStudySessionStateUseCase,
    private val getActiveSubjects: GetAllSubjectsForActivePeriodUseCase,
    private val subjectRepo: SubjectRepository,
    private val startUseCase: StartStudySessionUseCase,
    private val pauseUseCase: PauseStudySessionUseCase,
    private val resumeUseCase: ResumeStudySessionUseCase,
    private val stopUseCase: StopStudySessionUseCase,
    private val cancelUseCase: CancelStudySessionUseCase,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val initialSubjectId: Long? =
        savedState.get<Long>(Destinations.StudySession.ARG_SUBJECT_ID)?.takeIf { it > 0 }

    private val _state = MutableStateFlow(StudySessionUiState())
    val state: StateFlow<StudySessionUiState> = _state.asStateFlow()

    private val _events = Channel<StudySessionEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val subjects = getActiveSubjects().first()
                _state.update {
                    it.copy(
                        availableSubjects = subjects,
                        selectedSubjectId = initialSubjectId,
                        isLoading = false
                    )
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionViewModel.init.subjects")
                _state.update {
                    it.copy(isLoading = false, errorMessage = t.message ?: "Load failed")
                }
            }
        }
        viewModelScope.launch {
            observeState().collectLatest { live ->
                val subj = (live as? StudySessionState.Running)?.subject
                    ?: (live as? StudySessionState.Paused)?.subject
                val subject = subj?.let { runCatching { subjectRepo.getById(it) }.getOrNull() }
                val nowMs = clock.now().toInstant().toEpochMilli()
                val elapsed = live.elapsedMs(nowMs)
                val cancellable = live.hasActiveSession &&
                        elapsed <= StudySessionConstants.CANCEL_GRACE_WINDOW_MS
                _state.update {
                    it.copy(
                        state = live,
                        activeSubject = subject,
                        elapsedMs = elapsed,
                        cancellable = cancellable
                    )
                }
            }
        }
        // Local 1s ticker so the elapsed display refreshes between StateHolder emissions.
        viewModelScope.launch {
            while (isActive) {
                val live = _state.value.state
                if (live is StudySessionState.Running) {
                    val nowMs = clock.now().toInstant().toEpochMilli()
                    val elapsed = live.elapsedMs(nowMs)
                    val cancellable = elapsed <= StudySessionConstants.CANCEL_GRACE_WINDOW_MS
                    _state.update { it.copy(elapsedMs = elapsed, cancellable = cancellable) }
                }
                delay(1000L)
            }
        }
    }

    fun onSubjectSelected(subjectId: Long?) {
        _state.update { it.copy(selectedSubjectId = subjectId) }
    }

    fun onNotesChange(v: String) {
        val capped = if (v.length > StudySessionConstants.MAX_NOTES_LENGTH)
            v.take(StudySessionConstants.MAX_NOTES_LENGTH) else v
        _state.update { it.copy(notesDraft = capped) }
    }

    fun onStart() {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            val result = startUseCase(
                subjectId = _state.value.selectedSubjectId,
                notes = _state.value.notesDraft
            )
            _state.update { it.copy(isBusy = false) }
            handle(result)
        }
    }

    fun onPause() {
        viewModelScope.launch { handle(pauseUseCase()) }
    }

    fun onResume() {
        viewModelScope.launch { handle(resumeUseCase()) }
    }

    fun onStop() {
        viewModelScope.launch { handle(stopUseCase()) }
    }

    fun onCancel() {
        viewModelScope.launch { handle(cancelUseCase()) }
    }

    private fun handle(r: StudySessionResult) {
        val msg = when (r) {
            is StudySessionResult.Started -> "Session started"
            is StudySessionResult.Paused -> "Paused"
            is StudySessionResult.Resumed -> "Resumed"
            is StudySessionResult.Stopped -> "Session saved"
            is StudySessionResult.Cancelled -> "Session discarded"
            StudySessionResult.AlreadyActive -> "Another session is already running"
            StudySessionResult.NoActiveSession -> "No active session"
            StudySessionResult.NotPaused -> "Session is not paused"
            StudySessionResult.NotRunning -> "Session is not running"
            StudySessionResult.SubjectNotFound -> "Subject was deleted"
            StudySessionResult.NotesTooLong -> "Notes too long (max ${StudySessionConstants.MAX_NOTES_LENGTH})"
            is StudySessionResult.Error -> "Error: ${r.message}"
        }
        _events.trySend(StudySessionEvent.ShowMessage(msg))
    }
}
