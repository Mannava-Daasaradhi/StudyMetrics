package com.studytrack.india.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.studytrack.india.domain.model.AttendanceSummary
import com.studytrack.india.domain.model.Subject

@Composable
fun SubjectQuickCard(
    subject: Subject,
    summary: AttendanceSummary?,
    logbookCount: Int?,
    isMedical: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        tonalElevation = 1.dp
    ) {
        Row(modifier = Modifier.height(72.dp)) {
            Box(modifier = Modifier
                .width(8.dp)
                .fillMaxHeight()
                .background(Color(subject.subjectColor)))
            Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.name, style = MaterialTheme.typography.titleMedium)
                        Text(subject.code,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    summary?.let { s ->
                        PercentBadge(s.currentPercent, s.thresholdPercent)
                    }
                }
                if (isMedical && logbookCount != null && logbookCount > 0) {
                    Text(
                        "$logbookCount case${if (logbookCount == 1) "" else "s"} logged",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PercentBadge(currentPercent: Float, threshold: Float) {
    val color = when {
        currentPercent >= threshold -> MaterialTheme.colorScheme.secondaryContainer
        currentPercent >= threshold - 10f -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    Surface(
        color = color,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            "${currentPercent.toInt()}%",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
