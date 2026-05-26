package com.studytrack.india.presentation.posting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.repository.AcademicPeriodRepository
import com.studytrack.india.domain.repository.SubjectRepository
import com.studytrack.india.domain.usecase.posting.DeletePostingUseCase
import com.studytrack.india.domain.usecase.posting.GetPostingsForSubjectUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostingListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    subjectRepo: SubjectRepository,
    private val periodRepo: AcademicPeriodRepository,
    getPostingsForSubject: GetPostingsForSubjectUseCase,
    private val deletePosting: DeletePostingUseCase
) : ViewModel() {

    private val subjectId: Long = savedStateHandle.get<Long>(ARG_SUBJECT_ID) ?: -1L

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val notMedical = MutableStateFlow(false)

    val uiState: StateFlow<PostingListUiState> = combine(
        subjectRepo.observeById(subjectId),
        getPostingsForSubject(subjectId),
        notMedical
    ) { subject, postings, notMed ->
        if (subjectId <= 0L || subject == null) {
            PostingListUiState(isLoading = false, notFound = true)
        } else {
            PostingListUiState(
                isLoading = false,
                subject = subject,
                postings = postings,
                isNotMedical = notMed
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PostingListUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            val subject = subjectRepo.getById(subjectId) ?: return@launch
            val period = periodRepo.getById(subject.academicPeriodId) ?: return@launch
            notMedical.value = period.profileType != StudentProfile.MEDICAL
        }
    }

    fun onDelete(postingId: Long) {
        viewModelScope.launch {
            when (deletePosting(postingId)) {
                DeletePostingUseCase.Result.Success -> { }
                DeletePostingUseCase.Result.NotFound -> _errorMessage.value = "Posting no longer exists"
            }
        }
    }

    fun consumeError() { _errorMessage.value = null }

    companion object {
        const val ARG_SUBJECT_ID: String = "subjectId"
    }
}
