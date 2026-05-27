package com.studytrack.india.presentation.home.components

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.studytrack.india.core.model.UpcomingIa

@Composable
fun IaCountdownBadge(ia: UpcomingIa) {
    val container = when {
        ia.daysAway <= 3 -> MaterialTheme.colorScheme.errorContainer
        ia.daysAway <= 7 -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    AssistChip(
        onClick = { /* no-op — purely informational */ },
        label = {
            Text(
                "${ia.subject.name} IA: " +
                        when (ia.daysAway) {
                            0 -> "today"
                            1 -> "tomorrow"
                            else -> "${ia.daysAway} days"
                        }
            )
        },
        colors = AssistChipDefaults.assistChipColors(containerColor = container)
    )
}
