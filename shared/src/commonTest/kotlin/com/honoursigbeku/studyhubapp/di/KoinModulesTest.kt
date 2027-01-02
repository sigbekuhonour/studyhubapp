package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.data.repository.InMemoryDaoStore
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.di.library.usecases.LibraryUseCases
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.di.workspace.usecases.WorkspaceUseCases
import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryUiState
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderNames
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.koin.core.KoinApplication
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KoinModulesTest : MainDispatcherTest() {

    private var koinApp: KoinApplication? = null

    @AfterTest
    fun closeKoin() {
        koinApp?.close()
        koinApp = null
    }

    private fun startTestKoin(): KoinApplication {
        val store = InMemoryDaoStore()
        val testInfrastructureModule = module {
            single { store.workspaceSettingsDao }
            single { store.folderDao }
            single { store.noteDao }
            single { store.flashcardDao }
            single<IdGenerator> { SequentialIdGenerator("item") }
            single<ClockProvider> { FixedClockProvider() }
        }
        return koinApplication {
            modules(listOf(testInfrastructureModule) + featureModules())
        }.also { koinApp = it }
    }

    @Test
    fun koinWiresRepositoriesAndDomainUseCasesEndToEnd() = runTest {
        val koin = startTestKoin().koin
        val workspaceUseCases = koin.get<WorkspaceUseCases>()
        val libraryUseCases = koin.get<LibraryUseCases>()
        val noteUseCases = koin.get<NoteUseCases>()
        val flashcardUseCases = koin.get<FlashcardUseCases>()
        val folderRepository = koin.get<FolderRepository>()
        val noteRepository = koin.get<NoteRepository>()
        val flashcardRepository = koin.get<FlashcardRepository>()

        workspaceUseCases.completeOnboarding(
            starterFolderNames = listOf("Biology"),
            themePreference = ThemePreference.DARK,
        ).assertSuccess()

        val physicsFolder = libraryUseCases.createFolder("Physics", accentKey = "ocean").assertSuccess()
        val renamedPhysics = libraryUseCases.renameFolder(physicsFolder.id, "Astrophysics").assertSuccess()
        assertEquals("Astrophysics", renamedPhysics.name.value)

        val note = noteUseCases.createNote(
            folderId = renamedPhysics.id,
            title = "Stars",
            content = "Main sequence",
        ).assertSuccess()
        val updatedNote = noteUseCases.saveNote(note.id, "Stars & Galaxies", "Nuclear fusion").assertSuccess()
        val pinnedNote = noteUseCases.togglePinNote(updatedNote.id).assertSuccess()
        assertTrue(pinnedNote.isPinned)

        val card = flashcardUseCases.createFlashcard(note.id, "What powers stars?", "Fusion").assertSuccess()
        val updatedCard = flashcardUseCases.updateFlashcard(card.id, "Core star process?", "Hydrogen fusion").assertSuccess()
        assertEquals("Hydrogen fusion", updatedCard.answer.value)

        libraryUseCases.deleteFolder(renamedPhysics.id).assertSuccess()
        val restoredToQuickNotes = noteUseCases.restoreNote(note.id).assertSuccess()
        assertEquals(SystemFolderIds.quickNotesFolderId, restoredToQuickNotes.folderId)
        assertEquals(1, flashcardRepository.observeFlashcardCount(note.id).first())

        val biologyFolder = folderRepository.observeFolderSummaries().first()
            .first { it.folder.name.value == "Biology" }
            .folder
        val movedNote = noteUseCases.moveNoteToFolder(note.id, biologyFolder.id).assertSuccess()
        assertEquals(biologyFolder.id, movedNote.folderId)

        flashcardUseCases.deleteFlashcard(updatedCard.id).assertSuccess()
        assertEquals(0, flashcardRepository.observeFlashcardCount(note.id).first())

        noteUseCases.moveNoteToTrash(note.id).assertSuccess()
        noteUseCases.deleteNotePermanently(note.id).assertSuccess()

        val secondNote = noteUseCases.createNote(title = "Temp", content = "Trash me").assertSuccess()
        noteUseCases.moveNoteToTrash(secondNote.id).assertSuccess()
        noteUseCases.emptyTrash().assertSuccess()
        assertEquals(emptyList(), noteRepository.observeTrashNotes().first())
    }

    @Test
    fun koinResolvesAllViewModelsAndParameterizedDestinations() = runTest(testDispatcher) {
        val koin = startTestKoin().koin
        val workspaceUseCases = koin.get<WorkspaceUseCases>()
        val noteUseCases = koin.get<NoteUseCases>()
        val flashcardUseCases = koin.get<FlashcardUseCases>()

        val onboardingViewModel = koin.get<OnboardingViewModel>()
        assertEquals(StarterFolderNames.defaults, onboardingViewModel.uiState.value.starterFolders.map { it.name })

        val appEntryViewModel = koin.get<AppEntryViewModel>()
        workspaceUseCases.completeOnboarding(listOf("Biology"), ThemePreference.DARK).assertSuccess()
        val note = noteUseCases.createNote(title = "Cells", content = "Nucleus").assertSuccess()
        flashcardUseCases.createFlashcard(note.id, "Powerhouse?", "Mitochondria").assertSuccess()

        val foldersViewModel = koin.get<FoldersViewModel>()
        val noteListViewModel = koin.get<NoteListViewModel> { parametersOf(SystemFolderIds.quickNotesFolderId) }
        val trashListViewModel = koin.get<NoteListViewModel> { parametersOf(SystemFolderIds.trashFolderId) }
        val noteEditorViewModel = koin.get<NoteEditorViewModel> { parametersOf(note.id) }
        val flashcardsViewModel = koin.get<FlashcardsViewModel> { parametersOf(note.id) }
        advanceUntilIdle()

        assertEquals(AppEntryUiState.Ready, appEntryViewModel.uiState.value)
        assertEquals(listOf("Biology"), foldersViewModel.uiState.value.customFolders.map { it.name })
        assertEquals(listOf(note.id), noteListViewModel.uiState.value.notes.map { it.id })
        assertEquals(1, noteEditorViewModel.uiState.value.flashcardCount)
        assertEquals(1, flashcardsViewModel.uiState.value.cardCount)
        assertTrue(trashListViewModel.uiState.value.isTrash)
    }
}
