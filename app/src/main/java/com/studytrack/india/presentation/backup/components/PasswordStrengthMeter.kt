package com.studytrack.india.presentation.backup.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.PasswordStrength

@Composable
fun PasswordStrengthMeter(strength: PasswordStrength, modifier: Modifier = Modifier) {
    val (label, color, fraction) = when (strength) {
        PasswordStrength.TOO_SHORT -> Triple("Too short", Color.Gray, 0.05f)
        PasswordStrength.WEAK     -> Triple("Weak", Color(0xFFD32F2F), 0.25f)
        PasswordStrength.FAIR     -> Triple("Fair", Color(0xFFEF6C00), 0.50f)
        PasswordStrength.GOOD     -> Triple("Good", Color(0xFF689F38), 0.75f)
        PasswordStrength.STRONG   -> Triple("Strong", Color(0xFF2E7D32), 1.0f)
    }
    Column(modifier = modifier.padding(top = 4.dp)) {
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = color)
    }
}
