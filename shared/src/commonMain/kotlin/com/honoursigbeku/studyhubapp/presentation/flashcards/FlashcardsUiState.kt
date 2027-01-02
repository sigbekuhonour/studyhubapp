package com.honoursigbeku.studyhubapp.presentation.flashcards

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.note.NoteId

enum class FlashcardMode {
    STUDY,
    MANAGE,
}

data class FlashcardItem(
    val id: FlashcardId,
    val prompt: String,
    val answer: String,
)

data class FlashcardsUiState(
    val noteId: NoteId,
    val noteTitle: String,
    val mode: FlashcardMode,
    val isLoading: Boolean,
    val flashcards: List<FlashcardItem>,
    val currentIndex: Int,
    val isAnswerVisible: Boolean,
    val error: DomainError?,
    val completedMutationCount: Int = 0,
) {
    val currentCard: FlashcardItem?
        get() = flashcards.getOrNull(currentIndex)

    val cardCount: Int
        get() = flashcards.size

    val canGoToPreviousCard: Boolean
        get() = currentIndex > 0

    val canGoToNextCard: Boolean
        get() = currentIndex < flashcards.lastIndex

    companion object {
        fun initial(noteId: NoteId): FlashcardsUiState = FlashcardsUiState(
            noteId = noteId,
            noteTitle = "",
            mode = FlashcardMode.STUDY,
            isLoading = true,
            flashcards = emptyList(),
            currentIndex = 0,
            isAnswerVisible = false,
            error = null,
            completedMutationCount = 0,
        )
    }
}

internal fun Flashcard.toFlashcardItem(): FlashcardItem = FlashcardItem(
    id = id,
    prompt = prompt.value,
    answer = answer.value,
)
