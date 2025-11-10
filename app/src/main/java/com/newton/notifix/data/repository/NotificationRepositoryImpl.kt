package com.newton.notifix.data.repository

import com.newton.notifix.data.local.dao.NotificationDao
import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow

class NotificationRepositoryImpl(
    private val dao: NotificationDao
) : NotificationRepository {
    override fun getAll(): Flow<List<NotificationEntity>> = dao.getAllNotifications()
    override fun getByDateRange(start: Long, end: Long): Flow<List<NotificationEntity>> = dao.getByDateRange(start, end)
    override fun getBlockedCount(): Flow<Int> = dao.getBlockedCount()
    override suspend fun insert(notification: NotificationEntity) = dao.insertNotification(notification)
    override suspend fun deleteAll() = dao.deleteAllNotifications()
    override suspend fun deleteById(id: Int) = dao.deleteById(id)
}
