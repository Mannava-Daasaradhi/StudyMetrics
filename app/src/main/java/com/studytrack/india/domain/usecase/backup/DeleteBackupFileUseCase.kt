package com.studytrack.india.domain.usecase.backup

import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DeleteBackupFileUseCase @Inject constructor(
    private val paths: BackupPaths,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke(fileName: String): Boolean = withContext(io) {
        val file = paths.fileFor(fileName)
        if (!file.exists()) return@withContext false
        file.delete()
    }
}
