package com.studytrack.india.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Placeholder module — [com.studytrack.india.core.notification.NotificationHelper]
 * uses constructor injection (@Inject + @Singleton) so no @Provides is needed.
 * Module 14 may add @Provides for channel preferences here.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule
