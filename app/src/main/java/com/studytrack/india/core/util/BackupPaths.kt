package com.studytrack.india.core.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupPaths @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val backupsDir: File
        get() = File(context.filesDir, DIR_BACKUPS).also {
            if (!it.exists()) it.mkdirs()
        }

    val stagingDir: File
        get() = File(context.filesDir, DIR_STAGING).also {
            if (!it.exists()) it.mkdirs()
        }

    fun newStagingSubdir(prefix: String): File {
        val sub = File(stagingDir, "${prefix}_${System.currentTimeMillis()}")
        sub.mkdirs()
        return sub
    }

    fun fileFor(name: String): File = File(backupsDir, name)

    fun wipeStaging(): Boolean = stagingDir.deleteRecursively()
    fun wipeBackups(): Boolean = backupsDir.deleteRecursively()

    companion object {
        const val DIR_BACKUPS = "backups"
        const val DIR_STAGING = "backup_staging"
    }
}
