package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Instant

class NoteTest {

    private val biologyFolderId = FolderId("folder-biology")
    private val chemistryFolderId = FolderId("folder-chemistry")
    private val laterInstant = Instant.fromEpochMilliseconds(900_000)
    private val restoreInstant = Instant.fromEpochMilliseconds(950_000)
    private val note = activeNote("note-1", biologyFolderId)
    private val trashedNote = note.moveToTrash(SystemFolderIds.trashFolderId, laterInstant)

    @Test
    fun newNoteIsNotInTrash() {
        assertFalse(note.isInTrash)
    }

    @Test
    fun newNoteIsNotPinned() {
        assertFalse(note.isPinned)
    }

    @Test
    fun moveToTrashMarksNoteAsInTrash() {
        assertTrue(trashedNote.isInTrash)
    }

    @Test
    fun moveToTrashPlacesNoteInTrashFolder() {
        assertEquals(SystemFolderIds.trashFolderId, trashedNote.folderId)
    }

    @Test
    fun moveToTrashPreservesNoteId() {
        assertEquals(note.id, trashedNote.id)
    }

    @Test
    fun moveToTrashRemembersOriginalFolder() {
        assertEquals(biologyFolderId, trashedNote.originalFolderId)
    }

    @Test
    fun moveToTrashRecordsDeletionTime() {
        assertEquals(laterInstant, trashedNote.deletedAt)
    }

    @Test
    fun moveToTrashTwiceKeepsOriginalFolder() {
        assertSame(trashedNote, trashedNote.moveToTrash(SystemFolderIds.trashFolderId, restoreInstant))
    }

    @Test
    fun restoreReturnsNoteToOriginalFolderWhenItExists() {
        val restored = trashedNote.restore(SystemFolderIds.quickNotesFolderId, restoreInstant, originalFolderExists = true)
        assertEquals(biologyFolderId, restored.folderId)
    }

    @Test
    fun restoreFallsBackWhenOriginalFolderIsGone() {
        val restored = trashedNote.restore(SystemFolderIds.quickNotesFolderId, restoreInstant, originalFolderExists = false)
        assertEquals(SystemFolderIds.quickNotesFolderId, restored.folderId)
    }

    @Test
    fun restorePreservesNoteId() {
        val restored = trashedNote.restore(SystemFolderIds.quickNotesFolderId, restoreInstant, originalFolderExists = true)
        assertEquals(note.id, restored.id)
    }

    @Test
    fun restoreClearsTrashState() {
        val restored = trashedNote.restore(SystemFolderIds.quickNotesFolderId, restoreInstant, originalFolderExists = true)
        assertEquals(Triple(false, null, null), Triple(restored.isInTrash, restored.originalFolderId, restored.deletedAt))
    }

    @Test
    fun restoreOfActiveNoteChangesNothing() {
        assertSame(note, note.restore(SystemFolderIds.quickNotesFolderId, restoreInstant, originalFolderExists = false))
    }

    @Test
    fun togglePinPinsUnpinnedNote() {
        assertTrue(note.togglePin(laterInstant).isPinned)
    }

    @Test
    fun togglePinTwiceUnpinsNote() {
        assertFalse(note.togglePin(laterInstant).togglePin(restoreInstant).isPinned)
    }

    @Test
    fun togglePinUpdatesTimestamp() {
        assertEquals(laterInstant, note.togglePin(laterInstant).updatedAt)
    }

    @Test
    fun moveToFolderChangesFolder() {
        assertEquals(chemistryFolderId, note.moveToFolder(chemistryFolderId, laterInstant).folderId)
    }

    @Test
    fun moveToFolderTakesNoteOutOfTrash() {
        val moved = trashedNote.moveToFolder(chemistryFolderId, restoreInstant)
        assertEquals(Triple(false, null, chemistryFolderId), Triple(moved.isInTrash, moved.originalFolderId, moved.folderId))
    }

    @Test
    fun updateContentReplacesTitleAndContent() {
        val updated = note.updateContent("New title", "New content", laterInstant)
        assertEquals("New title" to "New content", updated.title to updated.content)
    }

    @Test
    fun updateContentKeepsCreationTimeAndBumpsUpdateTime() {
        val updated = note.updateContent("New title", "New content", laterInstant)
        assertEquals(note.createdAt to laterInstant, updated.createdAt to updated.updatedAt)
    }

    @Test
    fun newNoteHasNoOriginalFolder() {
        assertNull(note.originalFolderId)
    }
}
