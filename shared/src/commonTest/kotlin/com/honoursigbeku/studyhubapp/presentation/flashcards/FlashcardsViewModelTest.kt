package com.honoursigbeku.studyhubapp.presentation.flashcards

import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFlashcardRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FlashcardsViewModelTest : MainDispatcherTest() {

    private val noteRepository = FakeNoteRepository()
    private val note = activeNote("note-1", SystemFolderIds.quickNotesFolderId, title = "Cells")
        .also { noteRepository.seed(it) }
    private val flashcardRepository = FakeFlashcardRepository()
    private val flashcardUseCases =
        FlashcardUseCases(flashcardRepository, noteRepository, SequentialIdGenerator("card"), FixedClockProvider())
    private val firstCard = flashcard("card-a", note.id, prompt = "Powerhouse?", answer = "Mitochondria")
    private val secondCard = flashcard("card-b", note.id, prompt = "Control centre?", answer = "Nucleus")
    private val thirdCard = flashcard("card-c", note.id, prompt = "Protein factory?", answer = "Ribosome")

    private fun TestScope.loadedViewModel(): FlashcardsViewModel =
        FlashcardsViewModel(note.id, noteRepository, flashcardRepository, flashcardUseCases)
            .also { advanceUntilIdle() }

    private fun TestScope.viewModelWithThreeCards(): FlashcardsViewModel {
        flashcardRepository.seed(firstCard, secondCard, thirdCard)
        return loadedViewModel()
    }

    @Test
    fun startsInStudyMode() = runTest(testDispatcher) {
        assertEquals(FlashcardMode.STUDY, loadedViewModel().uiState.value.mode)
    }

    @Test
    fun selectModeSwitchesToManage() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.selectMode(FlashcardMode.MANAGE)
        assertEquals(FlashcardMode.MANAGE, viewModel.uiState.value.mode)
    }

    @Test
    fun showsNoteTitleAndFlashcards() = runTest(testDispatcher) {
        val state = viewModelWithThreeCards().uiState.value
        assertEquals("Cells", state.noteTitle)
        assertEquals(listOf(firstCard.id, secondCard.id, thirdCard.id), state.flashcards.map { it.id })
        assertEquals(firstCard.id, state.currentCard?.id)
    }

    @Test
    fun flipCardRevealsAnswer() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.flipCard()
        assertTrue(viewModel.uiState.value.isAnswerVisible)
    }

    @Test
    fun flipCardTwiceHidesAnswer() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.flipCard()
        viewModel.flipCard()
        assertFalse(viewModel.uiState.value.isAnswerVisible)
    }

    @Test
    fun flipCardWithoutCardsDoesNothing() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.flipCard()
        assertFalse(viewModel.uiState.value.isAnswerVisible)
    }

    @Test
    fun nextCardAdvancesAndHidesAnswer() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.flipCard()
        viewModel.nextCard()
        val state = viewModel.uiState.value
        assertEquals(secondCard.id, state.currentCard?.id)
        assertFalse(state.isAnswerVisible)
    }

    @Test
    fun nextCardStopsAtLastCard() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        repeat(5) { viewModel.nextCard() }
        assertEquals(2, viewModel.uiState.value.currentIndex)
        assertFalse(viewModel.uiState.value.canGoToNextCard)
    }

    @Test
    fun previousCardGoesBack() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.nextCard()
        viewModel.previousCard()
        assertEquals(firstCard.id, viewModel.uiState.value.currentCard?.id)
    }

    @Test
    fun previousCardStopsAtFirstCard() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.previousCard()
        assertEquals(0, viewModel.uiState.value.currentIndex)
        assertFalse(viewModel.uiState.value.canGoToPreviousCard)
    }

    @Test
    fun deletingLastCardWhileViewingItClampsIndex() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.nextCard()
        viewModel.nextCard()
        viewModel.flipCard()
        viewModel.deleteFlashcard(thirdCard.id)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(1, state.currentIndex)
        assertEquals(secondCard.id, state.currentCard?.id)
        assertFalse(state.isAnswerVisible)
    }

    @Test
    fun deletingAllCardsResetsToEmptyDeck() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.nextCard()
        listOf(firstCard, secondCard, thirdCard).forEach { viewModel.deleteFlashcard(it.id) }
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(0, state.currentIndex)
        assertNull(state.currentCard)
    }

    @Test
    fun addingCardKeepsCurrentCardAndAnswerVisibility() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.flipCard()
        viewModel.createFlashcard("Cell wall?", "Cellulose")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(firstCard.id, state.currentCard?.id)
        assertTrue(state.isAnswerVisible)
    }

    @Test
    fun createFlashcardAddsCardToDeck() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.createFlashcard("Cell wall?", "Cellulose")
        advanceUntilIdle()
        val created = viewModel.uiState.value.flashcards.single()
        assertEquals("Cell wall?" to "Cellulose", created.prompt to created.answer)
    }

    @Test
    fun createFlashcardWithBlankAnswerReportsError() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.createFlashcard("Cell wall?", " ")
        advanceUntilIdle()
        assertEquals(DomainError.ValidationError.BlankCardAnswer, viewModel.uiState.value.error)
    }

    @Test
    fun updateFlashcardChangesPromptAndAnswer() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.updateFlashcard(firstCard.id, "Energy organelle?", "Mitochondrion")
        advanceUntilIdle()
        val updated = viewModel.uiState.value.flashcards.first { it.id == firstCard.id }
        assertEquals("Energy organelle?" to "Mitochondrion", updated.prompt to updated.answer)
    }

    @Test
    fun deleteFlashcardRemovesCard() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.deleteFlashcard(secondCard.id)
        advanceUntilIdle()
        assertEquals(listOf(firstCard.id, thirdCard.id), viewModel.uiState.value.flashcards.map { it.id })
    }

    @Test
    fun deleteUnknownFlashcardReportsNotFound() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.deleteFlashcard(FlashcardId("missing"))
        advanceUntilIdle()
        assertEquals(DomainError.RuleViolation.FlashcardNotFound, viewModel.uiState.value.error)
    }

    @Test
    fun storageFailureReportsError() = runTest(testDispatcher) {
        val storageError = DomainError.StorageError("write failed")
        val viewModel = viewModelWithThreeCards()
        flashcardRepository.storageFailureSwitch.failure = storageError
        viewModel.deleteFlashcard(firstCard.id)
        advanceUntilIdle()
        assertEquals(storageError, viewModel.uiState.value.error)
    }

    @Test
    fun dismissErrorClearsError() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.deleteFlashcard(FlashcardId("missing"))
        advanceUntilIdle()
        viewModel.dismissError()
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun createFlashcardIncrementsCompletedMutationCountOnSuccess() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.createFlashcard("Cell wall?", "Cellulose")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.completedMutationCount)
    }

    @Test
    fun updateFlashcardIncrementsCompletedMutationCountOnSuccess() = runTest(testDispatcher) {
        val viewModel = viewModelWithThreeCards()
        viewModel.updateFlashcard(firstCard.id, "Energy organelle?", "Mitochondrion")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.completedMutationCount)
    }

    @Test
    fun failedMutationDoesNotIncrementCompletedMutationCount() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.createFlashcard("Cell wall?", " ")
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.completedMutationCount)
    }
}
