package com.studytrack.india.presentation.backup

import com.studytrack.india.domain.usecase.backup.BackupFileInfo

data class BackupRestoreUiState(
    val backupFiles: List<BackupFileInfo> = emptyList(),
    val isLoading: Boolean = true
)
