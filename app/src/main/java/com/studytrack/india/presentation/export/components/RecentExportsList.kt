package com.studytrack.india.presentation.export.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.ExportFile

@Composable
fun RecentExportsList(
    files: List<ExportFile>,
    onShare: (ExportFile) -> Unit,
    onOpen: (ExportFile) -> Unit,
    onDelete: (ExportFile) -> Unit
) {
    if (files.isEmpty()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "No exports yet. Pick a type above to generate your first file.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        files.forEach { file ->
            ExportFileRow(
                file = file,
                onShare = { onShare(file) },
                onOpen = { onOpen(file) },
                onDelete = { onDelete(file) }
            )
        }
    }
}
