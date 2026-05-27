package com.studytrack.india.presentation.battery.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.OemStep

@Composable
fun OemStepRow(index: Int, step: OemStep, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Step $index",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary)
            Text(step.text, style = MaterialTheme.typography.bodySmall)
        }
        if (step.intentTarget != null || step.fallbackIntentAction != null) {
            OutlinedButton(onClick = onClick) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp))
                Text("Open")
            }
        }
    }
}
