package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeFlashcardRepository : FlashcardRepository {
    private val flashcardsById = MutableStateFlow<Map<FlashcardId, Flashcard>>(emptyMap())
    val storageFailureSwitch = StorageFailureSwitch()

    fun seed(vararg flashcards: Flashcard) {
        flashcardsById.update { current -> current + flashcards.associateBy { it.id } }
    }

    fun storedFlashcard(flashcardId: FlashcardId): Flashcard? = flashcardsById.value[flashcardId]

    override fun observeFlashcardsForNote(noteId: NoteId): Flow<List<Flashcard>> =
        flashcardsById.map { flashcards -> flashcards.values.filter { it.noteId == noteId } }

    override fun observeFlashcardCount(noteId: NoteId): Flow<Int> =
        observeFlashcardsForNote(noteId).map { it.size }

    override suspend fun getFlashcardById(flashcardId: FlashcardId): DomainResult<Flashcard?> =
        DomainResult.Success(flashcardsById.value[flashcardId])

    override suspend fun upsertFlashcard(flashcard: Flashcard): DomainResult<Unit> = storageFailureSwitch.runWrite {
        flashcardsById.update { current -> current + (flashcard.id to flashcard) }
    }

    override suspend fun deleteFlashcard(flashcardId: FlashcardId): DomainResult<Unit> = storageFailureSwitch.runWrite {
        flashcardsById.update { current -> current - flashcardId }
    }
}
