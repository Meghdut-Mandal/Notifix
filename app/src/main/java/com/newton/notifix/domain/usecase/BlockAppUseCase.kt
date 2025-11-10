package com.newton.notifix.domain.usecase

import com.newton.notifix.data.local.entity.BlockedAppEntity
import com.newton.notifix.domain.repository.BlockedAppRepository

class BlockAppUseCase(
    private val repository: BlockedAppRepository
) {
    suspend operator fun invoke(blockedApp: BlockedAppEntity) {
        repository.insert(blockedApp)
    }
}

