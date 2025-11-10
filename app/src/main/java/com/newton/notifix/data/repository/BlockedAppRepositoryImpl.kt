package com.newton.notifix.data.repository

import com.newton.notifix.data.local.dao.BlockedAppDao
import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.domain.repository.BlockedAppRepository
import kotlinx.coroutines.flow.Flow

class BlockedAppRepositoryImpl(
    private val dao: BlockedAppDao
) : BlockedAppRepository {
    override fun getAll(): Flow<List<BlockedAppEntity>> = dao.getAllBlockedApps()
    override fun getBlockedApps(): Flow<List<BlockedAppEntity>> = dao.getBlockedApps()
    override suspend fun insert(blockedApp: BlockedAppEntity) = dao.insertBlockedApp(blockedApp)
    override suspend fun update(blockedApp: BlockedAppEntity) = dao.updateBlockedApp(blockedApp)
    override suspend fun delete(packageName: String) = dao.deleteBlockedApp(packageName)
}

