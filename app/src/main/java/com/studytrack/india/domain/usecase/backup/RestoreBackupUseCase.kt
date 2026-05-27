package com.studytrack.india.domain.usecase.backup

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.model.RestoreResult
import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.core.util.BackupZipUnpacker
import com.studytrack.india.core.util.IntegrityHasher
import com.studytrack.india.data.backup.BackupApplier
import com.studytrack.india.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class RestoreBackupUseCase @Inject constructor(
    private val validateBackupZip: ValidateBackupZipUseCase,
    private val unpacker: BackupZipUnpacker,
    private val applier: BackupApplier,
    private val hasher: IntegrityHasher,
    private val paths: BackupPaths,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(file: File, password: CharArray): RestoreResult =
        withContext(io) {
            if (!file.exists()) return@withContext RestoreResult.FileNotFound

            val validation = validateBackupZip(file, password)
            if (validation is BackupValidationResult.Invalid) {
                return@withContext validation.reason
            }
            val readiness = (validation as BackupValidationResult.Valid).readiness

            val extractDir = paths.newStagingSubdir("restore")
            try {
                val unpackError = unpacker.unpack(file, extractDir, password)
                if (unpackError != null) {
                    return@withContext when {
                        unpackError == "WRONG_PASSWORD" -> RestoreResult.WrongPassword
                        unpackError == "INVALID_ZIP" -> RestoreResult.InvalidZip
                        else -> RestoreResult.Error(unpackError)
                    }
                }

                val dataDir = File(extractDir, "data")
                val actualHash = hasher.computeForDataDir(dataDir)
                if (actualHash != readiness.manifest.integrityHashHex) {
                    return@withContext RestoreResult.IntegrityHashMismatch
                }

                try {
                    applier.apply(extractDir)
                } catch (t: Throwable) {
                    crashReporter.recordCrash(t, "RestoreBackupUseCase.apply")
                    return@withContext RestoreResult.Error(t.message ?: "Apply failed")
                }

                RestoreResult.Success(counts = readiness.manifest.counts)
            } finally {
                try { extractDir.deleteRecursively() } catch (_: Exception) {}
                password.fill(' ')
            }
        }
}
