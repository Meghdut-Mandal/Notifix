package com.newton.notifix.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val title: String?,
    val text: String?,
    val timestamp: Long,
    val isBlocked: Boolean,
    val appName: String?,
    val icon: ByteArray?
)
