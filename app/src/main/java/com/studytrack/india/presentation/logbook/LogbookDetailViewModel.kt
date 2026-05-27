package com.studytrack.india.presentation.logbook

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.logbook.DeleteLogbookEntryUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class LogbookDetailViewModel @Inject constructor(
    private val repo: LogbookEntryRepository,
    private val subjectRepo: SubjectRepository,
    private val deleteEntry: DeleteLogbookEntryUseCase,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val entryId: Long = savedState[Destinations.LogbookDetail.ARG_ENTRY_ID] ?: -1L

    private val _state = MutableStateFlow(LogbookDetailUiState())
    val state: StateFlow<LogbookDetailUiState> = _state.asStateFlow()

    private val _events = Channel<LogbookDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                repo.observeById(entryId).collectLatest { entry ->
                    if (entry == null) {
                        _state.update {
                            it.copy(isLoading = false, errorMessage = "Entry not found")
                        }
                        return@collectLatest
                    }
                    val subject = subjectRepo.getById(entry.subjectId)
                    _state.update {
                        it.copy(isLoading = false, entry = entry, subject = subject)
                    }
                    entry.photoAbsolutePath?.let { path -> loadPreview(path) }
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "LogbookDetailViewModel.init id=$entryId")
                _state.update {
                    it.copy(isLoading = false, errorMessage = t.message ?: "Load failed")
                }
            }
        }
    }

    fun onEditClick() {
        val s = _state.value
        val entry = s.entry ?: return
        _events.trySend(LogbookDetailEvent.NavigateToEdit(entry.subjectId, entry.id))
    }

    fun onPhotoClick() {
        val path = _state.value.entry?.photoAbsolutePath ?: return
        _events.trySend(LogbookDetailEvent.NavigateToPhotoViewer(path))
    }

    fun onDeleteClick() = _state.update { it.copy(showDeleteConfirm = true) }
    fun onDeleteDismiss() = _state.update { it.copy(showDeleteConfirm = false) }

    fun onDeleteConfirm() {
        viewModelScope.launch {
            val entry = _state.value.entry ?: return@launch
            val ok = deleteEntry(entry.id)
            if (ok) {
                _events.trySend(LogbookDetailEvent.ShowMessage("Entry deleted"))
                _events.trySend(LogbookDetailEvent.NavigateBack)
            } else {
                _state.update { it.copy(showDeleteConfirm = false) }
                _events.trySend(LogbookDetailEvent.ShowMessage("Delete failed"))
            }
        }
    }

    private fun loadPreview(absolutePath: String) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(absolutePath)
                    if (!file.exists() || file.length() == 0L) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeFile(absolutePath, opts)?.asImageBitmap()
                }.getOrElse {
                    crashReporter.recordCrash(it, "LogbookDetailViewModel.loadPreview")
                    null
                }
            }
            _state.update { it.copy(photoPreview = bmp) }
        }
    }
}
