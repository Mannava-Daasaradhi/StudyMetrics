package com.studytrack.india.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * The per-subject opaque secret used to validate scanned QR payloads.
 *
 * Why ONE row per subject (unique index on subjectId):
 * - A QR payload encodes a single `code` plus a `slotId`. The slot already
 *   uniquely identifies a subject (via slot.subjectId). Keeping the code
 *   one-per-subject means rotating the code revokes ALL prior QRs for that
 *   subject in a single operation — important if the user worries their
 *   classroom QR sticker was photographed and circulated.
 *
 * Why we don't store the code on the SubjectEntity directly:
 * - Module 6's SubjectEntity is locked. Adding a column there would mutate
 *   that entity's contract and force a re-read of every Module 6 plan
 *   downstream. A side table with a CASCADE FK is additive.
 *
 * Why `code` is plain TEXT and not hashed:
 * - Module 18 (SQLCipher) encrypts the whole DB at rest. Hashing here would
 *   prevent us from rendering the code in `QrViewScreen` — the user
 *   legitimately needs to see and re-print it. Trust boundary is the DB
 *   file, not the column.
 */
@Entity(
    tableName = "subject_qr_codes",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["subjectId"], unique = true)
    ]
)
data class SubjectQrCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "subjectId") val subjectId: Long,
    @ColumnInfo(name = "code") val code: String,
    /** IST epoch-millis of the most recent rotation (or initial generation). */
    @ColumnInfo(name = "rotatedAt") val rotatedAt: Long,
    /** IST epoch-millis of the row's first insert. Immutable. */
    @ColumnInfo(name = "createdAt") val createdAt: Long
)
