package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import kotlinx.coroutines.flow.Flow

interface FlashcardRepository {
    fun observeFlashcardsForNote(noteId: NoteId): Flow<List<Flashcard>>

    fun observeFlashcardCount(noteId: NoteId): Flow<Int>

    suspend fun getFlashcardById(flashcardId: FlashcardId): DomainResult<Flashcard?>

    suspend fun upsertFlashcard(flashcard: Flashcard): DomainResult<Unit>

    suspend fun deleteFlashcard(flashcardId: FlashcardId): DomainResult<Unit>
}
