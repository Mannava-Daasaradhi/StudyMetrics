package com.studytrack.india.core.util

import android.content.Context
import androidx.core.content.FileProvider
import com.studytrack.india.core.debug.CrashReporter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crashReporter: CrashReporter
) {

    private val photosDir: File by lazy {
        File(context.filesDir, LogbookConstants.LOGBOOK_PHOTOS_SUBDIR).apply { mkdirs() }
    }

    private val cacheDir: File by lazy {
        File(context.filesDir, LogbookConstants.LOGBOOK_CACHE_SUBDIR).apply { mkdirs() }
    }

    private val secureRandom = SecureRandom()

    suspend fun createDraftCaptureFile(): DraftCapture? = withContext(Dispatchers.IO) {
        try {
            val nameStem = "${LogbookConstants.DRAFT_PHOTO_FILENAME_PREFIX}-" +
                    "${System.currentTimeMillis()}-${randomHex8()}"
            val file = File(cacheDir, "$nameStem.${LogbookConstants.PHOTO_FILE_EXTENSION}")
            file.createNewFile()
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)
            DraftCapture(absolutePath = file.absolutePath, contentUri = uri.toString())
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "PhotoStorage.createDraftCaptureFile")
            null
        }
    }

    suspend fun commitDraft(draftAbsolutePath: String): String? = withContext(Dispatchers.IO) {
        try {
            val source = File(draftAbsolutePath)
            if (!source.exists() || source.length() == 0L) return@withContext null
            val targetName = "${LogbookConstants.COMMITTED_PHOTO_FILENAME_PREFIX}-" +
                    "${System.currentTimeMillis()}-${randomHex8()}" +
                    ".${LogbookConstants.PHOTO_FILE_EXTENSION}"
            val target = File(photosDir, targetName)
            val moved = source.renameTo(target)
            if (!moved) {
                source.copyTo(target, overwrite = true)
                source.delete()
            }
            target.absolutePath
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "PhotoStorage.commitDraft draft=$draftAbsolutePath"
            )
            null
        }
    }

    suspend fun discardDraft(draftAbsolutePath: String) = withContext(Dispatchers.IO) {
        try {
            File(draftAbsolutePath).takeIf { it.exists() }?.delete()
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "PhotoStorage.discardDraft draft=$draftAbsolutePath"
            )
        }
        Unit
    }

    suspend fun deleteCommittedPhoto(committedAbsolutePath: String) =
        withContext(Dispatchers.IO) {
            try {
                File(committedAbsolutePath).takeIf { it.exists() }?.delete()
            } catch (t: Throwable) {
                crashReporter.recordCrash(
                    t, "PhotoStorage.deleteCommittedPhoto path=$committedAbsolutePath"
                )
            }
            Unit
        }

    suspend fun wipeAll(): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        listOf(photosDir, cacheDir).forEach { dir ->
            if (!dir.exists()) return@forEach
            dir.listFiles()?.forEach { file ->
                try {
                    if (file.delete()) deleted++
                } catch (t: Throwable) {
                    crashReporter.recordCrash(
                        t, "PhotoStorage.wipeAll file=${file.name}"
                    )
                }
            }
        }
        deleted
    }

    suspend fun listAllPersistedPhotos(): List<File> = withContext(Dispatchers.IO) {
        try {
            photosDir.listFiles()?.toList() ?: emptyList()
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "PhotoStorage.listAllPersistedPhotos")
            emptyList()
        }
    }

    suspend fun persistFromBackup(src: File): String? = withContext(Dispatchers.IO) {
        try {
            val target = File(photosDir, src.name)
            src.copyTo(target, overwrite = true)
            target.absolutePath
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "PhotoStorage.persistFromBackup src=${src.name}")
            null
        }
    }

    suspend fun deleteAllPersistedPhotos(): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        try {
            photosDir.listFiles()?.forEach { file ->
                if (file.delete()) deleted++
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "PhotoStorage.deleteAllPersistedPhotos")
        }
        deleted
    }

    fun contentUriFor(committedAbsolutePath: String): String? {
        return try {
            val file = File(committedAbsolutePath)
            if (!file.exists()) return null
            val authority = "${context.packageName}.fileprovider"
            FileProvider.getUriForFile(context, authority, file).toString()
        } catch (t: Throwable) {
            crashReporter.recordCrash(
                t, "PhotoStorage.contentUriFor path=$committedAbsolutePath"
            )
            null
        }
    }

    private fun randomHex8(): String {
        val bytes = ByteArray(4)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    data class DraftCapture(
        val absolutePath: String,
        val contentUri: String
    )
}
