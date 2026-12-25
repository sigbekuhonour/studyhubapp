package com.honoursigbeku.studyhubapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.honoursigbeku.studyhubapp.di.AppContainer
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import com.honoursigbeku.studyhubapp.ui.screen.flashcards.FlashcardsScreen
import com.honoursigbeku.studyhubapp.ui.screen.folders.FoldersScreen
import com.honoursigbeku.studyhubapp.ui.screen.notes.NoteEditorScreen
import com.honoursigbeku.studyhubapp.ui.screen.notes.NoteListScreen

@Composable
fun StudyHubNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = FoldersRoute,
        modifier = modifier,
    ) {
        composable<FoldersRoute> {
            val foldersViewModel: FoldersViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { appContainer.createFoldersViewModel() }
                },
            )
            val quickNoteViewModel: NoteListViewModel = viewModel(
                key = "folders_quick_note_creator",
                factory = viewModelFactory {
                    initializer { appContainer.createNoteListViewModel(SystemFolderIds.quickNotesFolderId) }
                },
            )
            val uiState by foldersViewModel.uiState.collectAsStateWithLifecycle()
            val quickNoteState by quickNoteViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(quickNoteState.pendingNavigationNoteId) {
                val createdNoteId = quickNoteState.pendingNavigationNoteId ?: return@LaunchedEffect
                quickNoteViewModel.consumePendingNavigationNoteId()
                navController.navigate(NoteEditorRoute(noteId = createdNoteId.value))
            }

            FoldersScreen(
                uiState = uiState,
                externalError = quickNoteState.error,
                onSearchQueryChange = foldersViewModel::updateSearchQuery,
                onOpenFolder = { folderId ->
                    navController.navigate(NoteListRoute(folderId = folderId.value))
                },
                onCreateFolder = foldersViewModel::createFolder,
                onRenameFolder = foldersViewModel::renameFolder,
                onDeleteFolder = foldersViewModel::deleteFolder,
                onThemePreferenceChange = foldersViewModel::updateThemePreference,
                onCreateQuickNoteClick = quickNoteViewModel::createNote,
                onDismissError = {
                    foldersViewModel.dismissError()
                    quickNoteViewModel.dismissError()
                },
            )
        }

        composable<NoteListRoute> { backStackEntry ->
            val route: NoteListRoute = backStackEntry.toRoute()
            val folderId = FolderId(route.folderId)
            val noteListViewModel: NoteListViewModel = viewModel(
                key = "note_list_${route.folderId}",
                factory = viewModelFactory {
                    initializer { appContainer.createNoteListViewModel(folderId) }
                },
            )
            val uiState by noteListViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.pendingNavigationNoteId) {
                val createdNoteId = uiState.pendingNavigationNoteId ?: return@LaunchedEffect
                noteListViewModel.consumePendingNavigationNoteId()
                navController.navigate(NoteEditorRoute(noteId = createdNoteId.value))
            }

            NoteListScreen(
                uiState = uiState,
                onNavigateBack = { navController.popBackStack() },
                onSearchQueryChange = noteListViewModel::updateSearchQuery,
                onToggleSortOrder = noteListViewModel::toggleSortOrder,
                onOpenNote = { noteId ->
                    navController.navigate(NoteEditorRoute(noteId = noteId.value))
                },
                onCreateNoteClick = noteListViewModel::createNote,
                onTogglePin = noteListViewModel::togglePin,
                onMoveToTrash = noteListViewModel::moveToTrash,
                onRestoreNote = noteListViewModel::restoreNote,
                onDeletePermanently = noteListViewModel::deletePermanently,
                onEmptyTrash = noteListViewModel::emptyTrash,
                onDismissError = noteListViewModel::dismissError,
            )
        }

        composable<NoteEditorRoute> { backStackEntry ->
            val route: NoteEditorRoute = backStackEntry.toRoute()
            val noteId = NoteId(route.noteId)
            val noteEditorViewModel: NoteEditorViewModel = viewModel(
                key = "note_editor_${route.noteId}",
                factory = viewModelFactory {
                    initializer { appContainer.createNoteEditorViewModel(noteId) }
                },
            )
            val uiState by noteEditorViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.shouldCloseEditor) {
                if (uiState.shouldCloseEditor) {
                    navController.popBackStack()
                }
            }

            NoteEditorScreen(
                uiState = uiState,
                onNavigateBack = { navController.popBackStack() },
                onTitleChange = noteEditorViewModel::updateTitle,
                onContentChange = noteEditorViewModel::updateContent,
                onFlushPendingSave = noteEditorViewModel::flushPendingSave,
                onTogglePin = noteEditorViewModel::togglePin,
                onMoveToFolder = noteEditorViewModel::moveToFolder,
                onMoveToTrash = noteEditorViewModel::moveToTrash,
                onOpenFlashcardsClick = {
                    navController.navigate(FlashcardsRoute(noteId = route.noteId))
                },
                onQuickAddFlashcard = noteEditorViewModel::quickAddFlashcard,
                onDismissError = noteEditorViewModel::dismissError,
            )
        }

        composable<FlashcardsRoute> { backStackEntry ->
            val route: FlashcardsRoute = backStackEntry.toRoute()
            val noteId = NoteId(route.noteId)
            val flashcardsViewModel: FlashcardsViewModel = viewModel(
                key = "flashcards_${route.noteId}",
                factory = viewModelFactory {
                    initializer { appContainer.createFlashcardsViewModel(noteId) }
                },
            )
            val uiState by flashcardsViewModel.uiState.collectAsStateWithLifecycle()

            FlashcardsScreen(
                uiState = uiState,
                onNavigateBack = { navController.popBackStack() },
                onSelectMode = flashcardsViewModel::selectMode,
                onFlipCard = flashcardsViewModel::flipCard,
                onPreviousCard = flashcardsViewModel::previousCard,
                onNextCard = flashcardsViewModel::nextCard,
                onCreateFlashcard = flashcardsViewModel::createFlashcard,
                onUpdateFlashcard = flashcardsViewModel::updateFlashcard,
                onDeleteFlashcard = flashcardsViewModel::deleteFlashcard,
                onDismissError = flashcardsViewModel::dismissError,
            )
        }
    }
}
