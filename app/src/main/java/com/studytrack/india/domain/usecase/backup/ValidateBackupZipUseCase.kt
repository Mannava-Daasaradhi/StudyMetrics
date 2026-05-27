package com.studytrack.india.domain.usecase.backup

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.BackupManifest
import com.studytrack.india.core.model.RestoreReadiness
import com.studytrack.india.core.model.RestoreResult
import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.core.util.BackupZipUnpacker
import com.studytrack.india.data.backup.BackupSerializer
import com.studytrack.india.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

sealed interface BackupValidationResult {
    data class Valid(val readiness: RestoreReadiness) : BackupValidationResult
    data class Invalid(val reason: RestoreResult) : BackupValidationResult
}

class ValidateBackupZipUseCase @Inject constructor(
    private val unpacker: BackupZipUnpacker,
    private val serializer: BackupSerializer,
    private val paths: BackupPaths,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(
        file: File,
        password: CharArray
    ): BackupValidationResult = withContext(io) {
        if (!file.exists()) return@withContext BackupValidationResult.Invalid(RestoreResult.FileNotFound)

        val tempDir = paths.newStagingSubdir("validate")
        try {
            val (extracted, error) = unpacker.extractFile(file, "manifest.json", tempDir, password)
            if (error != null) {
                return@withContext BackupValidationResult.Invalid(
                    when {
                        error == "WRONG_PASSWORD" -> RestoreResult.WrongPassword
                        error == "INVALID_ZIP" -> RestoreResult.InvalidZip
                        else -> RestoreResult.Error(error)
                    }
                )
            }
            if (extracted == null || !extracted.exists()) {
                return@withContext BackupValidationResult.Invalid(RestoreResult.ManifestMissing)
            }

            val manifest = try {
                serializer.json.decodeFromString(BackupManifest.serializer(), extracted.readText())
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "ValidateBackupZipUseCase.parseManifest")
                return@withContext BackupValidationResult.Invalid(RestoreResult.ManifestUnparseable)
            }

            if (manifest.schemaVersion > BackupManifest.CURRENT_SCHEMA_VERSION) {
                return@withContext BackupValidationResult.Invalid(RestoreResult.SchemaTooNew)
            }
            if (manifest.schemaVersion < BackupManifest.CURRENT_SCHEMA_VERSION) {
                return@withContext BackupValidationResult.Invalid(RestoreResult.SchemaTooOld)
            }

            val generatedAt = try {
                ZonedDateTime.parse(manifest.generatedAtIso, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            } catch (t: Throwable) {
                crashReporter.recordCrash(t, "ValidateBackupZipUseCase.parseDate")
                return@withContext BackupValidationResult.Invalid(RestoreResult.ManifestUnparseable)
            }

            BackupValidationResult.Valid(RestoreReadiness(manifest = manifest, generatedAtZdt = generatedAt))
        } finally {
            try { tempDir.deleteRecursively() } catch (_: Exception) {}
        }
    }
}
