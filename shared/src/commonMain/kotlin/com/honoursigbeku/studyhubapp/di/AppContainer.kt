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
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.di.library.usecases.LibraryUseCases
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.di.workspace.usecases.WorkspaceUseCases
import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.SystemClockProvider
import com.honoursigbeku.studyhubapp.domain.common.UuidIdGenerator
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderNames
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
    constructor(database: StudyHubDatabase) : this(
        database = database,
        idGenerator = UuidIdGenerator(),
        clockProvider = SystemClockProvider(),
    )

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

    constructor(databaseFactory: DatabaseFactory) : this(
        databaseFactory = databaseFactory,
        idGenerator = UuidIdGenerator(),
        clockProvider = SystemClockProvider(),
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

    val workspaceUseCases: WorkspaceUseCases = WorkspaceUseCases(
        workspaceRepository = workspaceRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val libraryUseCases: LibraryUseCases = LibraryUseCases(
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val noteUseCases: NoteUseCases = NoteUseCases(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val flashcardUseCases: FlashcardUseCases = FlashcardUseCases(
        flashcardRepository = flashcardRepository,
        noteRepository = noteRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    fun createAppEntryViewModel(): AppEntryViewModel = AppEntryViewModel(
        workspaceRepository = workspaceRepository,
    )

    fun createOnboardingViewModel(): OnboardingViewModel = OnboardingViewModel(
        completeOnboardingUseCase = workspaceUseCases.completeOnboarding,
        starterFolderNames = StarterFolderNames.defaults,
    )

    fun createFoldersViewModel(): FoldersViewModel = FoldersViewModel(
        folderRepository = folderRepository,
        workspaceRepository = workspaceRepository,
        libraryUseCases = libraryUseCases,
    )

    fun createNoteListViewModel(folderId: FolderId): NoteListViewModel = NoteListViewModel(
        folderId = folderId,
        folderRepository = folderRepository,
        noteRepository = noteRepository,
        noteUseCases = noteUseCases,
    )

    fun createNoteEditorViewModel(noteId: NoteId): NoteEditorViewModel = NoteEditorViewModel(
        noteId = noteId,
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        flashcardRepository = flashcardRepository,
        noteUseCases = noteUseCases,
        flashcardUseCases = flashcardUseCases,
    )

    fun createFlashcardsViewModel(noteId: NoteId): FlashcardsViewModel = FlashcardsViewModel(
        noteId = noteId,
        noteRepository = noteRepository,
        flashcardRepository = flashcardRepository,
        flashcardUseCases = flashcardUseCases,
    )

    suspend fun verifyBootstrapStatus(): String {
        val settings = workspaceRepository.observeSettings().first()
        val folderSummaries = folderRepository.observeFolderSummaries().first()
        val onboardingState =
            if (settings?.hasCompletedOnboarding == true) "onboarded" else "pending"
        return "Room KMP Ready (onboarding=$onboardingState, folders=${folderSummaries.size})"
    }

    fun close() {
        closeAction()
    }
}
