package com.honoursigbeku.studyhubapp.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SmokeTestDao {
    @Upsert
    suspend fun upsert(entity: SmokeTestEntity)

    @Query("SELECT * FROM smoke_test WHERE id = :id")
    suspend fun getById(id: String): SmokeTestEntity?

    @Query("SELECT * FROM smoke_test ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<SmokeTestEntity>>
}
