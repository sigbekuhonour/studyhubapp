package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.errorOrNull
import com.honoursigbeku.studyhubapp.domain.common.getOrNull
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class OfflineFolderRepositoryTest {

    private val deletedAt = Instant.fromEpochMilliseconds(1_700_000_500_000L)

    @Test
    fun createAndGetFolderByIdRoundTripsFolder() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineFolderRepository(store.folderDao)
        val biology = customFolder("folder-bio", "Biology")

        assertEquals(DomainResult.Success(Unit), repository.createFolder(biology))
        assertEquals(DomainResult.Success(biology), repository.getFolderById(biology.id))
        assertNull(repository.getFolderById(FolderId("unknown")).getOrNull())
    }

    @Test
    fun getFolderByIdReturnsStorageErrorWhenStoredFolderNameIsCorrupt() = runTest {
        val store = InMemoryDaoStore()
        store.foldersState.update {
            mapOf(
                "corrupt" to FolderEntity(
                    id = "corrupt",
                    name = "   ",
                    folderType = "CUSTOM",
                    accentKey = null,
                    sortOrder = 1,
                    createdAtEpochMillis = 100L,
                    updatedAtEpochMillis = 100L,
                ),
            )
        }
        val repository = OfflineFolderRepository(store.folderDao)

        val result = repository.getFolderById(FolderId("corrupt"))

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun existsByNameChecksCaseInsensitivelyAcrossSystemAndCustomFolders() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineFolderRepository(store.folderDao)
        val biology = customFolder("folder-bio", "Biology")
        repository.createFolder(quickNotesFolder())
        repository.createFolder(trashFolder())
        repository.createFolder(biology)

        val quickNotesLower = requireNotNull(FolderName.create("quick notes").getOrNull())
        val biologyUpper = requireNotNull(FolderName.create("BIOLOGY").getOrNull())

        assertTrue(repository.existsByName(quickNotesLower).getOrNull() == true)
        assertTrue(repository.existsByName(biologyUpper).getOrNull() == true)
        assertFalse(
            repository.existsByName(biologyUpper, excludingFolderId = biology.id).getOrNull() == true,
        )
    }

    @Test
    fun deleteCustomFolderMovesNotesToTrashAndPreservesFlashcards() = runTest {
        val store = InMemoryDaoStore()
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val noteRepository = OfflineNoteRepository(store.noteDao)
        val flashcardRepository = OfflineFlashcardRepository(store.flashcardDao)

        val biology = customFolder("folder-bio", "Biology")
        folderRepository.createFolder(quickNotesFolder())
        folderRepository.createFolder(trashFolder())
        folderRepository.createFolder(biology)

        val note = activeNote("note-1", biology.id, title = "Genetics")
        noteRepository.upsertNote(note)
        val card = flashcard("card-1", note.id, prompt = "DNA?", answer = "Deoxyribonucleic acid")
        flashcardRepository.upsertFlashcard(card)

        val deleteResult = folderRepository.deleteCustomFolderMovingNotesToTrash(
            folderId = biology.id,
            trashFolderId = SystemFolderIds.trashFolderId,
            deletedAt = deletedAt,
        )

        assertEquals(DomainResult.Success(Unit), deleteResult)
        assertNull(folderRepository.getFolderById(biology.id).getOrNull())

        val trashedNote = noteRepository.getNoteById(note.id).getOrNull()
        assertEquals(SystemFolderIds.trashFolderId, trashedNote?.folderId)
        assertEquals(biology.id, trashedNote?.originalFolderId)
        assertEquals(deletedAt, trashedNote?.deletedAt)
        assertEquals(listOf(card), flashcardRepository.observeFlashcardsForNote(note.id).first())

        val trashSummary = folderRepository.observeFolderSummaries().first()
            .first { it.folder.id == SystemFolderIds.trashFolderId }
        assertEquals(1, trashSummary.noteCount)
        assertEquals(1, trashSummary.flashcardCount)
    }

    @Test
    fun folderRepositoryMapsExceptionsAndRethrowsCancellation() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineFolderRepository(store.folderDao)
        val biology = customFolder("folder-bio", "Biology")

        store.failureController.throwableToThrow = IllegalStateException("io failure")
        assertIs<DomainError.StorageError>(repository.createFolder(biology).errorOrNull())

        store.failureController.throwableToThrow = CancellationException("cancelled")
        assertFailsWith<CancellationException> {
            repository.createFolder(biology)
        }
    }
}
