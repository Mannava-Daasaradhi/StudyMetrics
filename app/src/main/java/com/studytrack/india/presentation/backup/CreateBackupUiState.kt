package com.studytrack.india.presentation.backup

import com.studytrack.india.core.model.PasswordStrength

enum class CreateBackupStep { IDLE, GENERATING, SUCCESS, ERROR }

data class CreateBackupUiState(
    val step: CreateBackupStep = CreateBackupStep.IDLE,
    val password: String = "",
    val confirmPassword: String = "",
    val passwordStrength: PasswordStrength = PasswordStrength.TOO_SHORT,
    val canCreate: Boolean = false,
    val errorMessage: String? = null
)
