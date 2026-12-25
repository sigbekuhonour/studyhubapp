package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.errorOrNull
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class OfflineFlashcardRepositoryTest {

    @Test
    fun upsertObserveAndDeleteFlashcardUpdatesCounts() = runTest {
        val store = InMemoryDaoStore()
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val noteRepository = OfflineNoteRepository(store.noteDao)
        val flashcardRepository = OfflineFlashcardRepository(store.flashcardDao)

        folderRepository.createFolder(quickNotesFolder())
        val note = activeNote("note-1", SystemFolderIds.quickNotesFolderId)
        noteRepository.upsertNote(note)

        val firstCard = flashcard("card-1", note.id, prompt = "Q1", answer = "A1")
        val secondCard = flashcard("card-2", note.id, prompt = "Q2", answer = "A2")

        assertEquals(DomainResult.Success(Unit), flashcardRepository.upsertFlashcard(firstCard))
        assertEquals(DomainResult.Success(Unit), flashcardRepository.upsertFlashcard(secondCard))
        assertEquals(2, flashcardRepository.observeFlashcardCount(note.id).first())
        assertEquals(DomainResult.Success(firstCard), flashcardRepository.getFlashcardById(firstCard.id))

        assertEquals(DomainResult.Success(Unit), flashcardRepository.deleteFlashcard(firstCard.id))
        assertEquals(listOf(secondCard), flashcardRepository.observeFlashcardsForNote(note.id).first())
        assertEquals(1, flashcardRepository.observeFlashcardCount(note.id).first())
    }

    @Test
    fun getFlashcardByIdMapsCorruptBlankPromptToStorageError() = runTest {
        val store = InMemoryDaoStore()
        store.flashcardsState.update {
            mapOf(
                "corrupt" to FlashcardEntity(
                    id = "corrupt",
                    noteId = "note-1",
                    prompt = "   ",
                    answer = "Answer",
                    createdAtEpochMillis = 100L,
                    updatedAtEpochMillis = 100L,
                ),
            )
        }
        val repository = OfflineFlashcardRepository(store.flashcardDao)

        val result = repository.getFlashcardById(FlashcardId("corrupt"))

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun flashcardRepositoryMapsExceptionsAndRethrowsCancellation() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineFlashcardRepository(store.flashcardDao)

        store.failureController.throwableToThrow = IllegalStateException("corrupt page")
        assertIs<DomainError.StorageError>(repository.deleteFlashcard(FlashcardId("card-1")).errorOrNull())

        store.failureController.throwableToThrow = CancellationException("cancelled")
        assertFailsWith<CancellationException> {
            repository.deleteFlashcard(FlashcardId("card-1"))
        }
    }
}
