package com.studytrack.india.core.security

import android.content.Context
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.security.PassphraseEncoding.DB_FILE_NAME
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabasePassphraseProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val keystoreManager: KeystoreManager,
    private val crashReporter: CrashReporter
) {
    @Volatile private var cached: ByteArray? = null

    fun get(): ByteArray {
        val mem = cached
        if (mem != null) return mem
        return synchronized(this) {
            val again = cached
            if (again != null) return@synchronized again
            val loaded = deriveOrRecover()
            cached = loaded
            loaded
        }
    }

    fun clear() {
        synchronized(this) {
            cached?.fill(0)
            cached = null
        }
    }

    fun getAsHex(): String = get().joinToString("") { "%02x".format(it) }

    private fun deriveOrRecover(): ByteArray {
        val result = runCatching { keystoreManager.derivePassphrase(LABEL) }
        if (result.isSuccess) return result.getOrThrow()
        // HMAC key unavailable — delete the orphaned DB, regenerate the key, try once more.
        crashReporter.recordCrash(result.exceptionOrNull()!!, "passphrase.derive")
        deleteOrphanedDatabase()
        keystoreManager.deleteAlias()
        return keystoreManager.derivePassphrase(LABEL)
    }

    private fun deleteOrphanedDatabase() {
        runCatching {
            val dbPath = context.getDatabasePath(DB_FILE_NAME).absolutePath
            File(dbPath).delete()
            File("$dbPath-wal").delete()
            File("$dbPath-shm").delete()
        }.onFailure { crashReporter.recordCrash(it, "passphrase.deleteOrphaned") }
    }

    companion object {
        private const val LABEL = "studytrack_db_passphrase_v1"
    }
}
