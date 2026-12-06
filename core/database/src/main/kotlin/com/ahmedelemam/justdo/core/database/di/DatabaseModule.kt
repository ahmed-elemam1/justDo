package com.ahmedelemam.justdo.core.database.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ahmedelemam.justdo.core.database.JustDoDatabase
import com.ahmedelemam.justdo.core.database.dao.ProjectDao
import com.ahmedelemam.justdo.core.database.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): JustDoDatabase =
        Room.databaseBuilder<JustDoDatabase>(context, "justdo.db")
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    fun providesTaskDao(database: JustDoDatabase): TaskDao = database.taskDao()

    @Provides
    fun providesProjectDao(database: JustDoDatabase): ProjectDao = database.projectDao()
}