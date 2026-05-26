package com.studytrack.india.data.qr

import android.annotation.SuppressLint
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.studytrack.india.core.debug.CrashReporter
import timber.log.Timber

/**
 * CameraX ImageAnalysis.Analyzer that scans each frame for QR codes via
 * ML Kit. Pushes the first non-empty raw value (`Barcode.rawValue`) to
 * [onDetected].
 *
 * Concurrency:
 * - CameraX invokes `analyze` on its own analysis executor (single thread
 *   by default). ML Kit's `process()` returns a Task that completes on its
 *   own pool. We close the `ImageProxy` in `addOnCompleteListener` so the
 *   next frame can flow.
 * - [onDetected] is invoked from the Task's completion thread; callers must
 *   re-dispatch to the main thread if updating UI.
 *
 * Lifecycle:
 * - [release] must be called when the host screen is torn down to release
 *   the ML Kit scanner. The analyzer itself is a thin wrapper; the scanner
 *   lives in [MlKitBarcodeProvider].
 */
class QrScannerAnalyzer(
    private val provider: MlKitBarcodeProvider,
    private val crashReporter: CrashReporter,
    private val onDetected: (rawValue: String) -> Unit
) : ImageAnalysis.Analyzer {

    @SuppressLint("UnsafeOptInUsageError")
    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val media = imageProxy.image
        if (media == null) {
            imageProxy.close()
            return
        }
        try {
            val input = InputImage.fromMediaImage(media, imageProxy.imageInfo.rotationDegrees)
            val scanner = provider.get()
            scanner.process(input)
                .addOnSuccessListener { barcodes ->
                    val raw = barcodes.firstNotNullOfOrNull { b: Barcode -> b.rawValue }
                    if (!raw.isNullOrBlank()) {
                        try {
                            onDetected(raw)
                        } catch (t: Throwable) {
                            crashReporter.recordCrash(t, "QrScannerAnalyzer.onDetected callback")
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Timber.tag("QrScannerAnalyzer").w(e, "Barcode detection failed")
                    crashReporter.recordCrash(e, "QrScannerAnalyzer.process onFailure")
                }
                .addOnCompleteListener { imageProxy.close() }
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "QrScannerAnalyzer.analyze outer")
            imageProxy.close()
        }
    }
}
