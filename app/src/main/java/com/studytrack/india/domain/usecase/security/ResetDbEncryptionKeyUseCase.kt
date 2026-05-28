package com.studytrack.india.domain.usecase.security

import android.content.Context
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.security.DatabasePassphraseProvider
import com.studytrack.india.core.security.KeystoreManager
import com.studytrack.india.core.security.PassphraseEncoding.KEY_DB_ENCRYPTED_FLAG
import com.studytrack.india.core.security.PassphraseEncoding.SHARED_PREFS_NAME
import com.studytrack.india.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class ResetDbEncryptionKeyUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val passphraseProvider: DatabasePassphraseProvider,
    private val keystoreManager: KeystoreManager,
    private val crashReporter: CrashReporter,
    @IoDispatcher private val io: CoroutineDispatcher
) {
    suspend operator fun invoke() = withContext(io) {
        runCatching { passphraseProvider.clear() }
            .onFailure { crashReporter.recordCrash(it, "reset.passphrase") }
        runCatching {
            context.getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE)
                .edit().remove(KEY_DB_ENCRYPTED_FLAG).apply()
        }.onFailure { crashReporter.recordCrash(it, "reset.flag") }
        runCatching { keystoreManager.deleteAlias() }
            .onFailure { crashReporter.recordCrash(it, "reset.keystore") }
        // Delete the .db file so the next launch starts with a fresh encrypted DB.
        runCatching {
            val dbFile = context.getDatabasePath("studytrack.db")
            File(dbFile.absolutePath).delete()
            File("${dbFile.absolutePath}-wal").delete()
            File("${dbFile.absolutePath}-shm").delete()
        }.onFailure { crashReporter.recordCrash(it, "reset.db_file") }
    }
}
