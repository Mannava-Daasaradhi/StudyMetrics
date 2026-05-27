package com.studytrack.india.presentation.logbook

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.CaseType
import com.studytrack.india.core.model.LogEntryType
import com.studytrack.india.core.util.IndianClock
import com.studytrack.india.core.util.LogbookConstants
import com.studytrack.india.core.util.PhotoStorage
import com.studytrack.india.domain.repository.LogbookEntryRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.logbook.CommitLogbookPhotoUseCase
import com.studytrack.india.domain.usecase.logbook.CreateLogbookEntryUseCase
import com.studytrack.india.domain.usecase.logbook.DiscardLogbookPhotoUseCase
import com.studytrack.india.domain.usecase.logbook.LogbookSaveResult
import com.studytrack.india.domain.usecase.logbook.UpdateLogbookEntryUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class LogbookEditViewModel @Inject constructor(
    private val createEntry: CreateLogbookEntryUseCase,
    private val updateEntry: UpdateLogbookEntryUseCase,
    private val commitPhoto: CommitLogbookPhotoUseCase,
    private val discardPhoto: DiscardLogbookPhotoUseCase,
    private val photoStorage: PhotoStorage,
    private val repo: LogbookEntryRepository,
    private val subjectRepo: SubjectRepository,
    private val clock: IndianClock,
    private val crashReporter: CrashReporter,
    savedState: SavedStateHandle
) : ViewModel() {

    private val subjectId: Long = savedState[Destinations.LogbookEdit.ARG_SUBJECT_ID] ?: -1L
    private val entryId: Long? = (savedState.get<Long>(Destinations.LogbookEdit.ARG_ENTRY_ID))
        ?.takeIf { it > 0 }

    private val _state = MutableStateFlow(LogbookEditUiState())
    val state: StateFlow<LogbookEditUiState> = _state.asStateFlow()

    private val _events = Channel<LogbookEditEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val subject = subjectRepo.getById(subjectId)
                if (subject == null) {
                    _state.value = LogbookEditUiState(
                        isLoading = false,
                        errorMessage = "Subject not found (id=$subjectId)"
                    )
                    return@launch
                }

                if (entryId != null) {
                    val existing = repo.getById(entryId)
                    if (existing == null) {
                        _state.value = LogbookEditUiState(
                            isLoading = false,
                            errorMessage = "Entry not found (id=$entryId)"
                        )
                        return@launch
                    }
                    _state.value = LogbookEditUiState(
                        isLoading = false,
                        isEditing = true,
                        subject = subject,
                        date = existing.date,
                        logEntryType = existing.logEntryType,
                        caseType = existing.caseType,
                        patientInitials = existing.patientInitials,
                        diagnosis = existing.diagnosis,
                        procedureName = existing.procedureName,
                        caseNotes = existing.caseNotes,
                        facultyName = existing.facultyName,
                        committedAbsolutePath = existing.photoAbsolutePath
                    )
                    existing.photoAbsolutePath?.let { loadThumbnail(it) }
                } else {
                    _state.value = LogbookEditUiState(
                        isLoading = false,
                        isEditing = false,
                        subject = subject,
                        date = clock.today()
                    )
                }
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "LogbookEditViewModel.init")
                _state.value = LogbookEditUiState(
                    isLoading = false,
                    errorMessage = t.message ?: "Could not load"
                )
            }
        }
    }

    fun onLogEntryTypeChange(type: LogEntryType) =
        _state.update { it.copy(logEntryType = type) }

    fun onCaseTypeChange(type: CaseType) =
        _state.update { it.copy(caseType = type) }

    fun onDateChange(date: LocalDate) =
        _state.update { it.copy(date = date, dateError = null) }

    fun onPatientInitialsChange(v: String) =
        _state.update { it.copy(patientInitials = v, patientInitialsError = null) }

    fun onDiagnosisChange(v: String) =
        _state.update {
            val capped = if (v.length > LogbookConstants.MAX_DIAGNOSIS_LENGTH)
                v.take(LogbookConstants.MAX_DIAGNOSIS_LENGTH) else v
            it.copy(diagnosis = capped, diagnosisError = null)
        }

    fun onProcedureNameChange(v: String) =
        _state.update {
            val capped = if (v.length > LogbookConstants.MAX_PROCEDURE_NAME_LENGTH)
                v.take(LogbookConstants.MAX_PROCEDURE_NAME_LENGTH) else v
            it.copy(procedureName = capped, procedureNameError = null)
        }

    fun onCaseNotesChange(v: String) =
        _state.update {
            val capped = if (v.length > LogbookConstants.MAX_CASE_NOTES_LENGTH)
                v.take(LogbookConstants.MAX_CASE_NOTES_LENGTH) else v
            it.copy(caseNotes = capped, caseNotesError = null)
        }

    fun onFacultyNameChange(v: String) =
        _state.update { it.copy(facultyName = v, facultyNameError = null) }

    fun onLaunchCaptureRequested() {
        viewModelScope.launch {
            val draft = photoStorage.createDraftCaptureFile()
            if (draft == null) {
                _events.trySend(LogbookEditEvent.ShowMessage(
                    "Could not prepare camera target — try again."
                ))
                return@launch
            }
            _state.update {
                it.copy(
                    draftAbsolutePath = draft.absolutePath,
                    draftContentUri = draft.contentUri
                )
            }
            _events.trySend(LogbookEditEvent.LaunchCamera(draft.contentUri))
        }
    }

    fun onPhotoCaptureResult(success: Boolean) {
        val draftPath = _state.value.draftAbsolutePath ?: return
        if (!success) {
            viewModelScope.launch {
                discardPhoto(draftPath)
                _state.update {
                    it.copy(
                        draftAbsolutePath = null,
                        draftContentUri = null
                    )
                }
            }
            return
        }
        loadThumbnail(draftPath)
    }

    fun onRemovePhoto() {
        viewModelScope.launch {
            _state.value.draftAbsolutePath?.let { discardPhoto(it) }
            _state.update {
                it.copy(
                    draftAbsolutePath = null,
                    draftContentUri = null,
                    photoThumbnail = null,
                    pendingPhotoRemoval = it.committedAbsolutePath != null
                )
            }
        }
    }

    fun onSave() {
        val s = _state.value
        if (s.isSubmitting || s.subject == null) return
        _state.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            try {
                val finalPhotoPath: String? = when {
                    s.draftAbsolutePath != null -> commitPhoto(s.draftAbsolutePath)
                    s.pendingPhotoRemoval -> {
                        s.committedAbsolutePath?.let {
                            photoStorage.deleteCommittedPhoto(it)
                        }
                        null
                    }
                    else -> s.committedAbsolutePath
                }

                val result: LogbookSaveResult = if (s.isEditing && entryId != null) {
                    updateEntry(
                        id = entryId,
                        date = s.date,
                        logEntryType = s.logEntryType,
                        caseType = s.caseType,
                        patientInitials = s.patientInitials,
                        diagnosis = s.diagnosis,
                        procedureName = s.procedureName,
                        caseNotes = s.caseNotes,
                        facultyName = s.facultyName,
                        photoAbsolutePath = finalPhotoPath
                    )
                } else {
                    createEntry(
                        subjectId = s.subject.id,
                        date = s.date,
                        logEntryType = s.logEntryType,
                        caseType = s.caseType,
                        patientInitials = s.patientInitials,
                        diagnosis = s.diagnosis,
                        procedureName = s.procedureName,
                        caseNotes = s.caseNotes,
                        facultyName = s.facultyName,
                        photoAbsolutePath = finalPhotoPath
                    )
                }

                _state.update { it.copy(isSubmitting = false) }
                handleResult(result)
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "LogbookEditViewModel.onSave")
                _state.update {
                    it.copy(isSubmitting = false, errorMessage = t.message ?: "Save failed")
                }
            }
        }
    }

    fun onCancel() {
        viewModelScope.launch {
            _state.value.draftAbsolutePath?.let { discardPhoto(it) }
            _events.trySend(LogbookEditEvent.NavigateBack)
        }
    }

    private fun handleResult(result: LogbookSaveResult) {
        when (result) {
            is LogbookSaveResult.Success -> {
                _events.trySend(LogbookEditEvent.ShowMessage(
                    if (_state.value.isEditing) "Entry updated" else "Entry saved"
                ))
                _events.trySend(LogbookEditEvent.NavigateBack)
            }
            LogbookSaveResult.PatientInitialsBlank ->
                _state.update { it.copy(patientInitialsError = "Required") }
            LogbookSaveResult.PatientInitialsTooLong ->
                _state.update {
                    it.copy(patientInitialsError =
                        "Max ${LogbookConstants.MAX_PATIENT_INITIALS_LENGTH} letters")
                }
            LogbookSaveResult.PatientInitialsContainsName ->
                _state.update {
                    it.copy(patientInitialsError = "Initials only — no spaces, no digits.")
                }
            LogbookSaveResult.DiagnosisRequired ->
                _state.update { it.copy(diagnosisError = "Required for case entries") }
            LogbookSaveResult.DiagnosisTooLong ->
                _state.update {
                    it.copy(diagnosisError =
                        "Max ${LogbookConstants.MAX_DIAGNOSIS_LENGTH} characters")
                }
            LogbookSaveResult.ProcedureNameRequired ->
                _state.update { it.copy(procedureNameError = "Required for procedure entries") }
            LogbookSaveResult.ProcedureNameTooLong ->
                _state.update {
                    it.copy(procedureNameError =
                        "Max ${LogbookConstants.MAX_PROCEDURE_NAME_LENGTH} characters")
                }
            LogbookSaveResult.CaseNotesTooLong ->
                _state.update {
                    it.copy(caseNotesError =
                        "Max ${LogbookConstants.MAX_CASE_NOTES_LENGTH} characters")
                }
            LogbookSaveResult.FacultyNameTooLong ->
                _state.update {
                    it.copy(facultyNameError =
                        "Max ${LogbookConstants.MAX_FACULTY_NAME_LENGTH} characters")
                }
            LogbookSaveResult.DateInFuture ->
                _state.update { it.copy(dateError = "Encounter date cannot be in the future") }
            LogbookSaveResult.SubjectNotFound ->
                _state.update { it.copy(errorMessage = "Subject no longer exists") }
            is LogbookSaveResult.Error ->
                _state.update { it.copy(errorMessage = result.message) }
        }
    }

    private fun loadThumbnail(absolutePath: String) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(absolutePath)
                    if (!file.exists() || file.length() == 0L) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                    BitmapFactory.decodeFile(absolutePath, opts)?.asImageBitmap()
                }.getOrElse {
                    crashReporter.recordCrash(it, "LogbookEditViewModel.loadThumbnail")
                    null
                }
            }
            _state.update { it.copy(photoThumbnail = bmp) }
        }
    }
}
