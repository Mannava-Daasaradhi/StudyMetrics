package com.studytrack.india.core.security

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Full in-memory caching behavior of DatabasePassphraseProvider requires
 * Android Keystore + SharedPreferences and needs Robolectric or
 * instrumentation tests. These tests validate the constants it depends on.
 */
class DatabasePassphraseProviderTest {

    @Test
    fun `AES key size constant is 32 bytes`() {
        assertEquals(32, PassphraseEncoding.AES_KEY_SIZE_BYTES)
    }

    @Test
    fun `wrapped passphrase pref key is present`() {
        val key = PassphraseEncoding.KEY_WRAPPED_PASSPHRASE
        assert(key.isNotEmpty()) { "Wrapped passphrase key must not be empty" }
    }
}
