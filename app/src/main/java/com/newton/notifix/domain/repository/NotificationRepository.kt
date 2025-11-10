package com.newton.notifix.domain.repository

import com.newton.notifix.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getAll(): Flow<List<NotificationEntity>>
    fun getByDateRange(start: Long, end: Long): Flow<List<NotificationEntity>>
    fun getBlockedCount(): Flow<Int>
    suspend fun insert(notification: NotificationEntity)
    suspend fun deleteAll()
    suspend fun deleteById(id: Int)
}
