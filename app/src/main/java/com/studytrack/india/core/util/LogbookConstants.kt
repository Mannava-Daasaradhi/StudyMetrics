package com.studytrack.india.core.util

object LogbookConstants {

    const val MAX_PATIENT_INITIALS_LENGTH = 6
    const val MAX_DIAGNOSIS_LENGTH = 200
    const val MAX_PROCEDURE_NAME_LENGTH = 200
    const val MAX_CASE_NOTES_LENGTH = 2000
    const val MAX_FACULTY_NAME_LENGTH = 60

    const val LOGBOOK_PHOTOS_SUBDIR = "logbook_photos"
    const val LOGBOOK_CACHE_SUBDIR = "logbook_cache"
    const val DRAFT_PHOTO_FILENAME_PREFIX = "draft"
    const val COMMITTED_PHOTO_FILENAME_PREFIX = "photo"
    const val PHOTO_FILE_EXTENSION = "jpg"

    const val PATIENT_INITIALS_HELPER =
        "Use initials only, e.g. 'RKM'. Do NOT use full names."

    const val FACULTY_NAME_HELPER =
        "Initials recommended — e.g. 'Dr. R.K.M.'"

    const val PHOTO_PRIVACY_WARNING =
        "Do NOT photograph faces, ID badges, hospital wristbands, or " +
        "documents containing patient names. You are responsible for " +
        "anonymising under DPDP Act 2023."

    const val EDIT_PRIVACY_REMINDER =
        "Use only patient initials. Never names, MR numbers, ID badges, " +
        "or recognisable photos. You are responsible for anonymising " +
        "under DPDP Act 2023."
}
