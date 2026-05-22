package com.studytrack.india.core.model

/**
 * Selected on first launch and persisted in AppSettings (Module 2).
 * Every Medical-only feature in later modules MUST gate behind:
 *   if (settings.studentProfile == StudentProfile.MEDICAL) { ... }
 */
enum class StudentProfile {
    ENGINEERING,
    MEDICAL
}
