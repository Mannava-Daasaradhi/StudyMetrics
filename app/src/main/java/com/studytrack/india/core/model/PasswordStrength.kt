package com.studytrack.india.core.model

enum class PasswordStrength(val label: String) {
    TOO_SHORT("Too short — need ≥12 characters"),
    WEAK("Weak"),
    FAIR("Fair"),
    GOOD("Good"),
    STRONG("Strong")
}
