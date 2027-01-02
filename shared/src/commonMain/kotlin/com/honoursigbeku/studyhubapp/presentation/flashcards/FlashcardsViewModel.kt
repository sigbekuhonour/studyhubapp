package com.honoursigbeku.studyhubapp.presentation.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.presentation.common.launchDomainOperation
import com.honoursigbeku.studyhubapp.presentation.common.reportErrorsTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlashcardsViewModel(
    private val noteId: NoteId,
    private val noteRepository: NoteRepository,
    private val flashcardRepository: FlashcardRepository,
    private val flashcardUseCases: FlashcardUseCases,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(FlashcardsUiState.initial(noteId))
    val uiState: StateFlow<FlashcardsUiState> = mutableUiState.asStateFlow()

    init {
        observeNoteTitle()
        observeFlashcards()
    }

    fun selectMode(mode: FlashcardMode) {
        mutableUiState.update { it.copy(mode = mode, isAnswerVisible = false) }
    }

    fun flipCard() {
        mutableUiState.update { state ->
            if (state.currentCard == null) state else state.copy(isAnswerVisible = !state.isAnswerVisible)
        }
    }

    fun nextCard() {
        mutableUiState.update { state ->
            if (state.canGoToNextCard) state.showingCardAt(state.currentIndex + 1) else state
        }
    }

    fun previousCard() {
        mutableUiState.update { state ->
            if (state.canGoToPreviousCard) state.showingCardAt(state.currentIndex - 1) else state
        }
    }

    fun createFlashcard(prompt: String, answer: String) {
        performMutation { flashcardUseCases.createFlashcard(noteId, prompt, answer) }
    }

    fun updateFlashcard(flashcardId: FlashcardId, prompt: String, answer: String) {
        performMutation { flashcardUseCases.updateFlashcard(flashcardId, prompt, answer) }
    }

    fun deleteFlashcard(flashcardId: FlashcardId) {
        performAction { flashcardUseCases.deleteFlashcard(flashcardId) }
    }

    fun dismissError() {
        mutableUiState.update { it.copy(error = null) }
    }

    private fun observeNoteTitle() {
        viewModelScope.launch {
            noteRepository.observeNoteById(noteId)
                .map { note -> note?.title.orEmpty() }
                .reportErrorsTo(::showError)
                .collect { title -> mutableUiState.update { it.copy(noteTitle = title) } }
        }
    }

    private fun observeFlashcards() {
        viewModelScope.launch {
            flashcardRepository.observeFlashcardsForNote(noteId)
                .map { flashcards -> flashcards.sortedBy(Flashcard::createdAt).map { it.toFlashcardItem() } }
                .reportErrorsTo(::showError)
                .collect { flashcards -> showFlashcards(flashcards) }
        }
    }

    private fun showFlashcards(flashcards: List<FlashcardItem>) {
        mutableUiState.update { state ->
            val clampedIndex = state.currentIndex.coerceIn(0, maxOf(flashcards.lastIndex, 0))
            val isSameCardShown = flashcards.getOrNull(clampedIndex)?.id == state.currentCard?.id
            state.copy(
                isLoading = false,
                flashcards = flashcards,
                currentIndex = clampedIndex,
                isAnswerVisible = state.isAnswerVisible && isSameCardShown,
            )
        }
    }

    private fun FlashcardsUiState.showingCardAt(index: Int): FlashcardsUiState =
        copy(currentIndex = index, isAnswerVisible = false)

    private fun <T> performAction(operation: suspend () -> DomainResult<T>) {
        viewModelScope.launchDomainOperation(operation = operation, onFailure = ::showError)
    }

    private fun <T> performMutation(operation: suspend () -> DomainResult<T>) {
        viewModelScope.launchDomainOperation(
            operation = operation,
            onFailure = ::showError,
            onSuccess = {
                mutableUiState.update {
                    it.copy(
                        error = null,
                        completedMutationCount = it.completedMutationCount + 1,
                    )
                }
            },
        )
    }

    private fun showError(error: DomainError) {
        mutableUiState.update { it.copy(isLoading = false, error = error) }
    }
}
