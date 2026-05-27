package com.studytrack.india.core.util

import com.studytrack.india.core.model.PasswordStrength
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PasswordValidator @Inject constructor() {

    fun meetsMinimum(password: String): Boolean = password.length >= MIN_LENGTH

    fun strength(password: String): PasswordStrength {
        if (password.length < MIN_LENGTH) return PasswordStrength.TOO_SHORT
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when {
            score <= 2 -> PasswordStrength.WEAK
            score == 3 -> PasswordStrength.FAIR
            score == 4 -> PasswordStrength.GOOD
            else -> PasswordStrength.STRONG
        }
    }

    companion object {
        const val MIN_LENGTH = 8
    }
}
