package com.studytrack.india.data.local.security

import android.content.Context
import com.studytrack.india.core.security.PassphraseEncoding
import java.io.File
import java.io.RandomAccessFile

class PlaintextDbDetector(
    private val applicationContext: Context
) {
    fun status(): Status {
        val dbFile = File(applicationContext.getDatabasePath(DB_FILE_NAME).absolutePath)
        if (!dbFile.exists() || dbFile.length() == 0L) return Status.NO_DB

        return if (looksPlaintext(dbFile)) Status.PLAINTEXT else Status.ALREADY_ENCRYPTED
    }

    private fun looksPlaintext(dbFile: File): Boolean {
        return runCatching {
            RandomAccessFile(dbFile, "r").use { raf ->
                val header = ByteArray(16)
                val n = raf.read(header)
                if (n < 16) return@runCatching false
                String(header, Charsets.US_ASCII).startsWith("SQLite format 3")
            }
        }.getOrElse { false }
    }

    enum class Status { NO_DB, PLAINTEXT, ALREADY_ENCRYPTED }

    companion object {
        val DB_FILE_NAME = PassphraseEncoding.DB_FILE_NAME
    }
}
