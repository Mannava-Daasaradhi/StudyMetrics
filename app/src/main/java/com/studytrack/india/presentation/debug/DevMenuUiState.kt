package com.studytrack.india.presentation.debug

data class DevMenuUiState(
    val isLoading: Boolean = true,
    val settingsDump: String = "",
    val periodCount: Int = 0,
    val activePeriodId: Long = 0L,
    val crashLogFiles: List<CrashLogFileInfo> = emptyList(),
    val recentLogLines: List<String> = emptyList()
)

data class CrashLogFileInfo(val name: String, val sizeBytes: Long)
