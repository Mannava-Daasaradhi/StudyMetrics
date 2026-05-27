package com.studytrack.india.presentation.export.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun LogbookExportWarningDialog(
    onAcknowledge: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        icon = { Icon(Icons.Outlined.Warning, contentDescription = null) },
        title = { Text("Before you export the logbook") },
        text = {
            Text(
                "Logbook export contains patient initials, diagnoses, and " +
                    "case notes. Share only through trusted, private channels. " +
                    "Do NOT upload to public groups or social media."
            )
        },
        confirmButton = {
            TextButton(onClick = onAcknowledge) { Text("I understand — continue") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        }
    )
}
