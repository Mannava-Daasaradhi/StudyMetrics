package com.studytrack.india.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.core.util.IstFormatters
import com.studytrack.india.presentation.settings.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStubScreen(
    onOpenSettings: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    val active = state.activePeriod
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("StudyTrack India") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (settings == null) { CircularProgressIndicator(); return@Column }
            Text("Welcome, ${settings.studentName}", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (settings.studentProfile == StudentProfile.ENGINEERING)
                    "Engineering profile - UGC 75% rule"
                else "Medical profile - NMC 75% per pillar",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(24.dp))
            if (active == null) {
                Text("No active period.", style = MaterialTheme.typography.bodyLarge)
                Text("Open Settings -> Active period to set one up.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(active.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${active.startDate.format(IstFormatters.DATE_DDMMYYYY_SLASH)} - " +
                        active.endDate.format(IstFormatters.DATE_DDMMYYYY_SLASH),
                    style = MaterialTheme.typography.bodyMedium
                )
                active.mbbsPhase?.let {
                    Text(it.displayName, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
