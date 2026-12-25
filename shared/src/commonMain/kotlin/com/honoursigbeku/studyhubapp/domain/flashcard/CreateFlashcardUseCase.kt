package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.requireNote

class CreateFlashcardUseCase(
    private val flashcardRepository: FlashcardRepository,
    private val noteRepository: NoteRepository,
    private val idGenerator: IdGenerator,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(noteId: NoteId, rawPrompt: String, rawAnswer: String): DomainResult<Flashcard> =
        validateCardText(rawPrompt, rawAnswer).flatMap { (prompt, answer) ->
            noteRepository.requireNote(noteId).flatMap { note ->
                val createdAt = clockProvider.now()
                val flashcard = Flashcard(
                    id = FlashcardId(idGenerator.generate()),
                    noteId = note.id,
                    prompt = prompt,
                    answer = answer,
                    createdAt = createdAt,
                    updatedAt = createdAt,
                )
                flashcardRepository.saveFlashcard(flashcard)
            }
        }
}
