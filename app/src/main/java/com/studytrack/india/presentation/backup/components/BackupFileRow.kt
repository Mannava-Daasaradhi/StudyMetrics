package com.studytrack.india.presentation.backup.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.domain.usecase.backup.BackupFileInfo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BackupFileRow(
    file: BackupFileInfo,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }
    val dateLabel = remember(file.lastModifiedMs) {
        Instant.ofEpochMilli(file.lastModifiedMs)
            .atZone(ZoneId.of("Asia/Kolkata"))
            .format(FMT)
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(file.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${formatSize(file.sizeBytes)} • $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Outlined.Share, contentDescription = "Share")
            }
            IconButton(onClick = { showConfirm = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete")
            }
        }
    }
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete backup?") },
            text = { Text("Permanently remove ${file.name}? You can't restore from a deleted backup.") },
            confirmButton = {
                TextButton(onClick = { showConfirm = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

private val FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm", Locale.ENGLISH)

private fun formatSize(b: Long): String = when {
    b < 1024L           -> "$b B"
    b < 1024L * 1024L   -> "${"%.1f".format(b / 1024.0)} KB"
    else                -> "${"%.1f".format(b / 1024.0 / 1024.0)} MB"
}
