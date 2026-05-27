package com.studytrack.india.core.model

import com.studytrack.india.domain.model.Subject
import java.time.LocalDate

/**
 * One upcoming IA (Internal Assessment) — a Subject + the date +
 * the days-away count (0 = today, 1 = tomorrow, etc.).
 *
 * The Home screen iterates a sorted list of these, surfacing up to
 * 3 as badges. The badge colour codes by urgency:
 *   daysAway ≤ 3   → errorContainer (red)
 *   daysAway ≤ 7   → tertiaryContainer (amber)
 *   otherwise      → secondaryContainer (default)
 */
data class UpcomingIa(
    val subject: Subject,
    val date: LocalDate,
    val daysAway: Int
)
