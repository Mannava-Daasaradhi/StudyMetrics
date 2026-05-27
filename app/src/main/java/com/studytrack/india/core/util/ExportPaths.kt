package com.studytrack.india.core.util

import java.io.File

/**
 * Single source of truth for the export directory location.
 *
 * `filesDir/exports/` — app-private, sandboxed, never external.
 * Declared in `res/xml/file_paths.xml` for FileProvider URI sharing.
 * Provided by CoreModule using context.filesDir so this class has no Android dependency.
 */
class ExportPaths(private val filesDir: File) {
    val exportsDir: File
        get() = File(filesDir, DIR_NAME).also {
            if (!it.exists()) it.mkdirs()
        }

    fun fileFor(fileName: String): File = File(exportsDir, fileName)

    /**
     * Recursive wipe used by DeleteAllExportsUseCase — Module 17 wipe-all consumer.
     */
    fun wipeAll(): Boolean {
        val dir = exportsDir
        if (!dir.exists()) return true
        return dir.deleteRecursively()
    }

    companion object {
        const val DIR_NAME = "exports"
    }
}
