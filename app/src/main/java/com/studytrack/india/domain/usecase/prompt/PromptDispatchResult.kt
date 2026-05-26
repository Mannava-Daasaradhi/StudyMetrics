package com.studytrack.india.domain.usecase.prompt

/**
 * Outcome of a single AttendancePromptWorker fire processed by
 * [HandlePromptFireUseCase].
 *
 * Order of evaluation (first match wins):
 *   SuppressedHoliday → SlotDeleted → SubjectDeleted → WrongDay →
 *   StaleDate → AlreadyMarked → Prompted | Error
 *
 * Holiday MUST come first per rule #7.
 */
sealed interface PromptDispatchResult {
    /** A notification was surfaced. */
    data object Prompted : PromptDispatchResult
    /** Today is a holiday (rule #7). */
    data object SuppressedHoliday : PromptDispatchResult
    data object SlotDeleted : PromptDispatchResult
    data object SubjectDeleted : PromptDispatchResult
    data object WrongDay : PromptDispatchResult
    data object StaleDate : PromptDispatchResult
    data class AlreadyMarked(val recordId: Long) : PromptDispatchResult
    data class Error(val message: String) : PromptDispatchResult
}
