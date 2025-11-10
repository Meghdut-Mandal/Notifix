package com.newton.notifix.data.repository

import com.newton.notifix.data.local.dao.FilterDao
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow

class FilterRepositoryImpl(
    private val dao: FilterDao
) : FilterRepository {
    override fun getAll(): Flow<List<FilterEntity>> = dao.getAllFilters()
    override fun getActive(): Flow<List<FilterEntity>> = dao.getActiveFilters()
    override suspend fun insert(filter: FilterEntity) = dao.insertFilter(filter)
    override suspend fun update(filter: FilterEntity) = dao.updateFilter(filter)
    override suspend fun delete(id: Int) = dao.deleteFilter(id)
}

