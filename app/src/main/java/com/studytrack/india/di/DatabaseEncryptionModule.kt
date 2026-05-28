package com.studytrack.india.di

import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.studytrack.india.data.local.security.SqlCipherFactoryProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseEncryptionModule {

    @Provides
    @Singleton
    fun provideSupportFactory(
        provider: SqlCipherFactoryProvider
    ): SupportSQLiteOpenHelper.Factory = provider.create()
}
