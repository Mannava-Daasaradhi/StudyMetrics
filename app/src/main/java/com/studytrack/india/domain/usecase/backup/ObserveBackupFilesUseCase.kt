package com.studytrack.india.domain.usecase.backup

import com.studytrack.india.core.util.BackupPaths
import com.studytrack.india.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import javax.inject.Inject

data class BackupFileInfo(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

class ObserveBackupFilesUseCase @Inject constructor(
    private val paths: BackupPaths,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    operator fun invoke(): Flow<List<BackupFileInfo>> = flow {
        val files = paths.backupsDir
            .listFiles { f -> f.isFile && f.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?.map { f ->
                BackupFileInfo(
                    file = f,
                    name = f.name,
                    sizeBytes = f.length(),
                    lastModifiedMs = f.lastModified()
                )
            }
            ?: emptyList()
        emit(files)
    }.flowOn(io)
}
