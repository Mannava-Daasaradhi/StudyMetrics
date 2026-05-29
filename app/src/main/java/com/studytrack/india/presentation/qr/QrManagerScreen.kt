package com.studytrack.india.presentation.qr

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrManagerScreen(
    onBack: () -> Unit,
    onOpenSubjectQr: (Long) -> Unit,
    vm: QrManagerViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is QrManagerEvent.ShowMessage -> snackbarHost.showSnackbar(ev.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QR codes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            state.emptyStateMessage != null -> Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.emptyStateMessage ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(state.rows, key = { it.subject.id }) { row ->
                    ListItem(
                        headlineContent = { Text(row.subject.name) },
                        supportingContent = {
                            Text(
                                if (row.hasCode) "QR configured" else "Tap to generate"
                            )
                        },
                        leadingContent = {
                            Icon(Icons.Filled.QrCode2, contentDescription = null)
                        },
                        modifier = Modifier.clickable { onOpenSubjectQr(row.subject.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
