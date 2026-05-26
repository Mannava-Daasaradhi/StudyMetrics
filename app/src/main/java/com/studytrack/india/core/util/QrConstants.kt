package com.studytrack.india.core.util

object QrConstants {

    const val PAYLOAD_PREFIX = "STUDYTRACK"

    const val PAYLOAD_DELIMITER = ":"

    /**
     * Crockford-style base32 alphabet, with confusable glyphs removed
     * (I, L, O, U excluded; 0, 1 excluded). 30 characters.
     *
     * Why: a code may be re-typed by hand on a fallback flow. Removing
     * confusable glyphs makes manual transcription robust against
     * O/0, I/1/L, U/V confusion.
     */
    const val CODE_ALPHABET = "ABCDEFGHJKMNPQRSTVWXYZ23456789"

    /** Length of the per-subject code. 12 chars × log2(30) ≈ 58.6 bits. */
    const val CODE_LENGTH = 12

    /**
     * Allowed clock skew around slot start/end. Mirrors Module 9's
     * geofence window so the two auto-mark paths feel consistent.
     */
    const val WINDOW_MINUTES = 15L

    /**
     * Debounce window after a successful scan, in milliseconds. Suppresses
     * re-processing of the same QR while the camera is still seeing it.
     */
    const val SCAN_DEBOUNCE_MS = 2_000L

    /**
     * QR Bitmap render size (pixels). 600 px is the sweet spot — small
     * enough to render fast on a 2018-era device, big enough to be
     * scannable from a wall sticker at 1 m.
     */
    const val QR_BITMAP_SIZE_PX = 600

    /** ZXing margin (modules). 1 keeps quiet zone minimal. */
    const val QR_MARGIN_MODULES = 1

    /** Subdir under cacheDir for QR share staging. */
    const val QR_CACHE_SUBDIR = "qr_cache"

    /** FileProvider authority suffix; full = applicationId + ".fileprovider". */
    const val FILE_PROVIDER_AUTHORITY_SUFFIX = ".fileprovider"
}
