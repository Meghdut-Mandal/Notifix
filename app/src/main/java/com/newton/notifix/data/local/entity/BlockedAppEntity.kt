package com.newton.notifix.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String?,
    val blockCount: Int,
    val lastBlockedTime: Long
)
