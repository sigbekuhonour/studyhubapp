package com.honoursigbeku.studyhubapp.presentation

import com.honoursigbeku.studyhubapp.data.repository.InMemoryDaoStore
import com.honoursigbeku.studyhubapp.di.AppContainer
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryUiState
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderNames
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppContainerViewModelFactoriesTest : MainDispatcherTest() {

    private val store = InMemoryDaoStore()
    private val container = AppContainer(
        workspaceSettingsDao = store.workspaceSettingsDao,
        folderDao = store.folderDao,
        noteDao = store.noteDao,
        flashcardDao = store.flashcardDao,
        closeAction = {},
        idGenerator = SequentialIdGenerator("item"),
        clockProvider = FixedClockProvider(),
    )

    @Test
    fun onboardingViewModelOffersDefaultStarterFolders() {
        val names = container.createOnboardingViewModel().uiState.value.starterFolders.map { it.name }
        assertEquals(StarterFolderNames.defaults, names)
    }

    @Test
    fun factoryViewModelsShareTheContainerRepositories() = runTest(testDispatcher) {
        val appEntryViewModel = container.createAppEntryViewModel()
        container.workspaceUseCases.completeOnboarding(listOf("Biology"), ThemePreference.DARK).assertSuccess()
        val note = container.noteUseCases.createNote(title = "Cells", content = "Nucleus").assertSuccess()
        container.flashcardUseCases.createFlashcard(note.id, "Powerhouse?", "Mitochondria").assertSuccess()

        val foldersViewModel = container.createFoldersViewModel()
        val noteListViewModel = container.createNoteListViewModel(SystemFolderIds.quickNotesFolderId)
        val noteEditorViewModel = container.createNoteEditorViewModel(note.id)
        val flashcardsViewModel = container.createFlashcardsViewModel(note.id)
        advanceUntilIdle()

        assertEquals(AppEntryUiState.Ready, appEntryViewModel.uiState.value)
        assertEquals(listOf("Biology"), foldersViewModel.uiState.value.customFolders.map { it.name })
        assertEquals(listOf(note.id), noteListViewModel.uiState.value.notes.map { it.id })
        assertEquals(1, noteEditorViewModel.uiState.value.flashcardCount)
        assertEquals(1, flashcardsViewModel.uiState.value.cardCount)
        assertTrue(container.createNoteListViewModel(SystemFolderIds.trashFolderId).uiState.value.isTrash)
    }
}
