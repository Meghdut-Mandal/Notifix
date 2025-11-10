package com.newton.notifix.di

import android.content.Context
import androidx.room.Room
import com.newton.notifix.data.local.database.AppDatabase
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
}
