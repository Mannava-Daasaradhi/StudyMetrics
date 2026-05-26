package com.studytrack.india.domain.usecase.qr

import com.studytrack.india.domain.model.ClassSlot
import com.studytrack.india.domain.model.Subject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Outcome of a single QR scan attempt processed by HandleQrScanUseCase.
 *
 * Order of evaluation in the use case (the FIRST failing check returns):
 *   InvalidPayload → WrongDate → SlotNotFound → SubjectNotFound →
 *   NoCodeConfigured → CodeMismatch → Holiday → WrongDay → OutsideWindow →
 *   (then MarkAttendanceUseCase) → Success | Duplicate | OutOfPeriod | Error.
 *
 * Why this order:
 * - Structural failures first (parse, slot existence) — cheapest and most
 *   informative.
 * - Code mismatch BEFORE holiday — a wrong-code scan should never reveal
 *   whether today is a holiday in that subject's calendar.
 * - Holiday BEFORE day-of-week — rule #7 mandates the holiday check be
 *   the gate, not an optimization.
 */
sealed interface QrScanResult {

    data class Success(
        val recordId: Long,
        val subject: Subject,
        val slot: ClassSlot
    ) : QrScanResult

    data class InvalidPayload(val raw: String) : QrScanResult

    data class WrongDate(
        val payloadDate: LocalDate,
        val today: LocalDate
    ) : QrScanResult

    data class SlotNotFound(val slotId: Long) : QrScanResult

    data class SubjectNotFound(val subjectId: Long) : QrScanResult

    data class NoCodeConfigured(val subjectId: Long) : QrScanResult

    data object CodeMismatch : QrScanResult

    data class Holiday(val date: LocalDate) : QrScanResult

    data class WrongDay(
        val slotDay: DayOfWeek,
        val today: DayOfWeek
    ) : QrScanResult

    data class OutsideWindow(
        val slotStart: LocalTime,
        val slotEnd: LocalTime,
        val now: LocalTime
    ) : QrScanResult

    data class Duplicate(val existingRecordId: Long) : QrScanResult

    data object OutOfPeriod : QrScanResult

    data class Error(val message: String) : QrScanResult
}
