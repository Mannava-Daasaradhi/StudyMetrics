package com.studytrack.india.presentation.backup

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.PasswordStrength
import com.studytrack.india.presentation.backup.components.PasswordField
import com.studytrack.india.presentation.backup.components.PasswordStrengthMeter
import com.studytrack.india.presentation.logbook.components.SecureScreen
import kotlinx.coroutines.flow.collectLatest
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBackupScreen(
    onBack: () -> Unit,
    viewModel: CreateBackupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is CreateBackupEvent.ShareFile -> {
                    val authority = "${context.packageName}.fileprovider"
                    val uri = FileProvider.getUriForFile(context, authority, event.file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share backup"))
                    snackbarHostState.showSnackbar("Backup created successfully!")
                }
            }
        }
    }

    SecureScreen {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Create backup") },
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

                Text(
                    "This password is the ONLY thing protecting your data once the backup leaves " +
                        "this device. There is no recovery if you forget it. Use at least 12 characters " +
                        "with a mix of letters, numbers or symbols — or a 16+ character passphrase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                PasswordField(
                    value = state.password,
                    onChange = viewModel::onPasswordChanged,
                    label = "Password",
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.errorMessage != null && state.step == CreateBackupStep.IDLE
                )

                PasswordStrengthMeter(
                    strength = state.passwordStrength,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.password.isNotEmpty() &&
                    state.passwordStrength < PasswordStrength.FAIR
                ) {
                    Text(
                        "Not strong enough yet — needs ≥12 characters with at least two of: " +
                            "lowercase, UPPERCASE, digits, symbols (or a 16+ character passphrase).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PasswordField(
                    value = state.confirmPassword,
                    onChange = viewModel::onConfirmPasswordChanged,
                    label = "Confirm password",
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = if (state.confirmPassword.isNotEmpty() && state.confirmPassword != state.password) {
                        "Passwords don't match"
                    } else null,
                    isError = state.confirmPassword.isNotEmpty() && state.confirmPassword != state.password
                )

                state.errorMessage?.let { msg ->
                    Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.weight(1f, fill = false))

                Button(
                    onClick = viewModel::onCreateClicked,
                    enabled = state.canCreate && state.step == CreateBackupStep.IDLE,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Create backup")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (state.step == CreateBackupStep.GENERATING) {
        AlertDialog(
            onDismissRequest = { },
            title = null,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Creating backup…", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Encrypting with AES-256",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = { }
        )
    }

    if (state.step == CreateBackupStep.ERROR) {
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text("Backup failed") },
            text = { Text(state.errorMessage ?: "An unexpected error occurred.") },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("OK") }
            }
        )
    }
}
