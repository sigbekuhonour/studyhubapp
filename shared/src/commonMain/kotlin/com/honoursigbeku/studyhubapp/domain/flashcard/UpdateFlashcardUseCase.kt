package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap

class UpdateFlashcardUseCase(
    private val flashcardRepository: FlashcardRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        flashcardId: FlashcardId,
        rawPrompt: String,
        rawAnswer: String,
    ): DomainResult<Flashcard> =
        validateCardText(rawPrompt, rawAnswer).flatMap { (prompt, answer) ->
            flashcardRepository.requireFlashcard(flashcardId).flatMap { flashcard ->
                flashcardRepository.saveFlashcard(flashcard.update(prompt, answer, clockProvider.now()))
            }
        }
}
