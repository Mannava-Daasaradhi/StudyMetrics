package com.studytrack.india.domain.usecase.export

import android.content.Context
import com.studytrack.india.core.debug.CrashReporter
import com.studytrack.india.core.util.IndianClock
import org.mockito.kotlin.mock

val NoOpCrashReporter: CrashReporter by lazy {
    CrashReporter(mock<Context>(), IndianClock())
}
