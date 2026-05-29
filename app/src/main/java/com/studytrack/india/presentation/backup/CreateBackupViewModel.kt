package com.studytrack.india.presentation.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.BackupResult
import com.studytrack.india.core.util.PasswordValidator
import com.studytrack.india.domain.usecase.backup.CreateBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class CreateBackupViewModel @Inject constructor(
    private val createBackup: CreateBackupUseCase,
    private val passwordValidator: PasswordValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateBackupUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<CreateBackupEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onPasswordChanged(password: String) {
        _uiState.update { state ->
            state.copy(
                password = password,
                passwordStrength = passwordValidator.strength(password),
                canCreate = passwordValidator.isAcceptable(password) && password == state.confirmPassword,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChanged(confirm: String) {
        _uiState.update { state ->
            state.copy(
                confirmPassword = confirm,
                canCreate = passwordValidator.isAcceptable(state.password) && state.password == confirm,
                errorMessage = null
            )
        }
    }

    fun onCreateClicked() {
        val state = _uiState.value
        if (!state.canCreate) return
        _uiState.update { it.copy(step = CreateBackupStep.GENERATING, errorMessage = null) }
        viewModelScope.launch {
            val password = state.password.toCharArray()
            when (val result = createBackup(password)) {
                is BackupResult.Success -> {
                    _uiState.update { it.copy(step = CreateBackupStep.SUCCESS) }
                    _events.send(CreateBackupEvent.ShareFile(result.file))
                }
                BackupResult.PasswordTooShort ->
                    _uiState.update { it.copy(step = CreateBackupStep.IDLE, errorMessage = "Password must be at least 12 characters.") }
                BackupResult.PasswordTooWeak ->
                    _uiState.update { it.copy(step = CreateBackupStep.IDLE, errorMessage = "Password is too weak. Use a mix of letters, numbers or symbols (or a 16+ character passphrase).") }
                BackupResult.PasswordMismatch ->
                    _uiState.update { it.copy(step = CreateBackupStep.IDLE, errorMessage = "Passwords don't match.") }
                BackupResult.StorageFull ->
                    _uiState.update { it.copy(step = CreateBackupStep.ERROR, errorMessage = "Not enough storage space to create backup.") }
                BackupResult.SerializationFailed ->
                    _uiState.update { it.copy(step = CreateBackupStep.ERROR, errorMessage = "Failed to serialize your data.") }
                BackupResult.ZipFailed ->
                    _uiState.update { it.copy(step = CreateBackupStep.ERROR, errorMessage = "Failed to create encrypted backup file.") }
                is BackupResult.Error ->
                    _uiState.update { it.copy(step = CreateBackupStep.ERROR, errorMessage = result.message) }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(step = CreateBackupStep.IDLE, errorMessage = null) }
    }
}

sealed interface CreateBackupEvent {
    data class ShareFile(val file: File) : CreateBackupEvent
}
