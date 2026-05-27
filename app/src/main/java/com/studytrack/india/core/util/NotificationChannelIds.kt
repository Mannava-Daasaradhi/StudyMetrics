package com.studytrack.india.core.util

/**
 * Registry of NotificationChannel ids. Channels persist for the
 * app's lifetime — changing an id orphans user preferences for the
 * old channel. Treat additions here as additive only.
 *
 * Owners:
 *   ATTENDANCE_PROMPT     — Module 11
 *   STUDY_SESSION_TIMER   — Module 13
 *   CLASS_REMINDER        — Module 14
 *   DAILY_ATTENDANCE_ALERT— Module 14
 *   CLINICAL_POSTING      — Module 14 (medical-profile-only)
 *   IA_COUNTDOWN          — Module 14
 */
object NotificationChannelIds {
    /** Module 11 — 5-min-after-class "did you attend?" prompts. */
    const val ATTENDANCE_PROMPT = "attendance_prompts"

    /** Module 13 — persistent ongoing study-session timer. */
    const val STUDY_SESSION_TIMER = "study_session_timer"

    /** Module 14 — 15-min-before-class reminder. */
    const val CLASS_REMINDER = "class_reminder"

    /** Module 14 — 08:00 IST daily at-risk attendance summary. */
    const val DAILY_ATTENDANCE_ALERT = "daily_attendance_alert"

    /** Module 14 — 07:30 IST daily medical clinical-posting hours alert. */
    const val CLINICAL_POSTING = "clinical_posting"

    /** Module 14 — T-3 internal-assessment countdown. */
    const val IA_COUNTDOWN = "ia_countdown"

    /**
     * All channels the unified Settings subscreen iterates. Ordered
     * by typical user importance:
     *   1. CLASS_REMINDER (highest peek priority)
     *   2. IA_COUNTDOWN
     *   3. ATTENDANCE_PROMPT
     *   4. DAILY_ATTENDANCE_ALERT
     *   5. CLINICAL_POSTING (medical-only — Settings UI filters)
     *   6. STUDY_SESSION_TIMER (info-only)
     */
    val ALL = listOf(
        CLASS_REMINDER,
        IA_COUNTDOWN,
        ATTENDANCE_PROMPT,
        DAILY_ATTENDANCE_ALERT,
        CLINICAL_POSTING,
        STUDY_SESSION_TIMER
    )
}
