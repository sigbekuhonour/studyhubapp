package com.honoursigbeku.studyhubapp.presentation.notes

import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFolderRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.fixtureInstant
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import com.honoursigbeku.studyhubapp.presentation.updatedAtMilliseconds
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NoteListViewModelTest : MainDispatcherTest() {

    private val biology = customFolder("folder-biology", "Biology")
    private val noteRepository = FakeNoteRepository()
    private val folderRepository = FakeFolderRepository(noteRepository).apply {
        seed(quickNotesFolder(), trashFolder(), biology)
    }
    private val clock = FixedClockProvider()
    private val noteUseCases = NoteUseCases(noteRepository, folderRepository, SequentialIdGenerator("note"), clock)

    private val olderNote = activeNote("note-older", biology.id, title = "Zebra", content = "Stripes")
        .updatedAtMilliseconds(1_000)
    private val newerNote = activeNote("note-newer", biology.id, title = "Amoeba", content = "Single cell")
        .updatedAtMilliseconds(2_000)
    private val otherFolderNote = activeNote("note-other", SystemFolderIds.quickNotesFolderId, title = "Groceries")

    init {
        noteRepository.seed(olderNote, newerNote, otherFolderNote)
    }

    private fun createViewModel(folderId: FolderId = biology.id): NoteListViewModel =
        NoteListViewModel(folderId, folderRepository, noteRepository, noteUseCases)

    private fun NoteListViewModel.noteIds(): List<NoteId> = uiState.value.notes.map { it.id }

    @Test
    fun regularFolderModeShowsFolderNameAndOnlyItsNotes() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals("Biology", state.folderName)
        assertFalse(state.isTrash)
        assertEquals(setOf(olderNote.id, newerNote.id), viewModel.noteIds().toSet())
    }

    @Test
    fun notesAreOrderedByMostRecentlyUpdatedByDefault() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(listOf(newerNote.id, olderNote.id), viewModel.noteIds())
    }

    @Test
    fun pinnedNotesAreListedFirst() = runTest(testDispatcher) {
        noteRepository.seed(olderNote.copy(isPinned = true))
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(listOf(olderNote.id, newerNote.id), viewModel.noteIds())
    }

    @Test
    fun toggleSortOrderSwitchesToTitleAscending() = runTest(testDispatcher) {
        noteRepository.seed(activeNote("note-middle", biology.id, title = "Mitosis").updatedAtMilliseconds(3_000))
        val viewModel = createViewModel()
        viewModel.toggleSortOrder()
        advanceUntilIdle()
        assertEquals(NoteSortOrder.TITLE_ASC, viewModel.uiState.value.sortOrder)
        assertEquals(listOf("Amoeba", "Mitosis", "Zebra"), viewModel.uiState.value.notes.map { it.title })
    }

    @Test
    fun toggleSortOrderTwiceReturnsToUpdatedDescending() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.toggleSortOrder()
        viewModel.toggleSortOrder()
        advanceUntilIdle()
        assertEquals(NoteSortOrder.UPDATED_DESC, viewModel.uiState.value.sortOrder)
        assertEquals(listOf(newerNote.id, olderNote.id), viewModel.noteIds())
    }

    @Test
    fun selectSortOrderAppliesRequestedOrder() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.selectSortOrder(NoteSortOrder.TITLE_ASC)
        advanceUntilIdle()
        assertEquals(listOf(newerNote.id, olderNote.id), viewModel.noteIds())
    }

    @Test
    fun searchQueryFiltersNotesInFolder() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.updateSearchQuery("stripes")
        advanceUntilIdle()
        assertEquals(listOf(olderNote.id), viewModel.noteIds())
        assertEquals("stripes", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun togglePinPinsNote() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.togglePin(olderNote.id)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.notes.first { it.id == olderNote.id }.isPinned)
    }

    @Test
    fun moveToTrashRemovesNoteFromFolderList() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.moveToTrash(olderNote.id)
        advanceUntilIdle()
        assertEquals(listOf(newerNote.id), viewModel.noteIds())
        assertTrue(noteRepository.storedNote(olderNote.id)?.isInTrash == true)
    }

    @Test
    fun trashModeShowsTrashedNotes() = runTest(testDispatcher) {
        noteRepository.seed(olderNote.moveToTrash(SystemFolderIds.trashFolderId, fixtureInstant))
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state.isTrash)
        assertEquals("Trash", state.folderName)
        assertEquals(listOf(olderNote.id), viewModel.noteIds())
    }

    @Test
    fun restoreNoteReturnsItToOriginalFolder() = runTest(testDispatcher) {
        noteRepository.seed(olderNote.moveToTrash(SystemFolderIds.trashFolderId, fixtureInstant))
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        viewModel.restoreNote(olderNote.id)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)
        assertEquals(biology.id, noteRepository.storedNote(olderNote.id)?.folderId)
    }

    @Test
    fun deletePermanentlyRemovesNote() = runTest(testDispatcher) {
        noteRepository.seed(olderNote.moveToTrash(SystemFolderIds.trashFolderId, fixtureInstant))
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        viewModel.deletePermanently(olderNote.id)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)
        assertNull(noteRepository.storedNote(olderNote.id))
    }

    @Test
    fun emptyTrashRemovesAllTrashedNotes() = runTest(testDispatcher) {
        noteRepository.seed(
            olderNote.moveToTrash(SystemFolderIds.trashFolderId, fixtureInstant),
            newerNote.moveToTrash(SystemFolderIds.trashFolderId, fixtureInstant),
        )
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        viewModel.emptyTrash()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)
        assertEquals(listOf(otherFolderNote.id), noteRepository.allNotes.map { it.id })
    }

    @Test
    fun createNoteEmitsPendingNavigationToNewNoteInFolder() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createNote()
        advanceUntilIdle()
        val createdNoteId = viewModel.uiState.value.pendingNavigationNoteId
        assertEquals(NoteId("note-1"), createdNoteId)
        assertEquals(biology.id, noteRepository.storedNote(NoteId("note-1"))?.folderId)
    }

    @Test
    fun duplicateCreateNoteCallsCreateOnlyOneNote() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createNote()
        viewModel.createNote()
        advanceUntilIdle()
        val notesInFolder = noteRepository.allNotes.filter { it.folderId == biology.id }
        assertEquals(3, notesInFolder.size)
        assertFalse(viewModel.uiState.value.isCreatingNote)
    }

    @Test
    fun failedCreateNoteResetsCreatingFlag() = runTest(testDispatcher) {
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        viewModel.createNote()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isCreatingNote)
    }

    @Test
    fun consumePendingNavigationNoteIdClearsEvent() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createNote()
        advanceUntilIdle()
        viewModel.consumePendingNavigationNoteId()
        assertNull(viewModel.uiState.value.pendingNavigationNoteId)
    }

    @Test
    fun createNoteInTrashReportsProtectedError() = runTest(testDispatcher) {
        val viewModel = createViewModel(SystemFolderIds.trashFolderId)
        viewModel.createNote()
        advanceUntilIdle()
        assertEquals(DomainError.RuleViolation.SystemFolderProtected, viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.pendingNavigationNoteId)
    }

    @Test
    fun failedActionReportsStorageError() = runTest(testDispatcher) {
        val storageError = DomainError.StorageError("write failed")
        noteRepository.storageFailureSwitch.failure = storageError
        val viewModel = createViewModel()
        viewModel.togglePin(olderNote.id)
        advanceUntilIdle()
        assertEquals(storageError, viewModel.uiState.value.error)
    }

    @Test
    fun dismissErrorClearsError() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.togglePin(NoteId("missing"))
        advanceUntilIdle()
        viewModel.dismissError()
        assertNull(viewModel.uiState.value.error)
    }
}
