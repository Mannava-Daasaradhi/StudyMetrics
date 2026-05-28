package com.studytrack.india.core.security

internal object PassphraseEncoding {
    const val AES_KEY_SIZE_BYTES = 32
    const val SHARED_PREFS_NAME = "studytrack_security_v1"
    const val KEY_WRAPPED_PASSPHRASE = "db_passphrase_wrapped_v1"
    const val KEY_DB_ENCRYPTED_FLAG = "db_encrypted_v1"
    const val KEYSTORE_ALIAS = "studytrack_db_master_key_v1"
    const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val DB_FILE_NAME = "studytrack.db"
}
