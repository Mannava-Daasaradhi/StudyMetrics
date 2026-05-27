package com.studytrack.india.core.util

import com.studytrack.india.core.debug.CrashReporter
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupZipUnpacker @Inject constructor(
    private val crashReporter: CrashReporter
) {

    fun unpack(encryptedZip: File, destDir: File, password: CharArray): String? {
        if (!destDir.exists()) destDir.mkdirs()
        return try {
            val zip = ZipFile(encryptedZip, password)
            if (!zip.isValidZipFile) return "INVALID_ZIP"
            zip.extractAll(destDir.absolutePath)
            null
        } catch (e: ZipException) {
            val msg = e.message?.lowercase() ?: ""
            when {
                msg.contains("wrong password") ||
                    msg.contains("password incorrect") ||
                    msg.contains("zip file with password") -> "WRONG_PASSWORD"
                msg.contains("invalid") ||
                    msg.contains("not a zip") -> "INVALID_ZIP"
                else -> {
                    crashReporter.recordCrash(e, "backup.unzip")
                    "ERROR:${e.message ?: "unknown"}"
                }
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "backup.unzip")
            "ERROR:${t.message ?: "unknown"}"
        }
    }

    fun extractFile(
        encryptedZip: File,
        innerPath: String,
        destDir: File,
        password: CharArray
    ): Pair<File?, String?> {
        if (!destDir.exists()) destDir.mkdirs()
        return try {
            val zip = ZipFile(encryptedZip, password)
            if (!zip.isValidZipFile) return null to "INVALID_ZIP"
            zip.extractFile(innerPath, destDir.absolutePath)
            File(destDir, innerPath) to null
        } catch (e: ZipException) {
            val msg = e.message?.lowercase() ?: ""
            when {
                msg.contains("wrong password") ||
                    msg.contains("password incorrect") -> null to "WRONG_PASSWORD"
                else -> null to "ERROR:${e.message ?: "unknown"}"
            }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "backup.unzip.single")
            null to "ERROR:${t.message ?: "unknown"}"
        }
    }
}
