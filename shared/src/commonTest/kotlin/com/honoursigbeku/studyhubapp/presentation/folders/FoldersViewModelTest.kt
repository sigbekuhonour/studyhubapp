package com.honoursigbeku.studyhubapp.presentation.folders

import com.honoursigbeku.studyhubapp.di.library.usecases.LibraryUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFolderRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeWorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.fixtureInstant
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoldersViewModelTest : MainDispatcherTest() {

    private val biology = customFolder("folder-biology", "Biology", sortOrder = 1)
    private val chemistry = customFolder("folder-chemistry", "Chemistry", sortOrder = 2)
    private val noteRepository = FakeNoteRepository()
    private val folderRepository = FakeFolderRepository(noteRepository).apply {
        seed(quickNotesFolder(), trashFolder(), biology, chemistry)
    }
    private val workspaceRepository = FakeWorkspaceRepository()
    private val libraryUseCases = LibraryUseCases(folderRepository, SequentialIdGenerator("folder"), FixedClockProvider())

    private fun createViewModel(): FoldersViewModel =
        FoldersViewModel(folderRepository, workspaceRepository, libraryUseCases)

    private fun FoldersViewModel.customFolderNames(): List<String> = uiState.value.customFolders.map { it.name }

    @Test
    fun startsLoadingBeforeFoldersArrive() {
        assertTrue(createViewModel().uiState.value.isLoading)
    }

    @Test
    fun separatesQuickAccessSystemFoldersFromCustomFolders() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(
            listOf(SystemFolderIds.quickNotesFolderId, SystemFolderIds.trashFolderId),
            state.quickAccessFolders.map { it.id },
        )
        assertEquals(listOf(biology.id, chemistry.id), state.customFolders.map { it.id })
        assertFalse(state.isLoading)
    }

    @Test
    fun folderItemsPreserveNoteCounts() = runTest(testDispatcher) {
        noteRepository.seed(activeNote("note-1", biology.id), activeNote("note-2", biology.id))
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.customFolders.first { it.id == biology.id }.noteCount)
    }

    @Test
    fun searchQueryFiltersFoldersByNameIgnoringCase() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.updateSearchQuery("BIO")
        advanceUntilIdle()
        assertEquals(listOf("Biology"), viewModel.customFolderNames())
        assertEquals(emptyList(), viewModel.uiState.value.quickAccessFolders)
        assertEquals("BIO", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun clearingSearchQueryShowsAllFoldersAgain() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.updateSearchQuery("bio")
        advanceUntilIdle()
        viewModel.updateSearchQuery("")
        advanceUntilIdle()
        assertEquals(listOf("Biology", "Chemistry"), viewModel.customFolderNames())
    }

    @Test
    fun createFolderWithAccentKeyAddsCustomFolder() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createFolder("Physics", accentKey = "ocean")
        advanceUntilIdle()
        val physics = viewModel.uiState.value.customFolders.last()
        assertEquals("Physics" to "ocean", physics.name to physics.accentKey)
    }

    @Test
    fun createFolderWithoutAccentKeyAddsCustomFolder() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createFolder("Physics")
        advanceUntilIdle()
        val physics = viewModel.uiState.value.customFolders.last()
        assertEquals("Physics" to null, physics.name to physics.accentKey)
    }

    @Test
    fun createFolderWithDuplicateNameReportsError() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createFolder("biology")
        advanceUntilIdle()
        assertEquals(DomainError.ValidationError.DuplicateFolderName, viewModel.uiState.value.error)
    }

    @Test
    fun renameFolderUpdatesCustomFolderName() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.renameFolder(biology.id, "Microbiology")
        advanceUntilIdle()
        assertEquals(listOf("Microbiology", "Chemistry"), viewModel.customFolderNames())
    }

    @Test
    fun renameSystemFolderReportsProtectedError() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.renameFolder(SystemFolderIds.trashFolderId, "Bin")
        advanceUntilIdle()
        assertEquals(DomainError.RuleViolation.SystemFolderProtected, viewModel.uiState.value.error)
    }

    @Test
    fun deleteFolderRemovesItFromCustomFolders() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.deleteFolder(biology.id)
        advanceUntilIdle()
        assertEquals(listOf("Chemistry"), viewModel.customFolderNames())
    }

    @Test
    fun deleteFolderMovesItsNotesToTrash() = runTest(testDispatcher) {
        val note = activeNote("note-1", biology.id).also { noteRepository.seed(it) }
        val viewModel = createViewModel()
        viewModel.deleteFolder(biology.id)
        advanceUntilIdle()
        assertEquals(SystemFolderIds.trashFolderId, noteRepository.storedNote(note.id)?.folderId)
    }

    @Test
    fun themePreferenceDefaultsToSystemWithoutSettings() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(ThemePreference.SYSTEM, viewModel.uiState.value.themePreference)
    }

    @Test
    fun updateThemePreferencePersistsAndReflectsNewTheme() = runTest(testDispatcher) {
        workspaceRepository.completeOnboarding(emptyList(), emptyList(), ThemePreference.LIGHT, fixtureInstant)
        val viewModel = createViewModel()
        viewModel.updateThemePreference(ThemePreference.DARK)
        advanceUntilIdle()
        assertEquals(ThemePreference.DARK, viewModel.uiState.value.themePreference)
    }

    @Test
    fun updateThemePreferenceFailureReportsError() = runTest(testDispatcher) {
        val storageError = DomainError.StorageError("write failed")
        workspaceRepository.storageFailureSwitch.failure = storageError
        val viewModel = createViewModel()
        viewModel.updateThemePreference(ThemePreference.DARK)
        advanceUntilIdle()
        assertEquals(storageError, viewModel.uiState.value.error)
    }

    @Test
    fun dismissErrorClearsError() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.createFolder("   ")
        advanceUntilIdle()
        viewModel.dismissError()
        assertNull(viewModel.uiState.value.error)
    }
}
