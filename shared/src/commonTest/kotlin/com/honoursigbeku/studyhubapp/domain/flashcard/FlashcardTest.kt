package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeFlashcardRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.activeNote
import com.honoursigbeku.studyhubapp.domain.fakes.assertFailure
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.fakes.flashcard
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class CardTextTest {

    @Test
    fun cardPromptTrimsWhitespace() {
        assertEquals("What is ATP?", CardPrompt.create("  What is ATP? ").assertSuccess().value)
    }

    @Test
    fun cardPromptRejectsBlankText() {
        CardPrompt.create(" \n ").assertFailure(DomainError.ValidationError.BlankCardPrompt)
    }

    @Test
    fun cardAnswerTrimsWhitespace() {
        assertEquals("Energy", CardAnswer.create("\tEnergy  ").assertSuccess().value)
    }

    @Test
    fun cardAnswerRejectsBlankText() {
        CardAnswer.create("").assertFailure(DomainError.ValidationError.BlankCardAnswer)
    }
}

class FlashcardTest {

    @Test
    fun updateReplacesPromptAnswerAndTimestamp() {
        val updatedAt = Instant.fromEpochMilliseconds(900_000)
        val original = flashcard("card-1", NoteId("note-1"))
        val prompt = CardPrompt.create("New prompt").assertSuccess()
        val answer = CardAnswer.create("New answer").assertSuccess()
        val updated = original.update(prompt, answer, updatedAt)
        assertEquals(Triple(prompt, answer, updatedAt), Triple(updated.prompt, updated.answer, updated.updatedAt))
    }

    @Test
    fun updateKeepsIdentityAndNoteLink() {
        val original = flashcard("card-1", NoteId("note-1"))
        val updated = original.update(original.prompt, original.answer, Instant.fromEpochMilliseconds(900_000))
        assertEquals(Triple(original.id, original.noteId, original.createdAt), Triple(updated.id, updated.noteId, updated.createdAt))
    }
}

class FlashcardUseCasesTest {

    private val clock = FixedClockProvider()
    private val noteRepository = FakeNoteRepository()
    private val flashcardRepository = FakeFlashcardRepository()
    private val note = activeNote("note-1", SystemFolderIds.quickNotesFolderId).also { noteRepository.seed(it) }
    private val existingFlashcard = flashcard("card-existing", note.id).also { flashcardRepository.seed(it) }

    private val createFlashcard =
        CreateFlashcardUseCase(flashcardRepository, noteRepository, SequentialIdGenerator("card"), clock)
    private val updateFlashcard = UpdateFlashcardUseCase(flashcardRepository, clock)
    private val deleteFlashcard = DeleteFlashcardUseCase(flashcardRepository)

    @Test
    fun createFlashcardLinksCardToNote() = runTest {
        assertEquals(note.id, createFlashcard(note.id, "Prompt", "Answer").assertSuccess().noteId)
    }

    @Test
    fun createFlashcardPersistsCard() = runTest {
        val created = createFlashcard(note.id, "Prompt", "Answer").assertSuccess()
        assertEquals(created, flashcardRepository.storedFlashcard(created.id))
    }

    @Test
    fun createFlashcardTrimsPromptAndAnswer() = runTest {
        val created = createFlashcard(note.id, " Prompt ", " Answer ").assertSuccess()
        assertEquals("Prompt" to "Answer", created.prompt.value to created.answer.value)
    }

    @Test
    fun createFlashcardRejectsBlankPrompt() = runTest {
        createFlashcard(note.id, " ", "Answer").assertFailure(DomainError.ValidationError.BlankCardPrompt)
    }

    @Test
    fun createFlashcardRejectsBlankAnswer() = runTest {
        createFlashcard(note.id, "Prompt", " ").assertFailure(DomainError.ValidationError.BlankCardAnswer)
    }

    @Test
    fun createFlashcardRejectsUnknownNote() = runTest {
        createFlashcard(NoteId("missing"), "Prompt", "Answer").assertFailure(DomainError.RuleViolation.NoteNotFound)
    }

    @Test
    fun createFlashcardIsCountedForNote() = runTest {
        createFlashcard(note.id, "Prompt", "Answer").assertSuccess()
        assertEquals(2, flashcardRepository.observeFlashcardCount(note.id).first())
    }

    @Test
    fun updateFlashcardPersistsNewTextAndTimestamp() = runTest {
        clock.advanceBy(3.minutes)
        updateFlashcard(existingFlashcard.id, "New prompt", "New answer").assertSuccess()
        val stored = flashcardRepository.storedFlashcard(existingFlashcard.id)
        assertEquals(
            Triple("New prompt", "New answer", clock.now()),
            Triple(stored?.prompt?.value, stored?.answer?.value, stored?.updatedAt),
        )
    }

    @Test
    fun updateFlashcardRejectsBlankPrompt() = runTest {
        updateFlashcard(existingFlashcard.id, "", "Answer").assertFailure(DomainError.ValidationError.BlankCardPrompt)
    }

    @Test
    fun updateFlashcardRejectsUnknownCard() = runTest {
        updateFlashcard(FlashcardId("missing"), "Prompt", "Answer")
            .assertFailure(DomainError.RuleViolation.FlashcardNotFound)
    }

    @Test
    fun deleteFlashcardRemovesCard() = runTest {
        deleteFlashcard(existingFlashcard.id).assertSuccess()
        assertNull(flashcardRepository.storedFlashcard(existingFlashcard.id))
    }

    @Test
    fun deleteFlashcardRejectsUnknownCard() = runTest {
        deleteFlashcard(FlashcardId("missing")).assertFailure(DomainError.RuleViolation.FlashcardNotFound)
    }
}
