package com.honoursigbeku.studyhubapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smoke_test")
data class SmokeTestEntity(
    @PrimaryKey val id: String,
    val message: String,
    val createdAtEpochMillis: Long
)
