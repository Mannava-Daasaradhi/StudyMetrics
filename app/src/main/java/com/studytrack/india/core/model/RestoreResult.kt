package com.studytrack.india.core.model

sealed interface RestoreResult {
    data class Success(val counts: BackupCounts) : RestoreResult
    data object FileNotFound : RestoreResult
    data object InvalidZip : RestoreResult
    data object WrongPassword : RestoreResult
    data object ManifestMissing : RestoreResult
    data object ManifestUnparseable : RestoreResult
    data object SchemaTooNew : RestoreResult
    data object SchemaTooOld : RestoreResult
    data object IntegrityHashMismatch : RestoreResult
    data class Error(val message: String) : RestoreResult
}
