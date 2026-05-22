package com.studytrack.india.presentation.debug

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.BuildConfig
import com.studytrack.india.data.local.AppDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevMenuScreen(
    onBack: () -> Unit,
    viewModel: DevMenuViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer options") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState())) {

            SectionHeader("Build info")
            InfoRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            InfoRow("Build type", BuildConfig.BUILD_TYPE)
            InfoRow("DB version", AppDatabase.VERSION.toString())
            InfoRow("Period count", state.periodCount.toString())
            InfoRow("Active period id", state.activePeriodId.toString())

            Divider()
            SectionHeader("Database actions")
            ActionButton("Seed sample period", onClick = viewModel::onSeedSampleData)
            ActionButton("Clear all periods", onClick = viewModel::onClearAllPeriods)
            ActionButton("Force crash (verify handler)", onClick = viewModel::onForceCrash,
                tone = MaterialTheme.colorScheme.error)

            Divider()
            SectionHeader("AppSettings dump")
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 1.dp
            ) {
                Text(
                    text = state.settingsDump,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Divider()
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Crash log files")
                Spacer(Modifier.weight(1f))
                TextButton(onClick = viewModel::onClearCrashLogs,
                    modifier = Modifier.padding(end = 16.dp)) { Text("Clear") }
            }
            if (state.crashLogFiles.isEmpty()) {
                Text("No crash logs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            } else {
                state.crashLogFiles.forEach { file ->
                    InfoRow(file.name, "${file.sizeBytes} bytes")
                }
            }

            Divider()
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Recent log lines (in-memory)")
                Spacer(Modifier.weight(1f))
                TextButton(onClick = viewModel::onRefreshLogBuffer) { Text("Refresh") }
                TextButton(onClick = viewModel::onClearLogBuffer,
                    modifier = Modifier.padding(end = 16.dp)) { Text("Clear") }
            }
            if (state.recentLogLines.isEmpty()) {
                Text("Log buffer empty.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp).padding(horizontal = 16.dp)) {
                    items(state.recentLogLines) { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit,
                         tone: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = tone),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    ) { Text(text) }
}
