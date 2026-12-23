package com.honoursigbeku.studyhubapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["noteId"]),
    ],
)
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val noteId: String,
    val prompt: String,
    val answer: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
