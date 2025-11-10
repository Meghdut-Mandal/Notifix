package com.newton.notifix.domain.usecase

import com.newton.notifix.domain.model.Statistics
import com.newton.notifix.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetStatisticsUseCase(
    private val notificationRepository: NotificationRepository
) {
    operator fun invoke(): Flow<Statistics> =
        notificationRepository.getBlockedCount().map { count -> Statistics(blockedCount = count) }
}

