package com.studytrack.india.presentation.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.ScheduleSlotStatus
import com.studytrack.india.core.model.TodayScheduleItem
import com.studytrack.india.core.util.IstFormatters

@Composable
fun TodayScheduleSection(
    items: List<TodayScheduleItem>,
    onMarkSlot: (TodayScheduleItem) -> Unit = {},
    onMarkCurrent: () -> Unit = {},
    onMarkAll: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Today",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
            if (items.isNotEmpty()) {
                TextButton(onClick = onMarkCurrent) { Text("Mark current") }
                TextButton(onClick = onMarkAll) { Text("Mark all") }
            }
        }
        if (items.isEmpty()) {
            Text(
                "No classes scheduled today.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        } else items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clickable { onMarkSlot(item) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.subject.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${item.slot.startTime.format(IstFormatters.timeFormatter)} – " +
                                item.slot.endTime.format(IstFormatters.timeFormatter) +
                                (item.slot.roomNumber?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ScheduleStatusChip(item.displayStatus)
            }
        }
    }
}

@Composable
private fun ScheduleStatusChip(status: ScheduleSlotStatus) {
    val container = when (status) {
        ScheduleSlotStatus.MARKED_PRESENT -> MaterialTheme.colorScheme.secondaryContainer
        ScheduleSlotStatus.MARKED_ABSENT -> MaterialTheme.colorScheme.errorContainer
        ScheduleSlotStatus.HOLIDAY -> MaterialTheme.colorScheme.tertiaryContainer
        ScheduleSlotStatus.EMERGENCY -> MaterialTheme.colorScheme.errorContainer
        ScheduleSlotStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    AssistChip(
        onClick = {},
        label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(containerColor = container)
    )
}
