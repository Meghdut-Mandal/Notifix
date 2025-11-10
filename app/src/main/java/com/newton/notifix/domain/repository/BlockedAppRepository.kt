package com.newton.notifix.domain.repository

import com.newton.notifix.data.local.entity.BlockedAppEntity
import kotlinx.coroutines.flow.Flow

interface BlockedAppRepository {
    fun getAll(): Flow<List<BlockedAppEntity>>
    fun getBlockedApps(): Flow<List<BlockedAppEntity>>
    suspend fun insert(blockedApp: BlockedAppEntity)
    suspend fun update(blockedApp: BlockedAppEntity)
    suspend fun delete(packageName: String)
}

