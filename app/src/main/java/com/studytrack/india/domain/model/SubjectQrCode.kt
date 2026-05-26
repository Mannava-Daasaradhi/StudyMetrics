package com.studytrack.india.domain.model

/**
 * The domain projection of SubjectQrCodeEntity. Identical shape — there is
 * no fancy mapping here, just an isolation boundary that prevents the
 * presentation layer from depending on Room types.
 *
 * `code` is opaque and printable; never include any user-identifying data.
 */
data class SubjectQrCode(
    val id: Long,
    val subjectId: Long,
    val code: String,
    val rotatedAt: Long,
    val createdAt: Long
)
