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
}
