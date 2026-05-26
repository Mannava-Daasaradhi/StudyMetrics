package com.studytrack.india.data.qr

import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScanner
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lazy-initialized BarcodeScanner configured for QR codes only.
 *
 * Why constrain to QR_CODE: ML Kit by default also detects EAN, Code 128,
 * Aztec, etc. Filtering down to a single format speeds up detection on
 * older devices (model is smaller in the bundled artifact when only one
 * format is requested at runtime — but the APK size benefit is fixed).
 *
 * Why @Singleton: BarcodeScanner is expensive to allocate (loads the TFLite
 * model). The scanner is reusable across multiple ImageProxy frames.
 * `BarcodeScanner.close()` is called in `release()` — invoked when the
 * scanner UI tears down.
 */
@Singleton
class MlKitBarcodeProvider @Inject constructor() {

    @Volatile private var scanner: BarcodeScanner? = null

    fun get(): BarcodeScanner {
        return scanner ?: synchronized(this) {
            scanner ?: BarcodeScanning.getClient(
                BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
            ).also { scanner = it }
        }
    }

    /** Release the underlying scanner. Idempotent. */
    fun release() {
        synchronized(this) {
            scanner?.close()
            scanner = null
        }
    }
}
