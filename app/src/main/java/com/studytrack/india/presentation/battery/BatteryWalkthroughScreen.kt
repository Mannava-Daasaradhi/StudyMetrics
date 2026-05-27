package com.studytrack.india.presentation.battery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.model.BatteryOptimizationStatus
import com.studytrack.india.presentation.battery.components.OemInstructionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryWalkthroughScreen(
    onBack: () -> Unit,
    viewModel: BatteryWalkthroughViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { ev ->
            when (ev) {
                is BatteryWalkthroughEvent.LaunchIntent -> {
                    try { context.startActivity(ev.intent) } catch (_: Throwable) {
                        snackbarHostState.showSnackbar("Could not open settings — follow the text steps.")
                    }
                }
                is BatteryWalkthroughEvent.ShowMessage -> snackbarHostState.showSnackbar(ev.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Battery optimisation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item("header") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Why this matters",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "Indian Android phones — especially MIUI, Realme, Vivo, and " +
                                    "OPPO builds — aggressively kill background apps to extend " +
                                    "battery life. Without whitelisting, your class reminders, " +
                                    "geofence triggers, attendance prompts, study timer, and " +
                                    "daily attendance summary may silently stop running. " +
                                    "Walk through the steps below once and you're set.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            item("status") {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (state.status == BatteryOptimizationStatus.IGNORED)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Current status: ${
                                when (state.status) {
                                    BatteryOptimizationStatus.IGNORED ->
                                        "Whitelisted (no optimisation)"
                                    BatteryOptimizationStatus.NOT_IGNORED ->
                                        "Being optimised (reminders may be dropped)"
                                    else -> "Unknown"
                                }
                            }",
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (state.status != BatteryOptimizationStatus.IGNORED) {
                            Button(onClick = viewModel::onRequestIgnore,
                                modifier = Modifier.padding(top = 8.dp)) {
                                Text("Whitelist StudyTrack")
                            }
                        }
                    }
                }
            }
            state.instruction?.let { inst ->
                item("instruction-card") {
                    OemInstructionCard(
                        instruction = inst,
                        onStepClick = viewModel::onStepClick
                    )
                }
            }
        }
    }
}
