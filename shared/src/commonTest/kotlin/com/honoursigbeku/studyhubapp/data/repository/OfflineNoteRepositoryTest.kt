package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.errorOrNull
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.time.Instant

class OfflineNoteRepositoryTest {

    private val firstTimestamp = Instant.fromEpochMilliseconds(1_700_000_100_000L)
    private val secondTimestamp = Instant.fromEpochMilliseconds(1_700_000_200_000L)
    private val thirdTimestamp = Instant.fromEpochMilliseconds(1_700_000_300_000L)

    @Test
    fun observeNotesInFolderSortsPinnedFirstAndExcludesTrashedNotes() = runTest {
        val store = InMemoryDaoStore()
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val noteRepository = OfflineNoteRepository(store.noteDao)
        val flashcardRepository = OfflineFlashcardRepository(store.flashcardDao)
        val biology = customFolder("folder-bio", "Biology")
        folderRepository.createFolder(quickNotesFolder())
        folderRepository.createFolder(trashFolder())
        folderRepository.createFolder(biology)

        val unpinnedRecent = activeNote("note-recent", biology.id, title = "Zebra").copy(updatedAt = thirdTimestamp)
        val pinnedOlder = activeNote("note-pinned", biology.id, title = "Beta").copy(isPinned = true, updatedAt = firstTimestamp)
        val unpinnedOlder = activeNote("note-older", biology.id, title = "Alpha").copy(updatedAt = secondTimestamp)
        val trashed = activeNote("note-trashed", biology.id, title = "Trashed")
            .moveToTrash(SystemFolderIds.trashFolderId, thirdTimestamp)

        noteRepository.upsertNote(unpinnedRecent)
        noteRepository.upsertNote(pinnedOlder)
        noteRepository.upsertNote(unpinnedOlder)
        noteRepository.upsertNote(trashed)
        flashcardRepository.upsertFlashcard(flashcard("card-1", pinnedOlder.id))
        flashcardRepository.upsertFlashcard(flashcard("card-2", pinnedOlder.id))

        val byUpdated = noteRepository.observeNotesInFolder(
            folderId = biology.id,
            sortOrder = NoteSortOrder.UPDATED_DESC,
        ).first()
        assertEquals(listOf("note-pinned", "note-recent", "note-older"), byUpdated.map { it.note.id.value })
        assertEquals(2, byUpdated.first().flashcardCount)

        val byTitle = noteRepository.observeNotesInFolder(
            folderId = biology.id,
            sortOrder = NoteSortOrder.TITLE_ASC,
        ).first()
        assertEquals(listOf("note-pinned", "note-older", "note-recent"), byTitle.map { it.note.id.value })
    }

    @Test
    fun observeNotesInFolderSearchesCaseInsensitivelyAndEscapesWildcards() = runTest {
        val store = InMemoryDaoStore()
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val noteRepository = OfflineNoteRepository(store.noteDao)
        folderRepository.createFolder(quickNotesFolder())

        val percentNote = activeNote(
            id = "note-percent",
            folderId = SystemFolderIds.quickNotesFolderId,
            title = "100% Mastery",
            content = "Study plan",
        )
        val otherNote = activeNote(
            id = "note-other",
            folderId = SystemFolderIds.quickNotesFolderId,
            title = "1000 Mastery",
            content = "Mitochondria powerhouse",
        )
        noteRepository.upsertNote(percentNote)
        noteRepository.upsertNote(otherNote)

        val wildcardEscapedMatches = noteRepository.observeNotesInFolder(
            folderId = SystemFolderIds.quickNotesFolderId,
            searchQuery = "100%",
        ).first()
        assertEquals(listOf("note-percent"), wildcardEscapedMatches.map { it.note.id.value })

        val caseInsensitiveContentMatches = noteRepository.observeNotesInFolder(
            folderId = SystemFolderIds.quickNotesFolderId,
            searchQuery = "MITOCHONDRIA",
        ).first()
        assertEquals(listOf("note-other"), caseInsensitiveContentMatches.map { it.note.id.value })
    }

    @Test
    fun deleteNotePermanentlyAndEmptyTrashCascadeFlashcards() = runTest {
        val store = InMemoryDaoStore()
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val noteRepository = OfflineNoteRepository(store.noteDao)
        val flashcardRepository = OfflineFlashcardRepository(store.flashcardDao)
        folderRepository.createFolder(quickNotesFolder())
        folderRepository.createFolder(trashFolder())

        val active = activeNote("note-active", SystemFolderIds.quickNotesFolderId, title = "Keep")
        val trashedOne = activeNote("note-trash-1", SystemFolderIds.quickNotesFolderId)
            .moveToTrash(SystemFolderIds.trashFolderId, secondTimestamp)
        val trashedTwo = activeNote("note-trash-2", SystemFolderIds.quickNotesFolderId)
            .moveToTrash(SystemFolderIds.trashFolderId, thirdTimestamp)

        noteRepository.upsertNote(active)
        noteRepository.upsertNote(trashedOne)
        noteRepository.upsertNote(trashedTwo)
        flashcardRepository.upsertFlashcard(flashcard("card-active", active.id))
        flashcardRepository.upsertFlashcard(flashcard("card-trash-1", trashedOne.id))
        flashcardRepository.upsertFlashcard(flashcard("card-trash-2", trashedTwo.id))

        assertEquals(DomainResult.Success(Unit), noteRepository.deleteNotePermanently(trashedOne.id))
        assertEquals(0, flashcardRepository.observeFlashcardCount(trashedOne.id).first())

        assertEquals(DomainResult.Success(Unit), noteRepository.emptyTrash(SystemFolderIds.trashFolderId))
        assertEquals(emptyList(), noteRepository.observeTrashNotes().first())
        assertEquals(0, flashcardRepository.observeFlashcardCount(trashedTwo.id).first())
        assertEquals(1, flashcardRepository.observeFlashcardCount(active.id).first())
    }

    @Test
    fun noteRepositoryMapsExceptionsAndRethrowsCancellation() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineNoteRepository(store.noteDao)

        store.failureController.throwableToThrow = IllegalStateException("sqlite locked")
        assertIs<DomainError.StorageError>(repository.getNoteById(NoteId("note-1")).errorOrNull())

        store.failureController.throwableToThrow = CancellationException("cancelled")
        assertFailsWith<CancellationException> {
            repository.getNoteById(NoteId("note-1"))
        }
    }
}
