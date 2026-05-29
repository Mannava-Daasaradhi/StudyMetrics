package com.studytrack.india.core.util

import com.studytrack.india.core.model.PasswordStrength
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PasswordValidator @Inject constructor() {

    // Why: the backup ZIP uses a low-iteration KDF, so once the file leaves the device
    // (Drive/WhatsApp/email) the password is the ONLY thing standing between an attacker
    // and the user's medical data — and a short/single-class password is offline-
    // brute-forceable. The floor below (12 chars + 2 character classes, or a 16+ char
    // passphrase) raises the cracking cost to a defensible level for a personal-use app.

    /** Hard length floor — the absolute minimum before any password is considered. */
    fun meetsMinimumLength(password: String): Boolean = password.length >= MIN_LENGTH

    /** The gate for actually creating a backup: clears the length floor AND reaches at
     *  least FAIR strength. */
    fun isAcceptable(password: String): Boolean =
        strength(password) >= PasswordStrength.FAIR

    fun strength(password: String): PasswordStrength {
        if (password.length < MIN_LENGTH) return PasswordStrength.TOO_SHORT
        val classes = charClasses(password)
        return when {
            classes >= 3 || password.length >= LONG_PASSPHRASE_LENGTH -> PasswordStrength.STRONG
            classes == 2 && password.length >= GOOD_LENGTH -> PasswordStrength.GOOD
            classes == 2 -> PasswordStrength.FAIR
            password.length >= PASSPHRASE_LENGTH -> PasswordStrength.FAIR // long single-class passphrase
            else -> PasswordStrength.WEAK
        }
    }

    private fun charClasses(password: String): Int {
        var c = 0
        if (password.any { it.isLowerCase() }) c++
        if (password.any { it.isUpperCase() }) c++
        if (password.any { it.isDigit() }) c++
        if (password.any { !it.isLetterOrDigit() }) c++
        return c
    }

    companion object {
        const val MIN_LENGTH = 12
        private const val PASSPHRASE_LENGTH = 16
        private const val GOOD_LENGTH = 16
        private const val LONG_PASSPHRASE_LENGTH = 20
    }
}
