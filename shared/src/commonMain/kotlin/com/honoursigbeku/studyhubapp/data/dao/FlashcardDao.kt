package com.honoursigbeku.studyhubapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards WHERE noteId = :noteId ORDER BY createdAtEpochMillis ASC, id ASC")
    fun observeFlashcardsForNote(noteId: String): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards WHERE noteId = :noteId")
    fun observeFlashcardCount(noteId: String): Flow<Int>

    @Query("SELECT * FROM flashcards WHERE id = :flashcardId LIMIT 1")
    suspend fun getFlashcardById(flashcardId: String): FlashcardEntity?

    @Upsert
    suspend fun upsertFlashcard(flashcard: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :flashcardId")
    suspend fun deleteFlashcard(flashcardId: String)
}
