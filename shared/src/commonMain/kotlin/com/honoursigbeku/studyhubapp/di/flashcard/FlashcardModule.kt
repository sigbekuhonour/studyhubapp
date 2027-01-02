package com.honoursigbeku.studyhubapp.di.flashcard

import com.honoursigbeku.studyhubapp.data.repository.OfflineFlashcardRepository
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val flashcardModule = module {
    single<FlashcardRepository> { OfflineFlashcardRepository(get()) }
    single {
        FlashcardUseCases(
            flashcardRepository = get(),
            noteRepository = get(),
            idGenerator = get(),
            clockProvider = get(),
        )
    }
    viewModel { (noteId: NoteId) ->
        FlashcardsViewModel(
            noteId = noteId,
            noteRepository = get(),
            flashcardRepository = get(),
            flashcardUseCases = get(),
        )
    }
}
