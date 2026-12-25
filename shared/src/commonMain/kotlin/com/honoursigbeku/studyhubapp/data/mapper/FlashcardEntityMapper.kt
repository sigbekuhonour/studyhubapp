package com.honoursigbeku.studyhubapp.data.mapper

import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.flashcard.CardAnswer
import com.honoursigbeku.studyhubapp.domain.flashcard.CardPrompt
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import kotlin.time.Instant

object FlashcardEntityMapper {
    fun toEntity(flashcard: Flashcard): FlashcardEntity = FlashcardEntity(
        id = flashcard.id.value,
        noteId = flashcard.noteId.value,
        prompt = flashcard.prompt.value,
        answer = flashcard.answer.value,
        createdAtEpochMillis = flashcard.createdAt.toEpochMilliseconds(),
        updatedAtEpochMillis = flashcard.updatedAt.toEpochMilliseconds(),
    )

    fun toDomain(entity: FlashcardEntity): DomainResult<Flashcard> =
        parsePrompt(entity.prompt, entity.id).flatMap { prompt ->
            parseAnswer(entity.answer, entity.id).map { answer ->
                Flashcard(
                    id = FlashcardId(entity.id),
                    noteId = NoteId(entity.noteId),
                    prompt = prompt,
                    answer = answer,
                    createdAt = Instant.fromEpochMilliseconds(entity.createdAtEpochMillis),
                    updatedAt = Instant.fromEpochMilliseconds(entity.updatedAtEpochMillis),
                )
            }
        }

    private fun parsePrompt(rawPrompt: String, flashcardId: String): DomainResult<CardPrompt> =
        when (val result = CardPrompt.create(rawPrompt)) {
            is DomainResult.Success -> result
            is DomainResult.Failure -> DomainResult.Failure(
                DomainError.StorageError("Invalid stored card prompt for flashcard id=$flashcardId"),
            )
        }

    private fun parseAnswer(rawAnswer: String, flashcardId: String): DomainResult<CardAnswer> =
        when (val result = CardAnswer.create(rawAnswer)) {
            is DomainResult.Success -> result
            is DomainResult.Failure -> DomainResult.Failure(
                DomainError.StorageError("Invalid stored card answer for flashcard id=$flashcardId"),
            )
        }
}
