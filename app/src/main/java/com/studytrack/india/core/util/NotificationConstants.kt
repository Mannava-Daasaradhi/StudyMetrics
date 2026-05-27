package com.studytrack.india.core.util

object NotificationConstants {

    /** Default minutes between slot.endTime and prompt fire. */
    const val PROMPT_OFFSET_MINUTES = 5L

    /** PendingIntent request code base for attendance prompts. */
    const val PROMPT_PI_REQUEST_BASE = 11_000

    /** Unique work name prefix for attendance prompts. */
    const val PROMPT_UNIQUE_WORK_PREFIX = "attend_prompt"

    /** Tag applied to every attendance-prompt OneTimeWorkRequest. */
    const val PROMPT_WORK_TAG = "attendance_prompt"

    /** Intent extra carrying the in-app deep-link route. */
    const val EXTRA_DEEP_LINK_ROUTE = "com.studytrack.india.EXTRA_DEEP_LINK_ROUTE"

    /** Intent extra carrying the notification id to be cancelled on tap. */
    const val EXTRA_NOTIFICATION_ID = "com.studytrack.india.EXTRA_NOTIFICATION_ID"

    // Module 14 — class reminder lead-in
    const val CLASS_REMINDER_LEAD_MINUTES = 15L

    // Module 14 — daily 08:00 IST attendance summary
    const val DAILY_ALERT_HOUR_IST = 8
    const val DAILY_ALERT_MINUTE_IST = 0

    // Module 14 — daily 07:30 IST clinical posting
    const val CLINICAL_POSTING_HOUR_IST = 7
    const val CLINICAL_POSTING_MINUTE_IST = 30

    // Module 14 — IA countdown lead-in (days)
    const val IA_COUNTDOWN_LEAD_DAYS = 3L

    // Module 14 — IA countdown fire-hour (IST)
    const val IA_COUNTDOWN_HOUR_IST = 9
    const val IA_COUNTDOWN_MINUTE_IST = 0

    // Unique-work prefixes
    const val CLASS_REMINDER_WORK_PREFIX = "class_reminder"
    const val DAILY_ALERT_WORK_NAME = "daily_attendance_alert"
    const val CLINICAL_POSTING_WORK_NAME = "clinical_posting_reminder"
    const val IA_COUNTDOWN_WORK_PREFIX = "ia_countdown"

    // Tags (used by CancelAllNotificationSchedulesUseCase)
    const val CLASS_REMINDER_WORK_TAG = "class_reminder"
    const val DAILY_ALERT_WORK_TAG = "daily_attendance_alert"
    const val CLINICAL_POSTING_WORK_TAG = "clinical_posting"
    const val IA_COUNTDOWN_WORK_TAG = "ia_countdown"

    // PendingIntent request-code bases (each channel gets a 1k range)
    const val CLASS_REMINDER_PI_BASE = 14_000
    const val DAILY_ALERT_PI_BASE = 14_100
    const val CLINICAL_POSTING_PI_BASE = 14_200
    const val IA_COUNTDOWN_PI_BASE = 14_300
}
