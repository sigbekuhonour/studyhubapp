package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFolderRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.assertFailure
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.library.DeleteFolderUseCase
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

class NoteUseCasesTest {

    private val clock = FixedClockProvider()
    private val biology = customFolder("folder-biology", "Biology")
    private val chemistry = customFolder("folder-chemistry", "Chemistry", sortOrder = 2)
    private val noteRepository = FakeNoteRepository()
    private val folderRepository = FakeFolderRepository(noteRepository).apply {
        seed(quickNotesFolder(), trashFolder(), biology, chemistry)
    }
    private val existingNote = activeNote("note-1", biology.id).also { noteRepository.seed(it) }
    private val missingNoteId = NoteId("missing")

    private val createNote = CreateNoteUseCase(noteRepository, folderRepository, SequentialIdGenerator("note"), clock)
    private val saveNote = SaveNoteUseCase(noteRepository, clock)
    private val togglePin = TogglePinNoteUseCase(noteRepository, clock)
    private val moveNoteToFolder = MoveNoteToFolderUseCase(noteRepository, folderRepository, clock)
    private val moveNoteToTrash = MoveNoteToTrashUseCase(noteRepository, clock)
    private val restoreNote = RestoreNoteUseCase(noteRepository, folderRepository, clock)
    private val deleteNotePermanently = DeleteNotePermanentlyUseCase(noteRepository)
    private val emptyTrash = EmptyTrashUseCase(noteRepository)
    private val deleteFolder = DeleteFolderUseCase(folderRepository, clock)

    @Test
    fun createNoteDefaultsToQuickNotes() = runTest {
        assertEquals(SystemFolderIds.quickNotesFolderId, createNote().assertSuccess().folderId)
    }

    @Test
    fun createNotePersistsNoteInRequestedFolder() = runTest {
        val note = createNote(biology.id, "Cells", "Mitochondria").assertSuccess()
        assertEquals(note, noteRepository.storedNote(note.id))
    }

    @Test
    fun createNoteRejectsTrashFolder() = runTest {
        createNote(SystemFolderIds.trashFolderId).assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun createNoteRejectsUnknownFolder() = runTest {
        createNote(FolderId("missing")).assertFailure(DomainError.RuleViolation.FolderNotFound)
    }

    @Test
    fun createNotePropagatesStorageFailure() = runTest {
        val storageError = DomainError.StorageError("write failed")
        noteRepository.storageFailureSwitch.failure = storageError
        createNote().assertFailure(storageError)
    }

    @Test
    fun saveNoteUpdatesContentAndTimestamp() = runTest {
        clock.advanceBy(5.minutes)
        val saved = saveNote(existingNote.id, "Cells", "Nucleus").assertSuccess()
        assertEquals(Triple("Cells", "Nucleus", clock.now()), Triple(saved.title, saved.content, saved.updatedAt))
    }

    @Test
    fun saveNotePersistsChanges() = runTest {
        val saved = saveNote(existingNote.id, "Cells", "Nucleus").assertSuccess()
        assertEquals(saved, noteRepository.storedNote(existingNote.id))
    }

    @Test
    fun saveNoteRejectsUnknownNote() = runTest {
        saveNote(missingNoteId, "Cells", "Nucleus").assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun togglePinPersistsPinnedState() = runTest {
        togglePin(existingNote.id).assertSuccess()
        assertEquals(true, noteRepository.storedNote(existingNote.id)?.isPinned)
    }

    @Test
    fun togglePinRejectsUnknownNote() = runTest {
        togglePin(missingNoteId).assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun moveNoteToFolderMovesNote() = runTest {
        moveNoteToFolder(existingNote.id, chemistry.id).assertSuccess()
        assertEquals(chemistry.id, noteRepository.storedNote(existingNote.id)?.folderId)
    }

    @Test
    fun moveNoteToFolderRejectsTrashAsTarget() = runTest {
        moveNoteToFolder(existingNote.id, SystemFolderIds.trashFolderId)
            .assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun moveNoteToFolderRejectsUnknownFolder() = runTest {
        moveNoteToFolder(existingNote.id, FolderId("missing")).assertFailure(DomainError.RuleViolation.FolderNotFound)
    }

    @Test
    fun moveNoteToFolderRejectsUnknownNote() = runTest {
        moveNoteToFolder(missingNoteId, chemistry.id).assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun moveNoteToTrashKeepsIdAndRemembersOriginalFolder() = runTest {
        val trashed = moveNoteToTrash(existingNote.id).assertSuccess()
        assertEquals(
            Triple(existingNote.id, SystemFolderIds.trashFolderId, biology.id),
            Triple(trashed.id, trashed.folderId, trashed.originalFolderId),
        )
    }

    @Test
    fun moveNoteToTrashShowsNoteInTrashList() = runTest {
        moveNoteToTrash(existingNote.id).assertSuccess()
        assertEquals(listOf(existingNote.id), noteRepository.observeTrashNotes().first().map { it.note.id })
    }

    @Test
    fun moveNoteToTrashRejectsUnknownNote() = runTest {
        moveNoteToTrash(missingNoteId).assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun restoreNoteReturnsNoteToOriginalFolder() = runTest {
        moveNoteToTrash(existingNote.id).assertSuccess()
        assertEquals(biology.id, restoreNote(existingNote.id).assertSuccess().folderId)
    }

    @Test
    fun restoreNotePreservesNoteId() = runTest {
        moveNoteToTrash(existingNote.id).assertSuccess()
        assertEquals(existingNote.id, restoreNote(existingNote.id).assertSuccess().id)
    }

    @Test
    fun restoreNoteFallsBackToQuickNotesWhenOriginalFolderWasDeleted() = runTest {
        deleteFolder(biology.id).assertSuccess()
        assertEquals(SystemFolderIds.quickNotesFolderId, restoreNote(existingNote.id).assertSuccess().folderId)
    }

    @Test
    fun restoreNoteClearsTrashState() = runTest {
        moveNoteToTrash(existingNote.id).assertSuccess()
        restoreNote(existingNote.id).assertSuccess()
        assertTrue(noteRepository.observeTrashNotes().first().isEmpty())
    }

    @Test
    fun restoreNoteRejectsUnknownNote() = runTest {
        restoreNote(missingNoteId).assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun deleteNotePermanentlyRemovesNote() = runTest {
        deleteNotePermanently(existingNote.id).assertSuccess()
        assertNull(noteRepository.storedNote(existingNote.id))
    }

    @Test
    fun deleteNotePermanentlyRejectsUnknownNote() = runTest {
        deleteNotePermanently(missingNoteId).assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun emptyTrashRemovesOnlyTrashedNotes() = runTest {
        val keptNote = activeNote("note-2", chemistry.id).also { noteRepository.seed(it) }
        moveNoteToTrash(existingNote.id).assertSuccess()
        emptyTrash().assertSuccess()
        assertEquals(listOf(keptNote.id), noteRepository.allNotes.map { it.id })
    }
}
