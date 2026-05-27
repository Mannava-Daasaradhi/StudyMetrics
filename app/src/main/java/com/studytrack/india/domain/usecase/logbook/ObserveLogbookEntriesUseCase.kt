package com.studytrack.india.domain.usecase.logbook

import com.studytrack.india.domain.model.LogbookEntry
import com.studytrack.india.domain.model.LogbookFilter
import com.studytrack.india.domain.repository.LogbookEntryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLogbookEntriesUseCase @Inject constructor(
    private val repo: LogbookEntryRepository
) {
    operator fun invoke(filter: LogbookFilter): Flow<List<LogbookEntry>> =
        repo.observeFiltered(filter)
}
