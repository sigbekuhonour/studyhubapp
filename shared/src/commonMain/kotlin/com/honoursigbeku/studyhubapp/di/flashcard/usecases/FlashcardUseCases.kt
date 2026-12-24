package com.honoursigbeku.studyhubapp.di.flashcard.usecases

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.flashcard.CreateFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.flashcard.DeleteFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.flashcard.UpdateFlashcardUseCase
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository

class FlashcardUseCases(
    flashcardRepository: FlashcardRepository,
    noteRepository: NoteRepository,
    idGenerator: IdGenerator,
    clockProvider: ClockProvider,
) {
    val createFlashcard: CreateFlashcardUseCase = CreateFlashcardUseCase(
        flashcardRepository = flashcardRepository,
        noteRepository = noteRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val updateFlashcard: UpdateFlashcardUseCase = UpdateFlashcardUseCase(
        flashcardRepository = flashcardRepository,
        clockProvider = clockProvider,
    )

    val deleteFlashcard: DeleteFlashcardUseCase = DeleteFlashcardUseCase(
        flashcardRepository = flashcardRepository,
    )
}
