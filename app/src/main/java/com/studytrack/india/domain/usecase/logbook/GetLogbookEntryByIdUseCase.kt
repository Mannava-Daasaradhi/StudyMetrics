package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.repository.LogbookEntryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLogbookEntryByIdUseCase @Inject constructor(
    private val repo: LogbookEntryRepository
) {
    operator fun invoke(id: Long): Flow<LogbookEntry?> = repo.observeById(id)
}
