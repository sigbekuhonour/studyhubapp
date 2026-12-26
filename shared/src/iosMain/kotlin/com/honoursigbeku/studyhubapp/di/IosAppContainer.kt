package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.data.database.DatabaseFactory
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel

class IosAppContainer : AppContainer(
    databaseFactory = DatabaseFactory(),
) {
    fun createAppEntryViewModelOwner(): IosViewModelOwner<AppEntryViewModel> =
        IosViewModelOwner(AppEntryViewModel::class) { createAppEntryViewModel() }

    fun createOnboardingViewModelOwner(): IosViewModelOwner<OnboardingViewModel> =
        IosViewModelOwner(OnboardingViewModel::class) { createOnboardingViewModel() }

    fun createFoldersViewModelOwner(): IosViewModelOwner<FoldersViewModel> =
        IosViewModelOwner(FoldersViewModel::class) { createFoldersViewModel() }

    fun createNoteListViewModelOwner(folderId: FolderId): IosViewModelOwner<NoteListViewModel> =
        IosViewModelOwner(NoteListViewModel::class) { createNoteListViewModel(folderId) }

    fun createNoteEditorViewModelOwner(noteId: NoteId): IosViewModelOwner<NoteEditorViewModel> =
        IosViewModelOwner(NoteEditorViewModel::class) { createNoteEditorViewModel(noteId) }

    fun createFlashcardsViewModelOwner(noteId: NoteId): IosViewModelOwner<FlashcardsViewModel> =
        IosViewModelOwner(FlashcardsViewModel::class) { createFlashcardsViewModel(noteId) }
}
