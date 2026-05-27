package com.studytrack.india.domain.usecase.home

import com.studytrack.india.core.model.BatteryOptimizationStatus
import com.studytrack.india.core.util.BatteryOptimizationCheck
import javax.inject.Inject

class CheckBatteryOptimizationUseCase @Inject constructor(
    private val check: BatteryOptimizationCheck
) {
    operator fun invoke(): BatteryOptimizationStatus = check.check()
}
