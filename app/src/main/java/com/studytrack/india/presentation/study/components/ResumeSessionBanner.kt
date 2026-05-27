package com.studytrack.india.presentation.study.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.StudySessionState

@Composable
fun ResumeSessionBanner(
    state: StudySessionState,
    elapsedMs: Long,
    subjectName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPaused = state is StudySessionState.Paused
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = null
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.fillMaxWidth()) {
                Text(
                    if (isPaused) "Session paused" else "Session in progress",
                    style = MaterialTheme.typography.titleSmall
                )
                val totalSec = elapsedMs / 1000
                val h = totalSec / 3600
                val m = (totalSec % 3600) / 60
                val timeStr = if (h > 0) "${h}h ${m}m" else "${m}m"
                Text(
                    "${subjectName ?: "General study"} • $timeStr • tap to view",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
