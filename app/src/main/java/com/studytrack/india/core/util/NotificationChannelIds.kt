package com.studytrack.india.core.util

/**
 * Central registry of NotificationChannel ids.
 *
 * Module 11 contributes [ATTENDANCE_PROMPT].
 * Module 14 will append: CLASS_REMINDER, DAILY_ATTENDANCE_ALERT,
 * CLINICAL_POSTING, IA_COUNTDOWN.
 *
 * Why centralize: NotificationManager creates channels by id and silently
 * no-ops on re-creation with the same id. Letting each module hard-code
 * its id risks collisions; centralizing forces grep-able uniqueness.
 *
 * Channel ids are stable across app versions — changing one orphans a
 * user's per-channel preference. Treat any change here as a migration.
 */
object NotificationChannelIds {
    /** Module 11 — 5-min-after-class "did you attend?" prompts. */
    const val ATTENDANCE_PROMPT = "attendance_prompts"

    // ----- Reserved for Module 14 (do not register yet) -----
    // const val CLASS_REMINDER = "class_reminder"
    // const val DAILY_ATTENDANCE_ALERT = "daily_attendance_alert"
    // const val CLINICAL_POSTING = "clinical_posting"
    // const val IA_COUNTDOWN = "ia_countdown"
}
