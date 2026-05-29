package com.studytrack.india.presentation.qr

import android.app.Activity
import android.view.WindowManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.data.qr.MlKitBarcodeProvider
import com.studytrack.india.data.qr.QrScannerAnalyzer
import com.studytrack.india.presentation.permissions.rememberCameraPermissionState
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executors

@EntryPoint
@InstallIn(SingletonComponent::class)
interface QrScannerEntryPoint {
    fun crashReporter(): CrashReporter
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    onBack: () -> Unit,
    vm: QrScannerViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHost = remember { SnackbarHostState() }
    val cameraPermission = rememberCameraPermissionState()

    // FLAG_SECURE on while the scanner is visible — prevent screenshot of
    // any payloads that may carry per-subject codes.
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is QrScannerEvent.ShowMessage -> snackbarHost.showSnackbar(ev.text)
                is QrScannerEvent.NavigateToAttendanceDetail -> { /* future: jump to detail */ }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan QR") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.onTorchToggle() }) {
                        Icon(
                            imageVector = if (state.torchOn) Icons.Filled.FlashOn
                                          else Icons.Filled.FlashOff,
                            contentDescription = "Toggle torch"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                !cameraPermission.granted && cameraPermission.permanentlyDenied -> {
                    PermissionPermanentlyDenied()
                }
                !cameraPermission.granted -> {
                    PermissionGate(
                        rationale = cameraPermission.shouldShowRationale,
                        onGrant = { cameraPermission.request() }
                    )
                }
                else -> {
                    CameraSurface(
                        torchOn = state.torchOn,
                        onCameraReady = vm::onCameraReady,
                        onRawDetected = vm::onRawDetected,
                        lifecycleOwner = lifecycleOwner
                    )
                    ReticleOverlay()
                    if (state.isInCooldown) {
                        CooldownChip()
                    }
                    PrivacyLine()
                }
            }
        }
    }
}

@Composable
private fun PermissionGate(rationale: Boolean, onGrant: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (rationale)
                "StudyMetrics needs camera access to scan QR codes. " +
                "Frames are processed entirely on-device — nothing is uploaded."
            else
                "Grant camera access to scan attendance QR codes.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onGrant) { Text("Grant camera access") }
    }
}

@Composable
private fun PermissionPermanentlyDenied() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Camera permission is permanently denied. Enable it from " +
                   "Settings → Apps → StudyMetrics → Permissions → Camera.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CameraSurface(
    torchOn: Boolean,
    onCameraReady: (Boolean) -> Unit,
    onRawDetected: (String) -> Unit,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val context = LocalContext.current
    val provider = remember { MlKitBarcodeProvider() }
    val crashReporter = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            QrScannerEntryPoint::class.java
        ).crashReporter()
    }
    val analyzerExec = remember { Executors.newSingleThreadExecutor() }
    val cameraControlRef = remember { mutableStateOf<androidx.camera.core.CameraControl?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            provider.release()
            analyzerExec.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val future = ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                try {
                    val cameraProvider = future.get()
                    val previewUseCase = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val analysisUseCase = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { it.setAnalyzer(
                            analyzerExec,
                            QrScannerAnalyzer(
                                provider = provider,
                                crashReporter = crashReporter,
                                onDetected = onRawDetected
                            )
                        ) }
                    val selector = CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        previewUseCase,
                        analysisUseCase
                    )
                    cameraControlRef.value = camera.cameraControl
                    onCameraReady(true)
                } catch (t: Throwable) {
                    crashReporter.recordCrash(t, "QrScannerScreen.cameraBind")
                    onCameraReady(false)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )

    LaunchedEffect(torchOn) {
        cameraControlRef.value?.enableTorch(torchOn)
    }
}

@Composable
private fun BoxScope.ReticleOverlay() {
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .size(240.dp)
            .background(Color.Transparent)
    ) {
        // Simple corner-bracket reticle. Material3 doesn't ship one;
        // we hand-draw with thin outlined boxes.
        val cornerSize = 32.dp
        listOf(
            Alignment.TopStart, Alignment.TopEnd,
            Alignment.BottomStart, Alignment.BottomEnd
        ).forEach { corner ->
            Box(
                modifier = Modifier
                    .align(corner)
                    .size(cornerSize)
                    .background(Color.White.copy(alpha = 0.85f))
                    .alpha(0.0f)            // invisible; replace with Canvas for real corners
            )
        }
    }
}

@Composable
private fun BoxScope.CooldownChip() {
    AssistChip(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 16.dp),
        onClick = {},
        label = { Text("Processing…") }
    )
}

@Composable
private fun BoxScope.PrivacyLine() {
    Surface(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            text = "Frames are processed on this device only. Nothing is uploaded.",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}
