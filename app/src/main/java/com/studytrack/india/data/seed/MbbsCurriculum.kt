package com.studytrack.india.data.seed

import com.studytrack.india.core.model.MbbsCurriculumTemplate
import com.studytrack.india.core.model.MbbsPhase
import com.studytrack.india.core.model.MedicalClassType

/**
 * Hard-coded NMC (National Medical Commission) competency-based undergraduate
 * curriculum mapping for the four MBBS phases. Credits are not standardised by NMC —
 * the values here are pragmatic weights (1-10) reflecting relative subject load and
 * are bounded by Subject.MIN_CREDITS / MAX_CREDITS from Module 6.
 *
 * Total: 15 templates (3 + 5 + 3 + 4).
 *
 * Maintenance note: if the NMC syllabus changes, edit ONLY the four phase* lists
 * below. The use case, ViewModel, and sheet UI are data-driven and need no edits.
 */
object MbbsCurriculum {

    fun forPhase(phase: MbbsPhase): List<MbbsCurriculumTemplate> = when (phase) {
        MbbsPhase.PHASE_1 -> phase1
        MbbsPhase.PHASE_2 -> phase2
        MbbsPhase.PHASE_3_PART1 -> phase3Part1
        MbbsPhase.PHASE_3_PART2 -> phase3Part2
    }

    private val phase1: List<MbbsCurriculumTemplate> = listOf(
        MbbsCurriculumTemplate(
            name = "Anatomy",
            code = "ANAT",
            classType = MedicalClassType.THEORY,
            credits = 8,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Physiology",
            code = "PHYS",
            classType = MedicalClassType.THEORY,
            credits = 8,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Biochemistry",
            code = "BIOC",
            classType = MedicalClassType.THEORY,
            credits = 5,
            department = null,
            minPostingHours = null
        )
    )

    private val phase2: List<MbbsCurriculumTemplate> = listOf(
        MbbsCurriculumTemplate(
            name = "Pathology",
            code = "PATH",
            classType = MedicalClassType.THEORY,
            credits = 8,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Pharmacology",
            code = "PHAR",
            classType = MedicalClassType.THEORY,
            credits = 8,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Microbiology",
            code = "MICR",
            classType = MedicalClassType.THEORY,
            credits = 6,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Forensic Medicine",
            code = "FMT",
            classType = MedicalClassType.THEORY,
            credits = 3,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Community Medicine",
            code = "COMM",
            classType = MedicalClassType.THEORY,
            credits = 4,
            department = null,
            minPostingHours = null
        )
    )

    private val phase3Part1: List<MbbsCurriculumTemplate> = listOf(
        MbbsCurriculumTemplate(
            name = "ENT",
            code = "ENT",
            classType = MedicalClassType.THEORY,
            credits = 4,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Ophthalmology",
            code = "OPHT",
            classType = MedicalClassType.THEORY,
            credits = 4,
            department = null,
            minPostingHours = null
        ),
        MbbsCurriculumTemplate(
            name = "Community Medicine II",
            code = "COMM2",
            classType = MedicalClassType.THEORY,
            credits = 4,
            department = null,
            minPostingHours = null
        )
    )

    private val phase3Part2: List<MbbsCurriculumTemplate> = listOf(
        MbbsCurriculumTemplate(
            name = "General Medicine",
            code = "MED",
            classType = MedicalClassType.CLINICAL_POSTING,
            credits = 10,
            department = "Medicine",
            minPostingHours = 160
        ),
        MbbsCurriculumTemplate(
            name = "General Surgery",
            code = "SURG",
            classType = MedicalClassType.CLINICAL_POSTING,
            credits = 10,
            department = "Surgery",
            minPostingHours = 160
        ),
        MbbsCurriculumTemplate(
            name = "Obstetrics & Gynaecology",
            code = "OBG",
            classType = MedicalClassType.CLINICAL_POSTING,
            credits = 8,
            department = "OBG",
            minPostingHours = 160
        ),
        MbbsCurriculumTemplate(
            name = "Pediatrics",
            code = "PED",
            classType = MedicalClassType.CLINICAL_POSTING,
            credits = 6,
            department = "Pediatrics",
            minPostingHours = 160
        )
    )
}
