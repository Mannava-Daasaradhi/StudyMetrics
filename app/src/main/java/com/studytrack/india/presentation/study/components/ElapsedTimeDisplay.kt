package com.studytrack.india.presentation.study.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ElapsedTimeDisplay(
    elapsedMs: Long,
    isPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val totalSec = (elapsedMs / 1000).coerceAtLeast(0L)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    val text = "%02d:%02d:%02d".format(h, m, s)
    Box(
        modifier = modifier.padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 64.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.primary
        )
    }
}
