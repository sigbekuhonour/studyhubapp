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
    fun appContainerWiresRepositoriesAndDomainScopedUseCaseContainersEndToEnd() = runTest {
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

        container.workspaceUseCases.completeOnboarding(
            starterFolderNames = listOf("Biology"),
            themePreference = ThemePreference.DARK,
        ).assertSuccess()

        assertTrue(container.verifyBootstrapStatus().contains("onboarding=onboarded"))

        val physicsFolder = container.libraryUseCases.createFolder("Physics", accentKey = "ocean").assertSuccess()
        val renamedPhysics = container.libraryUseCases.renameFolder(physicsFolder.id, "Astrophysics").assertSuccess()
        assertEquals("Astrophysics", renamedPhysics.name.value)

        val note = container.noteUseCases.createNote(
            folderId = renamedPhysics.id,
            title = "Stars",
            content = "Main sequence",
        ).assertSuccess()
        val updatedNote = container.noteUseCases.saveNote(note.id, "Stars & Galaxies", "Nuclear fusion").assertSuccess()
        val pinnedNote = container.noteUseCases.togglePinNote(updatedNote.id).assertSuccess()
        assertTrue(pinnedNote.isPinned)

        val card = container.flashcardUseCases.createFlashcard(note.id, "What powers stars?", "Fusion").assertSuccess()
        val updatedCard = container.flashcardUseCases.updateFlashcard(card.id, "Core star process?", "Hydrogen fusion").assertSuccess()
        assertEquals("Hydrogen fusion", updatedCard.answer.value)

        container.libraryUseCases.deleteFolder(renamedPhysics.id).assertSuccess()
        val restoredToQuickNotes = container.noteUseCases.restoreNote(note.id).assertSuccess()
        assertEquals(SystemFolderIds.quickNotesFolderId, restoredToQuickNotes.folderId)
        assertEquals(1, container.flashcardRepository.observeFlashcardCount(note.id).first())

        val biologyFolder = container.folderRepository.observeFolderSummaries().first()
            .first { it.folder.name.value == "Biology" }
            .folder
        val movedNote = container.noteUseCases.moveNoteToFolder(note.id, biologyFolder.id).assertSuccess()
        assertEquals(biologyFolder.id, movedNote.folderId)

        container.flashcardUseCases.deleteFlashcard(updatedCard.id).assertSuccess()
        assertEquals(0, container.flashcardRepository.observeFlashcardCount(note.id).first())

        container.noteUseCases.moveNoteToTrash(note.id).assertSuccess()
        container.noteUseCases.deleteNotePermanently(note.id).assertSuccess()

        val secondNote = container.noteUseCases.createNote(title = "Temp", content = "Trash me").assertSuccess()
        container.noteUseCases.moveNoteToTrash(secondNote.id).assertSuccess()
        container.noteUseCases.emptyTrash().assertSuccess()
        assertEquals(emptyList(), container.noteRepository.observeTrashNotes().first())

        container.close()
        assertTrue(closed)
    }
}
