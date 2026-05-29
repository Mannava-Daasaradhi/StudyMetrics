package com.studytrack.india.presentation.backup

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.presentation.backup.components.ManifestPreviewCard
import com.studytrack.india.presentation.backup.components.PasswordField
import com.studytrack.india.presentation.backup.components.TypeToConfirmDialog
import com.studytrack.india.presentation.logbook.components.SecureScreen
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestoreFlowScreen(
    onBack: () -> Unit,
    viewModel: RestoreFlowViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.onFilePicked(it) } }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                RestoreFlowEvent.RestoreComplete -> {
                    snackbarHostState.showSnackbar("Restore complete! Restarting…")
                    (context as? Activity)?.recreate()
                }
            }
        }
    }

    SecureScreen {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Restore from backup") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(8.dp))

                when (state.step) {
                    RestoreFlowStep.PICK_FILE -> {
                        Text(
                            "Pick a backup ZIP file you previously created with StudyMetrics.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedButton(
                            onClick = { filePicker.launch(arrayOf("application/zip")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Pick backup file")
                        }
                    }

                    RestoreFlowStep.ENTER_PASSWORD, RestoreFlowStep.PREVIEWING -> {
                        Text(
                            "Enter the password you used when creating this backup.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        PasswordField(
                            value = state.password,
                            onChange = viewModel::onPasswordChanged,
                            label = "Backup password",
                            modifier = Modifier.fillMaxWidth(),
                            isError = state.errorMessage != null && state.step == RestoreFlowStep.ENTER_PASSWORD
                        )
                        state.errorMessage?.let { msg ->
                            Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = viewModel::onPickDifferentFile,
                                modifier = Modifier.weight(1f)
                            ) { Text("Pick different file") }
                            Button(
                                onClick = viewModel::onValidateClicked,
                                enabled = state.password.isNotEmpty() && state.step == RestoreFlowStep.ENTER_PASSWORD,
                                modifier = Modifier.weight(1f)
                            ) { Text("Continue") }
                        }
                        if (state.step == RestoreFlowStep.PREVIEWING) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }

                    RestoreFlowStep.CONFIRMING -> {
                        val readiness = state.readiness
                        if (readiness != null) {
                            ManifestPreviewCard(readiness = readiness, modifier = Modifier.fillMaxWidth())
                        }
                        Spacer(Modifier.height(4.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Text(
                                "⚠ This will replace ALL your current data. This cannot be undone.",
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = viewModel::onPickDifferentFile,
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancel") }
                            Button(
                                onClick = { showConfirmDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) { Text("Restore") }
                        }
                    }

                    RestoreFlowStep.APPLYING -> {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator()
                                Spacer(Modifier.width(16.dp))
                                Text("Restoring your data…", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    RestoreFlowStep.SUCCESS -> {
                        Text(
                            "Restore complete! The app is restarting.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    RestoreFlowStep.ERROR -> {
                        Text(
                            state.errorMessage ?: "An unexpected error occurred.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = viewModel::onPickDifferentFile,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Try again") }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showConfirmDialog) {
        TypeToConfirmDialog(
            title = "Replace all data?",
            body = "Type REPLACE to confirm. This permanently replaces every subject, attendance record, logbook entry, photo, and study session with the backup contents. This cannot be undone.",
            confirmToken = "REPLACE",
            confirmLabel = "Restore",
            onConfirm = {
                showConfirmDialog = false
                viewModel.onRestoreConfirmed()
            },
            onCancel = { showConfirmDialog = false }
        )
    }
}
