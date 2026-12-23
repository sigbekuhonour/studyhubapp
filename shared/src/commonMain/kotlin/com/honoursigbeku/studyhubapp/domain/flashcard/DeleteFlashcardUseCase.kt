package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap

class DeleteFlashcardUseCase(
    private val flashcardRepository: FlashcardRepository,
) {
    suspend operator fun invoke(flashcardId: FlashcardId): DomainResult<Unit> =
        flashcardRepository.requireFlashcard(flashcardId).flatMap { flashcard ->
            flashcardRepository.deleteFlashcard(flashcard.id)
        }
}
