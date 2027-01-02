package com.honoursigbeku.studyhubapp.di.note

import com.honoursigbeku.studyhubapp.data.repository.OfflineNoteRepository
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorViewModel
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val noteModule = module {
    single<NoteRepository> { OfflineNoteRepository(get()) }
    single {
        NoteUseCases(
            noteRepository = get(),
            folderRepository = get(),
            idGenerator = get(),
            clockProvider = get(),
        )
    }
    viewModel { (folderId: FolderId) ->
        NoteListViewModel(
            folderId = folderId,
            folderRepository = get(),
            noteRepository = get(),
            noteUseCases = get(),
        )
    }
    viewModel { (noteId: NoteId) ->
        NoteEditorViewModel(
            noteId = noteId,
            noteRepository = get(),
            folderRepository = get(),
            flashcardRepository = get(),
            noteUseCases = get(),
            flashcardUseCases = get(),
        )
    }
}
