package com.newton.notifix.domain.usecase

import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.domain.repository.FilterRepository

class AddFilterUseCase(
    private val repository: FilterRepository
) {
    suspend operator fun invoke(filter: FilterEntity) {
        repository.insert(filter)
    }
}

