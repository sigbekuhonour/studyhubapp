package com.honoursigbeku.studyhubapp.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "folders",
    indices = [
        Index(value = ["sortOrder"]),
    ],
)
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val folderType: String,
    val accentKey: String?,
    val sortOrder: Int,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
