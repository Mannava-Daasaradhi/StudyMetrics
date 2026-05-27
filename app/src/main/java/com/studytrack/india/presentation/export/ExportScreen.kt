package com.studytrack.india.presentation.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.india.core.model.ExportFile
import com.studytrack.india.presentation.export.components.ExportTypeCard
import com.studytrack.india.presentation.export.components.LogbookExportWarningDialog
import com.studytrack.india.presentation.export.components.RecentExportsList
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    onBack: () -> Unit,
    viewModel: ExportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.snackbarMessage) {
        val m = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(m)
        viewModel.onSnackbarShown()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is ExportEvent.Share -> launchShareIntent(context, event.file)
                is ExportEvent.Open -> launchOpenIntent(context, event.file)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export your data") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "What would you like to export?",
                style = MaterialTheme.typography.titleMedium
            )
            state.availableTypes.forEach { type ->
                ExportTypeCard(
                    type = type,
                    enabled = !state.isGenerating,
                    onClick = { viewModel.onTypeSelected(type) }
                )
            }

            Spacer(Modifier.height(8.dp))
            Divider()

            Text(
                "Recent exports",
                style = MaterialTheme.typography.titleMedium
            )
            RecentExportsList(
                files = state.recentExports,
                onShare = viewModel::onShare,
                onOpen = viewModel::onOpen,
                onDelete = viewModel::onDelete
            )

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Files are saved on this device only until you tap Share. " +
                    "StudyTrack never uploads anything on its own.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (state.showDateRangePicker) {
        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = state.pendingStart?.toUtcEpochMs(),
            initialSelectedEndDateMillis = state.pendingEnd?.toUtcEpochMs(),
            initialDisplayMode = DisplayMode.Picker
        )
        DatePickerDialog(
            onDismissRequest = viewModel::onDateRangeCancelled,
            confirmButton = {
                TextButton(
                    enabled = dateRangePickerState.selectedStartDateMillis != null &&
                        dateRangePickerState.selectedEndDateMillis != null,
                    onClick = {
                        val s = dateRangePickerState.selectedStartDateMillis!!.fromUtcEpochMs()
                        val e = dateRangePickerState.selectedEndDateMillis!!.fromUtcEpochMs()
                        viewModel.onDateRangeSelected(s, e)
                    }
                ) { Text("Generate") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDateRangeCancelled) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = dateRangePickerState)
        }
    }

    if (state.showLogbookWarning) {
        LogbookExportWarningDialog(
            onAcknowledge = viewModel::onLogbookWarningAcknowledged,
            onCancel = viewModel::onLogbookWarningDismissed
        )
    }

    if (state.isGenerating) {
        AlertDialog(
            onDismissRequest = { /* not dismissable */ },
            title = null,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Spacer(Modifier.width(16.dp))
                    Text(state.generationLabel)
                }
            },
            confirmButton = { /* none */ }
        )
    }
}

private fun LocalDate.toUtcEpochMs(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.fromUtcEpochMs(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

private fun launchShareIntent(context: Context, file: ExportFile) {
    val authority = "${context.packageName}.fileprovider"
    val uri = FileProvider.getUriForFile(context, authority, File(file.absolutePath))
    val mime = file.exportType?.mimeType ?: "*/*"
    val subject = file.exportType?.displayName ?: file.fileName
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "StudyTrack — $subject")
        putExtra(Intent.EXTRA_TEXT, shareBody(file))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "Share via")
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(chooser)
}

private fun launchOpenIntent(context: Context, file: ExportFile) {
    val authority = "${context.packageName}.fileprovider"
    val uri = FileProvider.getUriForFile(context, authority, File(file.absolutePath))
    val mime = file.exportType?.mimeType ?: return
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mime)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        launchShareIntent(context, file)
    }
}

private fun shareBody(file: ExportFile): String {
    val tag = file.exportType?.displayName ?: "Export"
    return "$tag — StudyTrack India. Generated on " +
        file.modifiedAt.toLocalDate().toString() + " IST."
}
