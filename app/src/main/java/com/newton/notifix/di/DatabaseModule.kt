package com.newton.notifix.di

import android.content.Context
import androidx.room.Room
import com.newton.notifix.data.local.database.AppDatabase
import com.newton.notifix.data.local.dao.BlockedAppDao
import com.newton.notifix.data.local.dao.FilterDao
import com.newton.notifix.data.local.dao.NotificationDao
import com.newton.notifix.data.preferences.PreferencesManager
import com.newton.notifix.data.repository.BlockedAppRepositoryImpl
import com.newton.notifix.data.repository.FilterRepositoryImpl
import com.newton.notifix.data.repository.NotificationRepositoryImpl
import com.newton.notifix.domain.repository.BlockedAppRepository
import com.newton.notifix.domain.repository.FilterRepository
import com.newton.notifix.domain.repository.NotificationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "notifix.db"
        )
            // Week 1: define a clear migration strategy (simple fallback for MVP)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideNotificationDao(appDatabase: AppDatabase) = appDatabase.notificationDao()

    @Provides
    fun provideFilterDao(appDatabase: AppDatabase) = appDatabase.filterDao()

    @Provides
    fun provideBlockedAppDao(appDatabase: AppDatabase) = appDatabase.blockedAppDao()

    // Preferences
    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager =
        PreferencesManager(context)

    // Repositories
    @Provides
    @Singleton
    fun provideNotificationRepository(dao: NotificationDao): NotificationRepository =
        NotificationRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideFilterRepository(dao: FilterDao): FilterRepository =
        FilterRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideBlockedAppRepository(dao: BlockedAppDao): BlockedAppRepository =
        BlockedAppRepositoryImpl(dao)
}
