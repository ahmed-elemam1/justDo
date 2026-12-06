package com.ahmedelemam.justdo.core.data.di

import com.ahmedelemam.justdo.core.data.repository.AppCompatLanguageRepository
import com.ahmedelemam.justdo.core.data.repository.DataStoreUserPreferencesRepository
import com.ahmedelemam.justdo.core.data.repository.FileProfilePhotoRepository
import com.ahmedelemam.justdo.core.data.repository.OfflineProjectRepository
import com.ahmedelemam.justdo.core.data.repository.OfflineTaskRepository
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.data.repository.DataStoreRecentSearchRepository
import com.ahmedelemam.justdo.core.domain.repository.RecentSearchRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    abstract fun bindsTaskRepository(impl: OfflineTaskRepository): TaskRepository

    @Binds
    abstract fun bindsProjectRepository(impl: OfflineProjectRepository): ProjectRepository

    @Binds
    abstract fun bindsUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository,
    ): UserPreferencesRepository

    @Binds
    abstract fun bindsRecentSearchRepository(impl: DataStoreRecentSearchRepository): RecentSearchRepository

    @Binds
    abstract fun bindsProfilePhotoRepository(impl: FileProfilePhotoRepository): ProfilePhotoRepository

    @Binds
    abstract fun bindsAppLanguageRepository(impl: AppCompatLanguageRepository): AppLanguageRepository

    companion object {
        /** Single source of "now" — tests swap in Clock.fixed(...). */
        @Provides
        @Singleton
        fun providesClock(): Clock = Clock.systemDefaultZone()
    }
}