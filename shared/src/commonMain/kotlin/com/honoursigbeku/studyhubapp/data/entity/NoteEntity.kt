package com.honoursigbeku.studyhubapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index(value = ["folderId"]),
        Index(value = ["deletedAtEpochMillis"]),
    ],
)
data class NoteEntity(
    @PrimaryKey val id: String,
    val folderId: String,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val originalFolderId: String?,
    val deletedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
