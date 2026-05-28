package com.studytrack.india.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.security.PassphraseEncoding.KEYSTORE_ALIAS
import com.studytrack.india.core.security.PassphraseEncoding.KEYSTORE_PROVIDER
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KeystoreManager @Inject constructor(
    private val crashReporter: CrashReporter
) {

    fun derivePassphrase(label: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(getOrCreateHmacKey())
        return mac.doFinal(label.toByteArray(Charsets.UTF_8))
    }

    fun deleteAlias() {
        runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (ks.containsAlias(KEYSTORE_ALIAS)) ks.deleteEntry(KEYSTORE_ALIAS)
        }.onFailure { crashReporter.recordCrash(it, "keystore.delete") }
    }

    private fun getOrCreateHmacKey(): SecretKey {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getKey(KEYSTORE_ALIAS, null)
        if (existing != null) return existing as SecretKey
        return generateNew()
    }

    private fun generateNew(): SecretKey {
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, KEYSTORE_PROVIDER)
        gen.init(
            KeyGenParameterSpec.Builder(KEYSTORE_ALIAS, KeyProperties.PURPOSE_SIGN)
                .build()
        )
        return gen.generateKey()
    }
}
