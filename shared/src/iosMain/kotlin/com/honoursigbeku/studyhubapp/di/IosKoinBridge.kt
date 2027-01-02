package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

class IosKoinBridge : KoinComponent {
    init {
        initKoin()
    }

    fun createAppEntryViewModelOwner(): IosViewModelOwner<AppEntryViewModel> =
        IosViewModelOwner(AppEntryViewModel::class) { get() }

    fun createOnboardingViewModelOwner(): IosViewModelOwner<OnboardingViewModel> =
        IosViewModelOwner(OnboardingViewModel::class) { get() }

    fun createFoldersViewModelOwner(): IosViewModelOwner<FoldersViewModel> =
        IosViewModelOwner(FoldersViewModel::class) { get() }

    fun createNoteListViewModelOwner(folderId: FolderId): IosViewModelOwner<NoteListViewModel> =
        IosViewModelOwner(NoteListViewModel::class) { get { parametersOf(folderId) } }

    fun createNoteEditorViewModelOwner(noteId: NoteId): IosViewModelOwner<NoteEditorViewModel> =
        IosViewModelOwner(NoteEditorViewModel::class) { get { parametersOf(noteId) } }

    fun createFlashcardsViewModelOwner(noteId: NoteId): IosViewModelOwner<FlashcardsViewModel> =
        IosViewModelOwner(FlashcardsViewModel::class) { get { parametersOf(noteId) } }
}
