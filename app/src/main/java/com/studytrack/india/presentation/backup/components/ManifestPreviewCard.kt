package com.studytrack.india.presentation.backup.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studytrack.india.core.model.RestoreReadiness
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ManifestPreviewCard(readiness: RestoreReadiness, modifier: Modifier = Modifier) {
    val m = readiness.manifest
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Backup details", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Kv("Generated", readiness.generatedAtZdt.format(FMT))
            Kv("App version", "${m.appVersionName} (${m.appVersionCode})")
            Kv("Profile", m.studentProfile)
            Kv("Subjects", m.counts.subjects.toString())
            Kv("Attendance records", m.counts.attendanceRecords.toString())
            Kv("Logbook entries", m.counts.logbookEntries.toString())
            Kv("Study sessions", m.counts.studySessions.toString())
            Kv("Photos", m.counts.photos.toString())
        }
    }
}

@Composable
private fun Kv(key: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(key, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private val FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm 'IST'", Locale.ENGLISH)
