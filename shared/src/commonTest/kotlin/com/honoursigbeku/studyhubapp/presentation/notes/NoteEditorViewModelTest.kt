package com.honoursigbeku.studyhubapp.presentation.notes

import androidx.lifecycle.ViewModelStore
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFlashcardRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFolderRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.GatedNoteRepository
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NoteEditorViewModelTest : MainDispatcherTest() {

    private val biology = customFolder("folder-biology", "Biology", sortOrder = 1)
    private val chemistry = customFolder("folder-chemistry", "Chemistry", sortOrder = 2)
    private val fakeNoteRepository = FakeNoteRepository()
    private val noteRepository = GatedNoteRepository(fakeNoteRepository)
    private val folderRepository = FakeFolderRepository(fakeNoteRepository).apply {
        seed(quickNotesFolder(), trashFolder(), biology, chemistry)
    }
    private val flashcardRepository = FakeFlashcardRepository()
    private val clock = FixedClockProvider()
    private val noteUseCases = NoteUseCases(noteRepository, folderRepository, SequentialIdGenerator("note"), clock)
    private val flashcardUseCases =
        FlashcardUseCases(flashcardRepository, noteRepository, SequentialIdGenerator("card"), clock)
    private val storedNote = activeNote("note-1", biology.id, title = "Cells", content = "Mitochondria")
        .also { fakeNoteRepository.seed(it) }

    private fun createViewModel(noteId: NoteId = storedNote.id): NoteEditorViewModel =
        NoteEditorViewModel(noteId, noteRepository, folderRepository, flashcardRepository, noteUseCases, flashcardUseCases)

    private fun TestScope.loadedViewModel(): NoteEditorViewModel = createViewModel().also { advanceUntilIdle() }

    private fun storedContent(): String? = fakeNoteRepository.storedNote(storedNote.id)?.content

    @Test
    fun initialLoadShowsStoredDraftAndMetadata() = runTest(testDispatcher) {
        val state = loadedViewModel().uiState.value
        assertEquals("Cells" to "Mitochondria", state.title to state.content)
        assertEquals(biology.id, state.folderId)
        assertFalse(state.isLoading)
        assertEquals(SaveStatus.IDLE, state.saveStatus)
    }

    @Test
    fun missingNoteIsFlagged() = runTest(testDispatcher) {
        val viewModel = createViewModel(NoteId("missing"))
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isNoteMissing)
    }

    @Test
    fun editDoesNotSaveBeforeDebounceDelay() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        advanceTimeBy(499)
        runCurrent()
        assertEquals("Mitochondria", storedContent())
    }

    @Test
    fun editAutoSavesAfterDebounceDelay() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        advanceTimeBy(501)
        runCurrent()
        assertEquals("Nucleus", storedContent())
    }

    @Test
    fun continuedTypingRestartsDebounceDelay() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nuc")
        advanceTimeBy(300)
        viewModel.updateContent("Nucleus")
        advanceTimeBy(300)
        runCurrent()
        assertEquals("Mitochondria", storedContent())
        advanceTimeBy(201)
        runCurrent()
        assertEquals("Nucleus", storedContent())
    }

    @Test
    fun editingTitleAutoSavesTitle() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateTitle("Cell Biology")
        advanceUntilIdle()
        assertEquals("Cell Biology", fakeNoteRepository.storedNote(storedNote.id)?.title)
    }

    @Test
    fun flushPendingSaveSavesImmediatelyWithoutWaitingForDebounce() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        viewModel.flushPendingSave()
        runCurrent()
        assertEquals("Nucleus", storedContent())
    }

    @Test
    fun editMarksUnsavedChangesWithIdleStatus() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        val state = viewModel.uiState.value
        assertTrue(state.hasUnsavedChanges)
        assertEquals(SaveStatus.IDLE, state.saveStatus)
    }

    @Test
    fun saveStatusIsSavingWhileWriteIsInFlight() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        noteRepository.writeGate = CompletableDeferred()
        viewModel.updateContent("Nucleus")
        advanceTimeBy(501)
        runCurrent()
        assertEquals(SaveStatus.SAVING, viewModel.uiState.value.saveStatus)
    }

    @Test
    fun saveStatusBecomesSavedAfterWriteCompletes() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        val writeGate = CompletableDeferred<Unit>().also { noteRepository.writeGate = it }
        viewModel.updateContent("Nucleus")
        advanceTimeBy(501)
        runCurrent()
        writeGate.complete(Unit)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(SaveStatus.SAVED, state.saveStatus)
        assertFalse(state.hasUnsavedChanges)
    }

    @Test
    fun failedSaveSetsErrorStatusAndReportsError() = runTest(testDispatcher) {
        val storageError = DomainError.StorageError("write failed")
        val viewModel = loadedViewModel()
        fakeNoteRepository.storageFailureSwitch.failure = storageError
        viewModel.updateContent("Nucleus")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(SaveStatus.ERROR, state.saveStatus)
        assertEquals(storageError, state.error)
    }

    @Test
    fun storedNoteUpdatesDoNotOverwriteActiveEdits() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateTitle("My title")
        viewModel.updateContent("My draft")
        fakeNoteRepository.seed(storedNote.copy(title = "Other title", content = "Other content", isPinned = true))
        runCurrent()
        val state = viewModel.uiState.value
        assertEquals("My title" to "My draft", state.title to state.content)
        assertTrue(state.isPinned)
    }

    @Test
    fun ownSaveEmissionDoesNotOverwriteNewerTyping() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        val writeGate = CompletableDeferred<Unit>().also { noteRepository.writeGate = it }
        viewModel.updateContent("Nucleus")
        advanceTimeBy(501)
        runCurrent()
        viewModel.updateContent("Nucleus and ribosomes")
        writeGate.complete(Unit)
        runCurrent()
        assertEquals("Nucleus and ribosomes", viewModel.uiState.value.content)
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)
    }

    @Test
    fun wordAndCharacterCountsAreDerivedFromContent() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("  Cells divide\n\nrapidly  ")
        val state = viewModel.uiState.value
        assertEquals(3, state.wordCount)
        assertEquals(25, state.characterCount)
    }

    @Test
    fun emptyContentHasZeroWords() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("   ")
        assertEquals(0, viewModel.uiState.value.wordCount)
    }

    @Test
    fun togglePinPinsNote() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.togglePin()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isPinned)
    }

    @Test
    fun togglePinSavesPendingEditsBeforePinning() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        viewModel.togglePin()
        runCurrent()
        val stored = fakeNoteRepository.storedNote(storedNote.id)
        assertEquals(true to "Nucleus", stored?.isPinned to stored?.content)
        assertTrue(viewModel.uiState.value.isPinned)
    }

    @Test
    fun togglePinWhileSaveInFlightPreservesDraftAndPinsNote() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        val writeGate = CompletableDeferred<Unit>().also { noteRepository.writeGate = it }
        viewModel.updateContent("Nucleus")
        advanceTimeBy(501)
        runCurrent()
        viewModel.togglePin()
        runCurrent()
        assertFalse(viewModel.uiState.value.isPinned)
        writeGate.complete(Unit)
        advanceUntilIdle()
        val stored = fakeNoteRepository.storedNote(storedNote.id)
        assertEquals(true to "Nucleus", stored?.isPinned to stored?.content)
        assertTrue(viewModel.uiState.value.isPinned)
    }

    @Test
    fun clearingViewModelFlushesPendingDraft() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        val store = ViewModelStore()
        store.put("editor", viewModel)
        viewModel.updateContent("Nucleus")
        store.clear()
        runCurrent()
        assertEquals("Nucleus", storedContent())
    }

    @Test
    fun moveToFolderSavesPendingEditsAndMovesNote() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        viewModel.moveToFolder(chemistry.id)
        runCurrent()
        val moved = fakeNoteRepository.storedNote(storedNote.id)
        assertEquals(chemistry.id to "Nucleus", moved?.folderId to moved?.content)
        assertEquals(chemistry.id, viewModel.uiState.value.folderId)
    }

    @Test
    fun moveToFolderRejectsTrash() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.moveToFolder(SystemFolderIds.trashFolderId)
        advanceUntilIdle()
        assertEquals(DomainError.RuleViolation.SystemFolderProtected, viewModel.uiState.value.error)
    }

    @Test
    fun moveToTrashSavesPendingEditsAndClosesEditor() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.updateContent("Nucleus")
        viewModel.moveToTrash()
        advanceUntilIdle()
        val trashed = fakeNoteRepository.storedNote(storedNote.id)
        assertEquals(true to "Nucleus", trashed?.isInTrash to trashed?.content)
        assertTrue(viewModel.uiState.value.shouldCloseEditor)
    }

    @Test
    fun moveToTrashKeepsEditorOpenWhenPendingSaveFails() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        fakeNoteRepository.storageFailureSwitch.failure = DomainError.StorageError("write failed")
        viewModel.updateContent("Nucleus")
        viewModel.moveToTrash()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.shouldCloseEditor)
        assertFalse(fakeNoteRepository.storedNote(storedNote.id)?.isInTrash == true)
    }

    @Test
    fun availableFoldersExcludeTrash() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        assertEquals(
            listOf(SystemFolderIds.quickNotesFolderId, biology.id, chemistry.id),
            viewModel.uiState.value.availableFolders.map { it.id },
        )
    }

    @Test
    fun flashcardCountUpdatesLive() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        flashcardRepository.seed(flashcard("card-a", storedNote.id), flashcard("card-b", storedNote.id))
        runCurrent()
        assertEquals(2, viewModel.uiState.value.flashcardCount)
    }

    @Test
    fun quickAddFlashcardCreatesCardForNote() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.quickAddFlashcard("Powerhouse?", "Mitochondria")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.flashcardCount)
    }

    @Test
    fun quickAddFlashcardWithBlankPromptReportsError() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.quickAddFlashcard(" ", "Mitochondria")
        advanceUntilIdle()
        assertEquals(DomainError.ValidationError.BlankCardPrompt, viewModel.uiState.value.error)
    }

    @Test
    fun dismissErrorClearsError() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.quickAddFlashcard(" ", " ")
        advanceUntilIdle()
        viewModel.dismissError()
        assertEquals(null, viewModel.uiState.value.error)
    }
}
