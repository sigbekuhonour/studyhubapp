package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFolderRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.assertFailure
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.folderName
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CreateFolderUseCaseTest {

    private val clock = FixedClockProvider()
    private val folderRepository = FakeFolderRepository().apply { seed(quickNotesFolder(), trashFolder()) }
    private val createFolder = CreateFolderUseCase(folderRepository, SequentialIdGenerator("folder"), clock)

    @Test
    fun createsCustomFolderWithTrimmedName() = runTest {
        val folder = createFolder("  Biology ").assertSuccess()
        assertEquals(folderName("Biology") to FolderType.CUSTOM, folder.name to folder.type)
    }

    @Test
    fun persistsCreatedFolder() = runTest {
        val folder = createFolder("Biology").assertSuccess()
        assertEquals(folder, folderRepository.storedFolder(folder.id))
    }

    @Test
    fun assignsGeneratedIdAndCurrentTime() = runTest {
        val folder = createFolder("Biology").assertSuccess()
        assertEquals(FolderId("folder-1") to clock.now(), folder.id to folder.createdAt)
    }

    @Test
    fun keepsAccentKey() = runTest {
        assertEquals("teal", createFolder("Biology", accentKey = "teal").assertSuccess().accentKey)
    }

    @Test
    fun firstCustomFolderGetsFirstCustomSortOrder() = runTest {
        assertEquals(FolderSortOrders.FIRST_CUSTOM, createFolder("Biology").assertSuccess().sortOrder)
    }

    @Test
    fun nextCustomFolderIsPlacedAfterExistingCustomFolders() = runTest {
        folderRepository.seed(customFolder("folder-existing", "History", sortOrder = 4))
        assertEquals(5, createFolder("Biology").assertSuccess().sortOrder)
    }

    @Test
    fun rejectsBlankName() = runTest {
        createFolder("  ").assertFailure(DomainError.ValidationError.BlankFolderName)
    }

    @Test
    fun rejectsDuplicateNameIgnoringCase() = runTest {
        folderRepository.seed(customFolder("folder-existing", "Biology"))
        createFolder("biology").assertFailure(DomainError.ValidationError.DuplicateFolderName)
    }

    @Test
    fun rejectsNameOfSystemFolder() = runTest {
        createFolder("Trash").assertFailure(DomainError.ValidationError.DuplicateFolderName)
    }

    @Test
    fun propagatesStorageFailure() = runTest {
        val storageError = DomainError.StorageError("write failed")
        folderRepository.storageFailureSwitch.failure = storageError
        createFolder("Biology").assertFailure(storageError)
    }
}

class RenameFolderUseCaseTest {

    private val clock = FixedClockProvider()
    private val biology = customFolder("folder-1", "Biology")
    private val folderRepository = FakeFolderRepository().apply { seed(quickNotesFolder(), trashFolder(), biology) }
    private val renameFolder = RenameFolderUseCase(folderRepository, clock)

    @Test
    fun renamesCustomFolder() = runTest {
        assertEquals(folderName("Chemistry"), renameFolder(biology.id, " Chemistry ").assertSuccess().name)
    }

    @Test
    fun persistsRenamedFolder() = runTest {
        val renamed = renameFolder(biology.id, "Chemistry").assertSuccess()
        assertEquals(renamed, folderRepository.storedFolder(biology.id))
    }

    @Test
    fun allowsChangingOnlyCaseOfOwnName() = runTest {
        assertEquals(folderName("BIOLOGY"), renameFolder(biology.id, "BIOLOGY").assertSuccess().name)
    }

    @Test
    fun rejectsQuickNotesRename() = runTest {
        renameFolder(SystemFolderIds.quickNotesFolderId, "Inbox")
            .assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun rejectsTrashRename() = runTest {
        renameFolder(SystemFolderIds.trashFolderId, "Bin")
            .assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun rejectsUnknownFolder() = runTest {
        renameFolder(FolderId("missing"), "Chemistry").assertFailure(DomainError.RuleViolation.FolderNotFound)
    }

    @Test
    fun rejectsDuplicateName() = runTest {
        folderRepository.seed(customFolder("folder-2", "Chemistry"))
        renameFolder(biology.id, "chemistry").assertFailure(DomainError.ValidationError.DuplicateFolderName)
    }

    @Test
    fun rejectsTooLongName() = runTest {
        renameFolder(biology.id, "a".repeat(61)).assertFailure(DomainError.ValidationError.FolderNameTooLong)
    }
}

class DeleteFolderUseCaseTest {

    private val clock = FixedClockProvider()
    private val biology = customFolder("folder-1", "Biology")
    private val noteRepository = FakeNoteRepository()
    private val folderRepository = FakeFolderRepository(noteRepository).apply {
        seed(quickNotesFolder(), trashFolder(), biology)
    }
    private val deleteFolder = DeleteFolderUseCase(folderRepository, clock)

    @Test
    fun removesCustomFolder() = runTest {
        deleteFolder(biology.id).assertSuccess()
        assertNull(folderRepository.storedFolder(biology.id))
    }

    @Test
    fun movesNotesOfDeletedFolderToTrashKeepingIdAndOriginalFolder() = runTest {
        noteRepository.seed(activeNote("note-1", biology.id))
        deleteFolder(biology.id).assertSuccess()
        val trashed = assertNotNull(noteRepository.storedNote(NoteId("note-1")))
        assertEquals(
            Triple(SystemFolderIds.trashFolderId, biology.id, clock.now()),
            Triple(trashed.folderId, trashed.originalFolderId, trashed.deletedAt),
        )
    }

    @Test
    fun rejectsQuickNotesDeletion() = runTest {
        deleteFolder(SystemFolderIds.quickNotesFolderId).assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun rejectsTrashDeletion() = runTest {
        deleteFolder(SystemFolderIds.trashFolderId).assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun keepsSystemFolderWhenDeletionRejected() = runTest {
        deleteFolder(SystemFolderIds.quickNotesFolderId)
        assertNotNull(folderRepository.storedFolder(SystemFolderIds.quickNotesFolderId))
    }

    @Test
    fun rejectsUnknownFolder() = runTest {
        deleteFolder(FolderId("missing")).assertFailure(DomainError.RuleViolation.FolderNotFound)
    }
}
