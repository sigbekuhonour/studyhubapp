package com.honoursigbeku.studyhubapp.data.di

import com.honoursigbeku.studyhubapp.data.repository.InMemoryDaoStore
import com.honoursigbeku.studyhubapp.di.AppContainer
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppContainerTest {

    @Test
    fun appContainerWiresRepositoriesAndAllUseCasesEndToEnd() = runTest {
        val store = InMemoryDaoStore()
        var closed = false
        val container = AppContainer(
            workspaceSettingsDao = store.workspaceSettingsDao,
            folderDao = store.folderDao,
            noteDao = store.noteDao,
            flashcardDao = store.flashcardDao,
            closeAction = { closed = true },
            idGenerator = SequentialIdGenerator("item"),
            clockProvider = FixedClockProvider(),
        )

        assertTrue(container.verifyBootstrapStatus().contains("onboarding=pending"))

        container.completeOnboardingUseCase(
            starterFolderNames = listOf("Biology"),
            themePreference = ThemePreference.DARK,
        ).assertSuccess()

        assertTrue(container.verifyBootstrapStatus().contains("onboarding=onboarded"))

        val physicsFolder = container.createFolderUseCase("Physics", accentKey = "ocean").assertSuccess()
        val renamedPhysics = container.renameFolderUseCase(physicsFolder.id, "Astrophysics").assertSuccess()
        assertEquals("Astrophysics", renamedPhysics.name.value)

        val note = container.createNoteUseCase(
            folderId = renamedPhysics.id,
            title = "Stars",
            content = "Main sequence",
        ).assertSuccess()
        val updatedNote = container.saveNoteUseCase(note.id, "Stars & Galaxies", "Nuclear fusion").assertSuccess()
        val pinnedNote = container.togglePinNoteUseCase(updatedNote.id).assertSuccess()
        assertTrue(pinnedNote.isPinned)

        val card = container.createFlashcardUseCase(note.id, "What powers stars?", "Fusion").assertSuccess()
        val updatedCard = container.updateFlashcardUseCase(card.id, "Core star process?", "Hydrogen fusion").assertSuccess()
        assertEquals("Hydrogen fusion", updatedCard.answer.value)

        container.deleteFolderUseCase(renamedPhysics.id).assertSuccess()
        val restoredToQuickNotes = container.restoreNoteUseCase(note.id).assertSuccess()
        assertEquals(SystemFolderIds.quickNotesFolderId, restoredToQuickNotes.folderId)
        assertEquals(1, container.flashcardRepository.observeFlashcardCount(note.id).first())

        val biologyFolder = container.folderRepository.observeFolderSummaries().first()
            .first { it.folder.name.value == "Biology" }
            .folder
        val movedNote = container.moveNoteToFolderUseCase(note.id, biologyFolder.id).assertSuccess()
        assertEquals(biologyFolder.id, movedNote.folderId)

        container.deleteFlashcardUseCase(updatedCard.id).assertSuccess()
        assertEquals(0, container.flashcardRepository.observeFlashcardCount(note.id).first())

        container.moveNoteToTrashUseCase(note.id).assertSuccess()
        container.deleteNotePermanentlyUseCase(note.id).assertSuccess()

        val secondNote = container.createNoteUseCase(title = "Temp", content = "Trash me").assertSuccess()
        container.moveNoteToTrashUseCase(secondNote.id).assertSuccess()
        container.emptyTrashUseCase().assertSuccess()
        assertEquals(emptyList(), container.noteRepository.observeTrashNotes().first())

        container.close()
        assertTrue(closed)
    }
}
