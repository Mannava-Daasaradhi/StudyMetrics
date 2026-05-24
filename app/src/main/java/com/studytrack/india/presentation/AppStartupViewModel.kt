package com.studytrack.india.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.india.domain.usecase.holiday.SeedNationalHolidaysUseCase
import com.studytrack.india.domain.usecase.settings.GetAppSettingsUseCase
import com.studytrack.india.presentation.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppStartupViewModel @Inject constructor(
    private val getAppSettings: GetAppSettingsUseCase,
    private val seedHolidays: SeedNationalHolidaysUseCase
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = getAppSettings().first()
            _startDestination.value = if (initial == null) {
                Destinations.ProfileSelection.route
            } else {
                Destinations.Home.route
            }
        }
        viewModelScope.launch {
            seedHolidays()
        }
    }
}
