package com.studytrack.india.core.model

/**
 * A single suggested subject in the pre-seeded MBBS curriculum quick-add list.
 *
 * Templates are filtered by [MbbsPhase] at runtime via [com.studytrack.india.data.seed.MbbsCurriculum.forPhase].
 * Each template, when accepted by the user, becomes one row in the `subjects` table.
 *
 * - code is the short code (e.g. "ANAT", "MED") that becomes SubjectEntity.code.
 *   Uniqueness is checked case-insensitively against existing codes in the same
 *   academic period; if the user already has a subject with this code, the template
 *   is shown pre-checked + disabled in the sheet (so it never duplicates).
 * - classType defaults to THEORY for Phase 1/2/3-Part-1 and CLINICAL_POSTING for
 *   Phase 3 Part 2 subjects (Medicine/Surgery/OBG/Pediatrics) because ward postings
 *   dominate attendance tracking in the final clinical year.
 * - department + minPostingHours are populated only for CLINICAL_POSTING templates;
 *   null otherwise.
 */
data class MbbsCurriculumTemplate(
    val name: String,
    val code: String,
    val classType: MedicalClassType,
    val credits: Int,
    val department: String?,
    val minPostingHours: Int?
)
