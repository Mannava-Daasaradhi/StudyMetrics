package com.studytrack.india.presentation.posting

import com.studytrack.india.domain.model.ClinicalPosting
import com.studytrack.india.domain.model.Subject

data class PostingListUiState(
    val isLoading: Boolean = true,
    val subject: Subject? = null,
    val postings: List<ClinicalPosting> = emptyList(),
    val errorMessage: String? = null,
    val notFound: Boolean = false,
    val isNotMedical: Boolean = false
)
