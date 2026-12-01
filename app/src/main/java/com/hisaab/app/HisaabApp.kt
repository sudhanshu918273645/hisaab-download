package com.hisaab.app

import android.app.Application
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import androidx.hilt.work.HiltWorkerFactory
import com.hisaab.app.feature.backup.BackupPrefs
import com.hisaab.app.feature.backup.BackupScheduler
import javax.inject.Inject

/**
 * Application entry point. Hilt builds the object graph from here.
 *
 * WorkManager is initialised by Hilt so due-date reminder workers can inject repositories.
 * V1 has no networking, no analytics and no crash reporter — only local, offline work.
 */
@HiltAndroidApp
class HisaabApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Default-on daily local backup (MASTER 4.6), but respect the owner's OFF switch —
        // otherwise scheduling with KEEP would silently re-enable it on every app start.
        if (BackupPrefs.isEnabled(this)) BackupScheduler.schedule(this)
    }
}
