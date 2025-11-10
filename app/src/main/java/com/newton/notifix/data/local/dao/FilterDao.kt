package com.newton.notifix.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.newton.notifix.data.local.entity.FilterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FilterDao {

    @Insert
    suspend fun insertFilter(filter: FilterEntity)

    @Update
    suspend fun updateFilter(filter: FilterEntity)

    @Query("DELETE FROM filters WHERE id = :id")
    suspend fun deleteFilter(id: Int)

    @Query("SELECT * FROM filters ORDER BY createdDate DESC")
    fun getAllFilters(): Flow<List<FilterEntity>>

    @Query("SELECT * FROM filters WHERE isEnabled = 1")
    fun getActiveFilters(): Flow<List<FilterEntity>>
}
