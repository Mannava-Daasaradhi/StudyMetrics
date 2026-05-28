package com.studytrack.india.data.local.security

import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.studytrack.india.core.security.DatabasePassphraseProvider
import net.sqlcipher.database.SupportFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SqlCipherFactoryProvider @Inject constructor(
    private val passphraseProvider: DatabasePassphraseProvider
) {
    fun create(): SupportSQLiteOpenHelper.Factory {
        // Use x'hex' format so SQLCipher treats the 32 bytes as raw AES-256 key material
        // rather than running them through PBKDF2 after charset-mangling via new String(bytes).
        val hexKey = "x'${passphraseProvider.getAsHex()}'".toByteArray(Charsets.UTF_8)
        return SupportFactory(
            /* passphrase = */ hexKey,
            /* hook = */ null,
            /* clearPassphrase = */ false
        )
    }
}
