package com.example.subtrack.di

import androidx.room.Room
import com.example.subtrack.data.datastore.SettingsRepository
import com.example.subtrack.data.local.SubTrackDatabase
import com.example.subtrack.data.reminders.RenewalReminderWorker
import com.example.subtrack.data.reminders.WorkManagerReminderScheduler
import com.example.subtrack.data.repository.SubscriptionRepository
import com.example.subtrack.domain.reminders.ReminderScheduler
import com.example.subtrack.ui.viewmodel.MainViewModel
import com.example.subtrack.ui.viewmodel.SubscriptionFormViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            SubTrackDatabase::class.java,
            "subtrack.db",
        ).build()
    }
    single { get<SubTrackDatabase>().subscriptionDao() }
    single { get<SubTrackDatabase>().categoryDao() }

    single { SettingsRepository(androidContext()) }
    single<ReminderScheduler> { WorkManagerReminderScheduler(androidContext()) }
    single { SubscriptionRepository(get(), get(), get(), get()) }

    workerOf(::RenewalReminderWorker)

    viewModelOf(::MainViewModel)
    viewModelOf(::SubscriptionFormViewModel)
}
