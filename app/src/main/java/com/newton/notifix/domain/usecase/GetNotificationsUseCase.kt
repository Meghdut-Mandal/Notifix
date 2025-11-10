package com.newton.notifix.domain.usecase

import com.newton.notifix.data.local.entity.NotificationEntity
import com.newton.notifix.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow

class GetNotificationsUseCase(
    private val repository: NotificationRepository
) {
    operator fun invoke(): Flow<List<NotificationEntity>> = repository.getAll()
}

