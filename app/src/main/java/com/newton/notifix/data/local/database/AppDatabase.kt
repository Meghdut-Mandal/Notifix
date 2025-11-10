package com.newton.notifix.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.newton.notifix.data.local.dao.BlockedAppDao
import com.newton.notifix.data.local.dao.FilterDao
import com.newton.notifix.data.local.dao.NotificationDao
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.data.local.entity.NotificationEntity

@Database(
    entities = [
        NotificationEntity::class,
        FilterEntity::class,
        BlockedAppEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun notificationDao(): NotificationDao
    abstract fun filterDao(): FilterDao
    abstract fun blockedAppDao(): BlockedAppDao
}
