package com.studytrack.india.presentation.battery.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.OemInstruction
import com.studytrack.india.core.model.OemStep

@Composable
fun OemInstructionCard(
    instruction: OemInstruction,
    onStepClick: (OemStep) -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        colors = CardDefaults.outlinedCardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(instruction.brand.displayName,
                style = MaterialTheme.typography.titleMedium)
            Text(instruction.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Divider(modifier = Modifier.padding(vertical = 12.dp))
            instruction.steps.forEachIndexed { idx, step ->
                OemStepRow(index = idx + 1, step = step, onClick = { onStepClick(step) })
                if (idx < instruction.steps.lastIndex) Divider()
            }
        }
    }
}
