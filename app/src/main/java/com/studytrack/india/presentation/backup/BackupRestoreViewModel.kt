package com.studytrack.india.presentation.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.backup.DeleteBackupFileUseCase
import com.studytrack.india.domain.usecase.backup.ObserveBackupFilesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    observeBackupFiles: ObserveBackupFilesUseCase,
    private val deleteBackupFile: DeleteBackupFileUseCase
) : ViewModel() {

    val uiState = observeBackupFiles()
        .map { BackupRestoreUiState(backupFiles = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BackupRestoreUiState(isLoading = true)
        )

    fun deleteFile(absolutePath: String) {
        viewModelScope.launch { deleteBackupFile(absolutePath) }
    }
}
