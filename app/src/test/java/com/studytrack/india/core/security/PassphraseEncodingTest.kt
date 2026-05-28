package com.studytrack.india.core.security

import org.junit.Assert.assertEquals
import org.junit.Test

class PassphraseEncodingTest {

    @Test
    fun `AES key size is 32 bytes`() {
        assertEquals(32, PassphraseEncoding.AES_KEY_SIZE_BYTES)
    }

    @Test
    fun `shared prefs name is versioned`() {
        assertEquals("studytrack_security_v1", PassphraseEncoding.SHARED_PREFS_NAME)
    }

    @Test
    fun `wrapped passphrase key is versioned`() {
        assertEquals("db_passphrase_wrapped_v1", PassphraseEncoding.KEY_WRAPPED_PASSPHRASE)
    }

    @Test
    fun `encrypted flag key is versioned`() {
        assertEquals("db_encrypted_v1", PassphraseEncoding.KEY_DB_ENCRYPTED_FLAG)
    }

    @Test
    fun `keystore alias is versioned`() {
        assertEquals("studytrack_db_master_key_v1", PassphraseEncoding.KEYSTORE_ALIAS)
    }

    @Test
    fun `keystore provider is AndroidKeyStore`() {
        assertEquals("AndroidKeyStore", PassphraseEncoding.KEYSTORE_PROVIDER)
    }

    @Test
    fun `db file name matches Room database name`() {
        assertEquals("studytrack.db", PassphraseEncoding.DB_FILE_NAME)
    }
}
