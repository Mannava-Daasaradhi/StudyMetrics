package com.studytrack.india.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

/**
 * First-run guided setup. Shown on Home until the user has both an active academic period
 * and at least one subject, so a brand-new user always knows the next step instead of
 * staring at an empty Home. Reuses the existing Period/Subject screens for the actual work.
 */
@Composable
fun SetupChecklistCard(
    hasActivePeriod: Boolean,
    hasSubjects: Boolean,
    isMedical: Boolean,
    onSetUpPeriod: () -> Unit,
    onAddSubjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val periodLabel = if (isMedical) "Create your MBBS phase" else "Create your semester"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Let's set up StudyMetrics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                "Three quick steps and you're tracking attendance.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            ChecklistRow(done = hasActivePeriod, text = periodLabel)
            ChecklistRow(done = hasSubjects, text = "Add your subjects")
            ChecklistRow(done = false, text = "Add class times (timetable)", dimWhenPending = true)

            when {
                !hasActivePeriod -> Button(
                    onClick = onSetUpPeriod,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(periodLabel) }

                !hasSubjects -> Button(
                    onClick = onAddSubjects,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add subjects") }
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    done: Boolean,
    text: String,
    dimWhenPending: Boolean = false
) {
    val icon: ImageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked
    val onContainer = MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = if (done) "Done" else "Pending",
            tint = onContainer
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (dimWhenPending && !done) onContainer.copy(alpha = 0.6f) else onContainer,
            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}
