package com.studytrack.india.core.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pure-JVM QR generator backed by ZXing core. No Android Internet calls; no
 * Play Services dependency.
 *
 * Why @Singleton: QRCodeWriter is cheap to allocate but holds no state worth
 * caching beyond the JVM. The singleton wrapper is just for Hilt injection
 * symmetry with other generators in the project.
 *
 * Why ErrorCorrectionLevel.M: a balance between size and scannability under
 * partial occlusion / glare. M corrects up to ~15% data loss, sufficient for
 * a printed sticker that may scuff or smudge.
 */
@Singleton
class QrCodeGenerator @Inject constructor() {

    /**
     * Render a Bitmap encoding [payload]. Caller must call [Bitmap.recycle]
     * when done if memory pressure matters; for normal Compose use the
     * GC reclaims it once no Image holds a reference.
     */
    fun render(
        payload: String,
        sizePx: Int = QrConstants.QR_BITMAP_SIZE_PX,
        marginModules: Int = QrConstants.QR_MARGIN_MODULES
    ): Bitmap {
        require(payload.isNotEmpty()) { "QR payload must be non-empty" }
        require(sizePx in 100..2000) { "sizePx out of range: $sizePx" }

        val writer = QRCodeWriter()
        val hints = mapOf<EncodeHintType, Any>(
            EncodeHintType.MARGIN to marginModules,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = writer.encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                pixels[row + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp
    }
}
