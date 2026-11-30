package com.example.subtrack

import android.app.Application
import com.example.subtrack.data.reminders.NotificationHelper
import com.example.subtrack.data.repository.SubscriptionRepository
import com.example.subtrack.di.appModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class SubTrackApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SubTrackApplication)
            workManagerFactory()
            modules(appModule)
        }
        NotificationHelper.ensureChannel(this)
        val repository: SubscriptionRepository by inject()
        appScope.launch {
            repository.ensureBuiltInCategories()
        }
    }
}
