package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.data.dao.FlashcardDao
import com.honoursigbeku.studyhubapp.data.dao.FolderDao
import com.honoursigbeku.studyhubapp.data.dao.NoteDao
import com.honoursigbeku.studyhubapp.data.dao.WorkspaceSettingsDao
import com.honoursigbeku.studyhubapp.data.database.DatabaseFactory
import com.honoursigbeku.studyhubapp.data.database.StudyHubDatabase
import com.honoursigbeku.studyhubapp.data.database.createStudyHubDatabase
import com.honoursigbeku.studyhubapp.data.repository.OfflineFlashcardRepository
import com.honoursigbeku.studyhubapp.data.repository.OfflineFolderRepository
import com.honoursigbeku.studyhubapp.data.repository.OfflineNoteRepository
import com.honoursigbeku.studyhubapp.data.repository.OfflineWorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.SystemClockProvider
import com.honoursigbeku.studyhubapp.domain.common.UuidIdGenerator
import com.honoursigbeku.studyhubapp.domain.flashcard.CreateFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.flashcard.DeleteFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.flashcard.UpdateFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.library.CreateFolderUseCase
import com.honoursigbeku.studyhubapp.domain.library.DeleteFolderUseCase
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.RenameFolderUseCase
import com.honoursigbeku.studyhubapp.domain.note.CreateNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.DeleteNotePermanentlyUseCase
import com.honoursigbeku.studyhubapp.domain.note.EmptyTrashUseCase
import com.honoursigbeku.studyhubapp.domain.note.MoveNoteToFolderUseCase
import com.honoursigbeku.studyhubapp.domain.note.MoveNoteToTrashUseCase
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.RestoreNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.SaveNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.TogglePinNoteUseCase
import com.honoursigbeku.studyhubapp.domain.workspace.CompleteOnboardingUseCase
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import kotlinx.coroutines.flow.first

open class AppContainer internal constructor(
    workspaceSettingsDao: WorkspaceSettingsDao,
    folderDao: FolderDao,
    noteDao: NoteDao,
    flashcardDao: FlashcardDao,
    private val closeAction: () -> Unit,
    val idGenerator: IdGenerator = UuidIdGenerator(),
    val clockProvider: ClockProvider = SystemClockProvider(),
) {
    constructor(
        database: StudyHubDatabase,
        idGenerator: IdGenerator = UuidIdGenerator(),
        clockProvider: ClockProvider = SystemClockProvider(),
    ) : this(
        workspaceSettingsDao = database.workspaceSettingsDao(),
        folderDao = database.folderDao(),
        noteDao = database.noteDao(),
        flashcardDao = database.flashcardDao(),
        closeAction = database::close,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    constructor(
        databaseFactory: DatabaseFactory,
        idGenerator: IdGenerator = UuidIdGenerator(),
        clockProvider: ClockProvider = SystemClockProvider(),
    ) : this(
        database = createStudyHubDatabase(databaseFactory),
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val workspaceRepository: WorkspaceRepository = OfflineWorkspaceRepository(workspaceSettingsDao)
    val folderRepository: FolderRepository = OfflineFolderRepository(folderDao)
    val noteRepository: NoteRepository = OfflineNoteRepository(noteDao)
    val flashcardRepository: FlashcardRepository = OfflineFlashcardRepository(flashcardDao)

    val completeOnboardingUseCase: CompleteOnboardingUseCase = CompleteOnboardingUseCase(
        workspaceRepository = workspaceRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val createFolderUseCase: CreateFolderUseCase = CreateFolderUseCase(
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val renameFolderUseCase: RenameFolderUseCase = RenameFolderUseCase(
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val deleteFolderUseCase: DeleteFolderUseCase = DeleteFolderUseCase(
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val createNoteUseCase: CreateNoteUseCase = CreateNoteUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val saveNoteUseCase: SaveNoteUseCase = SaveNoteUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val togglePinNoteUseCase: TogglePinNoteUseCase = TogglePinNoteUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val moveNoteToFolderUseCase: MoveNoteToFolderUseCase = MoveNoteToFolderUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val moveNoteToTrashUseCase: MoveNoteToTrashUseCase = MoveNoteToTrashUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val restoreNoteUseCase: RestoreNoteUseCase = RestoreNoteUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val deleteNotePermanentlyUseCase: DeleteNotePermanentlyUseCase = DeleteNotePermanentlyUseCase(
        noteRepository = noteRepository,
    )

    val emptyTrashUseCase: EmptyTrashUseCase = EmptyTrashUseCase(
        noteRepository = noteRepository,
    )

    val createFlashcardUseCase: CreateFlashcardUseCase = CreateFlashcardUseCase(
        flashcardRepository = flashcardRepository,
        noteRepository = noteRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val updateFlashcardUseCase: UpdateFlashcardUseCase = UpdateFlashcardUseCase(
        flashcardRepository = flashcardRepository,
        clockProvider = clockProvider,
    )

    val deleteFlashcardUseCase: DeleteFlashcardUseCase = DeleteFlashcardUseCase(
        flashcardRepository = flashcardRepository,
    )

    suspend fun verifyBootstrapStatus(): String {
        val settings = workspaceRepository.observeSettings().first()
        val folderSummaries = folderRepository.observeFolderSummaries().first()
        val onboardingState = if (settings?.hasCompletedOnboarding == true) "onboarded" else "pending"
        return "Room KMP Ready (onboarding=$onboardingState, folders=${folderSummaries.size})"
    }

    fun close() {
        closeAction()
    }
}
