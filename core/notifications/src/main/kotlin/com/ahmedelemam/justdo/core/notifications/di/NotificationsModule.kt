package com.ahmedelemam.justdo.core.notifications.di

import com.ahmedelemam.justdo.core.domain.reminder.ReminderScheduler
import com.ahmedelemam.justdo.core.notifications.work.WorkManagerReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NotificationsModule {

    @Binds
    abstract fun bindsReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler
}