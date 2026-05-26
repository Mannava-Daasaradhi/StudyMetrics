package com.studytrack.india.core.util

import javax.inject.Qualifier

/**
 * Marker for the singleton, application-lifetime CoroutineScope provided by
 * AppCoroutineModule. Used by BroadcastReceivers (which die after onReceive)
 * to launch work that must outlive them.
 *
 * Why: BroadcastReceiver.onReceive() returns immediately; any suspend work
 * launched from a viewModelScope or repository scope would be cancelled.
 * @ApplicationScope is bound to a SupervisorJob + Dispatchers.Default so a
 * failure in one trigger handler does not kill subsequent ones.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
