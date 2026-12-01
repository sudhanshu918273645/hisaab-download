package com.hisaab.app.feature.backup

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

/**
 * The single Json instance for backup files. Owned here (not in `di/`) so no other feature's
 * DI file is touched. If the owner also adds a Json provider, delete this module rather
 * than binding Json twice.
 */
@Module
@InstallIn(SingletonComponent::class)
object BackupSerializationModule {

    @Provides
    @Singleton
    fun provideBackupJson(): Json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true // a v2 app can still read a v1 file with an extra field
    }
}
