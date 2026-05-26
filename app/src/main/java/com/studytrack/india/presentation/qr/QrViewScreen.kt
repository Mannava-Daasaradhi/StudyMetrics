package com.studytrack.india.presentation.qr

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.util.QrConstants
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrViewScreen(
    subjectId: Long,
    onBack: () -> Unit,
    vm: QrViewViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is QrViewEvent.ShowMessage -> snackbarHost.showSnackbar(ev.text)
                is QrViewEvent.ShareBitmapFile -> {
                    val file = File(ev.absolutePath)
                    val authority = context.packageName + QrConstants.FILE_PROVIDER_AUTHORITY_SUFFIX
                    val uri = FileProvider.getUriForFile(context, authority, file)
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "Share QR"))
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.subject?.name ?: "QR code") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { vm.onRotate() },
                        enabled = !state.isRotating
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Rotate code")
                    }
                    IconButton(
                        onClick = { vm.onShare() },
                        enabled = state.bitmap != null
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share QR")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> CircularProgressIndicator()
                state.errorMessage != null -> Text(
                    text = state.errorMessage ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )
                state.bitmap != null -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            bitmap = state.bitmap!!.asImageBitmap(),
                            contentDescription = "QR code for ${state.subject?.name}",
                            modifier = Modifier.size(280.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Code:  ${state.qrCode?.code ?: ""}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Print or paste this QR at the entrance. " +
                                   "Anyone with the code can mark attendance — " +
                                   "rotate it from the toolbar if shared in error.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
