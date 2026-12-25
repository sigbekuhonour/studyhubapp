package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.note.NoteId
import kotlin.time.Instant

data class Flashcard(
    val id: FlashcardId,
    val noteId: NoteId,
    val prompt: CardPrompt,
    val answer: CardAnswer,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    fun update(prompt: CardPrompt, answer: CardAnswer, updatedAt: Instant): Flashcard =
        copy(prompt = prompt, answer = answer, updatedAt = updatedAt)
}
