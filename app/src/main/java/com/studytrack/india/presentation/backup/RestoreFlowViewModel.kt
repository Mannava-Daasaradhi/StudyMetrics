package com.studytrack.india.presentation.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.RestoreResult
import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.di.IoDispatcher
import com.studytrack.india.domain.usecase.backup.BackupValidationResult
import com.studytrack.india.domain.usecase.backup.RestoreBackupUseCase
import com.studytrack.india.domain.usecase.backup.ValidateBackupZipUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class RestoreFlowViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupPaths: BackupPaths,
    private val validateBackupZip: ValidateBackupZipUseCase,
    private val restoreBackup: RestoreBackupUseCase,
    @IoDispatcher private val io: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(RestoreFlowUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<RestoreFlowEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onFilePicked(uri: Uri) {
        _uiState.update { it.copy(step = RestoreFlowStep.ENTER_PASSWORD, errorMessage = null) }
        viewModelScope.launch(io) {
            val staged = stageUri(uri)
            if (staged == null) {
                _uiState.update { it.copy(step = RestoreFlowStep.PICK_FILE, errorMessage = "Could not read the selected file.") }
            } else {
                _uiState.update { it.copy(selectedUri = uri, stagedFilePath = staged.absolutePath, step = RestoreFlowStep.ENTER_PASSWORD) }
            }
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onValidateClicked() {
        val state = _uiState.value
        val path = state.stagedFilePath ?: return
        _uiState.update { it.copy(step = RestoreFlowStep.PREVIEWING, errorMessage = null) }
        viewModelScope.launch {
            when (val result = validateBackupZip(File(path), state.password.toCharArray())) {
                is BackupValidationResult.Valid ->
                    _uiState.update { it.copy(readiness = result.readiness, step = RestoreFlowStep.CONFIRMING) }
                is BackupValidationResult.Invalid -> {
                    val msg = when (result.reason) {
                        RestoreResult.WrongPassword         -> "Wrong password — try again."
                        RestoreResult.InvalidZip            -> "That file isn't a valid backup ZIP."
                        RestoreResult.ManifestMissing       -> "Backup manifest is missing."
                        RestoreResult.ManifestUnparseable   -> "Backup manifest could not be read."
                        RestoreResult.SchemaTooNew          -> "This backup was made with a newer version of StudyMetrics. Update the app to restore."
                        RestoreResult.SchemaTooOld          -> "This backup is from a too-old version. Open the older version of StudyMetrics to read it."
                        RestoreResult.FileNotFound          -> "File not found."
                        is RestoreResult.Error              -> result.reason.message
                        else                                -> "Failed to read backup."
                    }
                    _uiState.update { it.copy(step = RestoreFlowStep.ENTER_PASSWORD, errorMessage = msg) }
                }
            }
        }
    }

    fun onRestoreConfirmed() {
        val state = _uiState.value
        val path = state.stagedFilePath ?: return
        _uiState.update { it.copy(step = RestoreFlowStep.APPLYING, errorMessage = null) }
        viewModelScope.launch {
            when (val result = restoreBackup(File(path), state.password.toCharArray())) {
                is RestoreResult.Success -> {
                    _uiState.update { it.copy(step = RestoreFlowStep.SUCCESS) }
                    _events.send(RestoreFlowEvent.RestoreComplete)
                }
                RestoreResult.WrongPassword ->
                    _uiState.update { it.copy(step = RestoreFlowStep.ENTER_PASSWORD, errorMessage = "Wrong password — try again.") }
                RestoreResult.IntegrityHashMismatch ->
                    _uiState.update { it.copy(step = RestoreFlowStep.ERROR, errorMessage = "This backup looks damaged — try a different file.") }
                is RestoreResult.Error ->
                    _uiState.update { it.copy(step = RestoreFlowStep.ERROR, errorMessage = result.message) }
                else ->
                    _uiState.update { it.copy(step = RestoreFlowStep.ERROR, errorMessage = "Restore failed.") }
            }
        }
    }

    fun onPickDifferentFile() {
        val path = _uiState.value.stagedFilePath
        if (path != null) runCatching { File(path).parentFile?.deleteRecursively() }
        _uiState.update { RestoreFlowUiState() }
    }

    private fun stageUri(uri: Uri): File? = runCatching {
        val staging = backupPaths.newStagingSubdir("ui_restore")
        val target = File(staging, "incoming.zip")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        target.takeIf { it.exists() && it.length() > 0 }
    }.getOrNull()
}

sealed interface RestoreFlowEvent {
    data object RestoreComplete : RestoreFlowEvent
}
