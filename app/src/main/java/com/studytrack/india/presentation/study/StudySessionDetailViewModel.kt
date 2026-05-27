package com.studytrack.india.presentation.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.StudySessionRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.study.DeleteStudySessionUseCase
import com.studytrack.india.domain.usecase.study.UpdateStudySessionNotesUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudySessionDetailViewModel @Inject constructor(
    private val repo: StudySessionRepository,
    private val subjectRepo: SubjectRepository,
    private val updateNotes: UpdateStudySessionNotesUseCase,
    private val delete: DeleteStudySessionUseCase,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val sessionId: Long = savedState[Destinations.StudySessionDetail.ARG_ID] ?: -1L

    private val _state = MutableStateFlow(StudySessionDetailUiState())
    val state: StateFlow<StudySessionDetailUiState> = _state.asStateFlow()

    private val _events = Channel<StudySessionDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                repo.observeById(sessionId).collectLatest { session ->
                    if (session == null) {
                        _state.update {
                            it.copy(isLoading = false, errorMessage = "Session not found")
                        }
                        return@collectLatest
                    }
                    val subject = session.subjectId?.let {
                        runCatching { subjectRepo.getById(it) }.getOrNull()
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            session = session,
                            subject = subject,
                            notesDraft = if (it.isEditingNotes) it.notesDraft else session.notes
                        )
                    }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "StudySessionDetailViewModel.init id=$sessionId")
                _state.update {
                    it.copy(isLoading = false, errorMessage = t.message ?: "Load failed")
                }
            }
        }
    }

    fun onEditNotesClick() = _state.update { it.copy(isEditingNotes = true) }

    fun onNotesChange(v: String) = _state.update { it.copy(notesDraft = v) }

    fun onSaveNotes() {
        viewModelScope.launch {
            updateNotes(sessionId, _state.value.notesDraft)
            _state.update { it.copy(isEditingNotes = false) }
            _events.trySend(StudySessionDetailEvent.ShowMessage("Notes updated"))
        }
    }

    fun onCancelEditNotes() {
        _state.update {
            it.copy(notesDraft = it.session?.notes ?: "", isEditingNotes = false)
        }
    }

    fun onDeleteClick() = _state.update { it.copy(showDeleteConfirm = true) }
    fun onDeleteDismiss() = _state.update { it.copy(showDeleteConfirm = false) }

    fun onDeleteConfirm() {
        viewModelScope.launch {
            val ok = delete(sessionId)
            if (ok) {
                _events.trySend(StudySessionDetailEvent.ShowMessage("Session deleted"))
                _events.trySend(StudySessionDetailEvent.NavigateBack)
            } else {
                _state.update { it.copy(showDeleteConfirm = false) }
                _events.trySend(StudySessionDetailEvent.ShowMessage("Delete failed"))
            }
        }
    }
}
