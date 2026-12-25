package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.flashcard.CardAnswer
import com.honoursigbeku.studyhubapp.domain.flashcard.CardPrompt
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderSortOrders
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderNames
import kotlin.test.assertEquals
import kotlin.test.fail
import kotlin.time.Instant

val fixtureInstant: Instant = Instant.fromEpochMilliseconds(500_000)

fun <T> DomainResult<T>.assertSuccess(): T = when (this) {
    is DomainResult.Success -> value
    is DomainResult.Failure -> fail("Expected success but was failure: $error")
}

fun DomainResult<*>.assertFailure(expectedError: DomainError) {
    assertEquals(DomainResult.Failure(expectedError), this)
}

fun folderName(raw: String): FolderName = FolderName.create(raw).assertSuccess()

fun quickNotesFolder(): Folder = Folder(
    id = SystemFolderIds.quickNotesFolderId,
    name = folderName(SystemFolderNames.QUICK_NOTES),
    type = FolderType.QUICK_NOTES,
    sortOrder = FolderSortOrders.QUICK_NOTES,
    createdAt = fixtureInstant,
    updatedAt = fixtureInstant,
)

fun trashFolder(): Folder = Folder(
    id = SystemFolderIds.trashFolderId,
    name = folderName(SystemFolderNames.TRASH),
    type = FolderType.TRASH,
    sortOrder = FolderSortOrders.TRASH,
    createdAt = fixtureInstant,
    updatedAt = fixtureInstant,
)

fun customFolder(id: String, name: String, sortOrder: Int = FolderSortOrders.FIRST_CUSTOM): Folder =
    Folder.custom(
        id = FolderId(id),
        name = folderName(name),
        sortOrder = sortOrder,
        createdAt = fixtureInstant,
    )

fun activeNote(id: String, folderId: FolderId, title: String = "Title", content: String = "Content"): Note =
    Note.create(
        id = NoteId(id),
        folderId = folderId,
        title = title,
        content = content,
        createdAt = fixtureInstant,
    )

fun flashcard(id: String, noteId: NoteId, prompt: String = "Prompt", answer: String = "Answer"): Flashcard =
    Flashcard(
        id = FlashcardId(id),
        noteId = noteId,
        prompt = CardPrompt.create(prompt).assertSuccess(),
        answer = CardAnswer.create(answer).assertSuccess(),
        createdAt = fixtureInstant,
        updatedAt = fixtureInstant,
    )
