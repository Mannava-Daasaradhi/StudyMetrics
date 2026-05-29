package com.studytrack.india.core.model

import java.io.File

sealed interface BackupResult {
    data class Success(val file: File, val sizeBytes: Long) : BackupResult
    data object PasswordTooShort : BackupResult
    data object PasswordTooWeak : BackupResult
    data object PasswordMismatch : BackupResult
    data object StorageFull : BackupResult
    data object SerializationFailed : BackupResult
    data object ZipFailed : BackupResult
    data class Error(val message: String) : BackupResult
}
