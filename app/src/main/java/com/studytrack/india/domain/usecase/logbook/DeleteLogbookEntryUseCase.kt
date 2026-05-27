package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.PhotoStorage
import com.studytrack.india.domain.repository.LogbookEntryRepository
import javax.inject.Inject

class DeleteLogbookEntryUseCase @Inject constructor(
    private val repo: LogbookEntryRepository,
    private val photoStorage: PhotoStorage,
    private val crashReporter: CrashReporter
) {

    suspend operator fun invoke(id: Long): Boolean {
        return try {
            val existing = repo.getById(id) ?: return false
            existing.photoAbsolutePath?.let { photoStorage.deleteCommittedPhoto(it) }
            repo.deleteById(id) > 0
        } catch (t: Throwable) {
            crashReporter.recordCrash(t, "DeleteLogbookEntryUseCase id=$id")
            false
        }
    }
}
