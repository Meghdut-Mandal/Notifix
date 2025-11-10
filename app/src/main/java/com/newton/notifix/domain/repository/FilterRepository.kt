package com.newton.notifix.domain.repository

import com.newton.notifix.data.local.entity.FilterEntity
import kotlinx.coroutines.flow.Flow

interface FilterRepository {
    fun getAll(): Flow<List<FilterEntity>>
    fun getActive(): Flow<List<FilterEntity>>
    suspend fun insert(filter: FilterEntity)
    suspend fun update(filter: FilterEntity)
    suspend fun delete(id: Int)
}

