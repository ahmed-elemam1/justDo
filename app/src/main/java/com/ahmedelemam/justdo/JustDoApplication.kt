package com.ahmedelemam.justdo

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.ahmedelemam.justdo.core.domain.usecase.SyncNotificationsUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class JustDoApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var syncNotifications: SyncNotificationsUseCase

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Lets WorkManager construct our @HiltWorker classes with their injected dependencies. */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // Keeps scheduled reminders and the morning summary in step with the data, for as long as the process lives.
        applicationScope.launch { syncNotifications() }
    }
}