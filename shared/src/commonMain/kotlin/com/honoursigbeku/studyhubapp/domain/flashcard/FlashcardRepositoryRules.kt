package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.failIfNull
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map

internal suspend fun FlashcardRepository.requireFlashcard(flashcardId: FlashcardId): DomainResult<Flashcard> =
    getFlashcardById(flashcardId).failIfNull(DomainError.RuleViolation.FlashcardNotFound)

internal suspend fun FlashcardRepository.saveFlashcard(flashcard: Flashcard): DomainResult<Flashcard> =
    upsertFlashcard(flashcard).map { flashcard }

internal fun validateCardText(rawPrompt: String, rawAnswer: String): DomainResult<Pair<CardPrompt, CardAnswer>> =
    CardPrompt.create(rawPrompt).flatMap { prompt ->
        CardAnswer.create(rawAnswer).map { answer -> prompt to answer }
    }
