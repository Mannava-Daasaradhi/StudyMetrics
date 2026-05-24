package com.studytrack.india.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.core.model.StudentProfile
import com.studytrack.india.domain.usecase.holiday.SeedNationalHolidaysUseCase
import com.studytrack.india.domain.usecase.settings.CompleteOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSelectionViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val seedHolidays: SeedNationalHolidaysUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSelectionUiState())
    val uiState: StateFlow<ProfileSelectionUiState> = _uiState.asStateFlow()

    private val _navigateToHome = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 1)
    val navigateToHome: SharedFlow<Unit> = _navigateToHome.asSharedFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name.take(50), nameError = null) }
    }

    fun onProfileSelected(profile: StudentProfile) {
        _uiState.update { it.copy(selectedProfile = profile) }
    }

    fun onContinueClicked() {
        val state = _uiState.value
        val profile = state.selectedProfile
        if (profile == null) {
            _uiState.update { it.copy(profileError = "Choose a profile") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            when (completeOnboarding(profile, state.name)) {
                CompleteOnboardingUseCase.Result.Success -> {
                    seedHolidays()
                    _uiState.update { it.copy(isSubmitting = false) }
                    _navigateToHome.tryEmit(Unit)
                }
                CompleteOnboardingUseCase.Result.BlankName -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, nameError = "Enter your name")
                    }
                }
            }
        }
    }
}

data class ProfileSelectionUiState(
    val name: String = "",
    val selectedProfile: StudentProfile? = null,
    val isSubmitting: Boolean = false,
    val nameError: String? = null,
    val profileError: String? = null
) {
    val canContinue: Boolean
        get() = !isSubmitting && name.isNotBlank() && selectedProfile != null
}
