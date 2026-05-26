package com.studytrack.india.domain.model

import com.studytrack.india.core.util.QrConstants
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * The on-the-wire QR payload. Format:
 *
 *     STUDYTRACK:<code>:<slotId>:<yyyy-MM-dd>
 *
 * Stateless pure data class with companion parse/format helpers. Lives in
 * domain so both `HandleQrScanUseCase` (scan side) and `QrCodeGenerator`
 * callers (generation side) speak the same wire format.
 *
 * Why exactly four colon-separated fields (no JSON, no protobuf):
 * - QR data capacity is finite. ECC Level M at v6 holds ~84 alphanumeric
 *   chars. STUDYTRACK (10) + ":" (1) + code (12) + ":" (1) + slotId (≤19) +
 *   ":" (1) + date (10) = ≤54 chars — well within capacity, leaving slack
 *   for future versioning.
 * - JSON would force quoting, doubling token usage and requiring a parser
 *   in both the generator and scanner.
 * - The four-field format is human-debuggable when piped through `adb` or
 *   a logcat dump.
 */
data class QrPayload(
    val code: String,
    val slotId: Long,
    val date: LocalDate
) {
    /** Serialize to wire format. */
    fun format(): String =
        listOf(
            QrConstants.PAYLOAD_PREFIX,
            code,
            slotId.toString(),
            date.format(ISO_DATE)
        ).joinToString(QrConstants.PAYLOAD_DELIMITER)

    companion object {
        private val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

        /**
         * Parse [raw] into a [QrPayload] or return null if any field is
         * malformed. NEVER throws.
         *
         * Permitted shapes:
         *   STUDYTRACK:ABC123:42:2026-05-23
         *
         * Rejected shapes:
         *   - missing prefix
         *   - wrong prefix capitalization
         *   - !=4 fields
         *   - empty code
         *   - non-numeric slotId
         *   - non-positive slotId
         *   - unparseable date
         *   - whitespace inside fields (trimmed only at outer boundary)
         */
        fun parse(raw: String?): QrPayload? {
            if (raw == null) return null
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            val parts = trimmed.split(QrConstants.PAYLOAD_DELIMITER)
            if (parts.size != 4) return null
            if (parts[0] != QrConstants.PAYLOAD_PREFIX) return null

            val code = parts[1]
            if (code.isEmpty()) return null
            if (code.any { it.isWhitespace() }) return null

            val slotId = parts[2].toLongOrNull() ?: return null
            if (slotId <= 0) return null

            val date = try {
                LocalDate.parse(parts[3], ISO_DATE)
            } catch (_: DateTimeParseException) {
                return null
            }

            return QrPayload(code = code, slotId = slotId, date = date)
        }

        /** Convenience builder used by tests and by `QrViewScreen`. */
        fun build(code: String, slotId: Long, date: LocalDate): QrPayload =
            QrPayload(code = code, slotId = slotId, date = date)
    }
}
