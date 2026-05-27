package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.core.util.PhotoStorage
import javax.inject.Inject

class CommitLogbookPhotoUseCase @Inject constructor(
    private val photoStorage: PhotoStorage
) {
    suspend operator fun invoke(draftAbsolutePath: String): String? =
        photoStorage.commitDraft(draftAbsolutePath)
}
