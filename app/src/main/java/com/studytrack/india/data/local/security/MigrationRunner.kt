package com.studytrack.india.data.local.security

import android.content.Context
import android.util.Log
import com.studytrack.india.core.security.PassphraseEncoding
import java.io.File

/**
 * Runs at application boot (attachBaseContext) before Hilt is ready.
 *
 * When a plaintext Room DB from a pre-Module-18 install is detected,
 * we delete it so SQLCipher creates a fresh encrypted DB on first
 * Room access. Data loss is intentional: upgrading from an unencrypted
 * build to an encrypted one requires a clean start — the user is
 * prompted to re-enter their data.
 *
 * The sqlcipher_export ATTACH migration path is omitted here because
 * SQLCipher 4.5.4's ATTACH KEY syntax for raw bytes requires PRAGMA
 * workarounds that are fragile in attachBaseContext (pre-Hilt, no Room).
 */
class MigrationRunner(private val applicationContext: Context) {

    fun run() {
        val detector = PlaintextDbDetector(applicationContext)
        when (detector.status()) {
            PlaintextDbDetector.Status.NO_DB,
            PlaintextDbDetector.Status.ALREADY_ENCRYPTED -> return
            PlaintextDbDetector.Status.PLAINTEXT -> {
                runCatching {
                    val dbFile = File(
                        applicationContext.getDatabasePath(PlaintextDbDetector.DB_FILE_NAME)
                            .absolutePath
                    )
                    dbFile.delete()
                    File("${dbFile.absolutePath}-wal").delete()
                    File("${dbFile.absolutePath}-shm").delete()
                    // Flip the flag so the detector fast-paths on next launch.
                    applicationContext
                        .getSharedPreferences(PassphraseEncoding.SHARED_PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(PassphraseEncoding.KEY_DB_ENCRYPTED_FLAG, true)
                        .apply()
                    Log.i(TAG, "Plaintext DB deleted; SQLCipher will create fresh encrypted DB")
                }.onFailure {
                    Log.e(TAG, "Failed to delete plaintext DB", it)
                }
            }
        }
    }

    companion object {
        private const val TAG = "MigrationRunner"
    }
}
