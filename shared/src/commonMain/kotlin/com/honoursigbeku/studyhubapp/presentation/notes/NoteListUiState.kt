package com.honoursigbeku.studyhubapp.presentation.notes

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.note.NoteSummary

data class NoteListItem(
    val id: NoteId,
    val title: String,
    val contentPreview: String,
    val isPinned: Boolean,
    val flashcardCount: Int,
    val updatedAtEpochMilliseconds: Long,
)

data class NoteListUiState(
    val folderId: FolderId,
    val folderName: String,
    val isTrash: Boolean,
    val isLoading: Boolean,
    val notes: List<NoteListItem>,
    val searchQuery: String,
    val sortOrder: NoteSortOrder,
    val pendingNavigationNoteId: NoteId?,
    val error: DomainError?,
    val isCreatingNote: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && notes.isEmpty()

    companion object {
        fun initial(folderId: FolderId, isTrash: Boolean): NoteListUiState = NoteListUiState(
            folderId = folderId,
            folderName = "",
            isTrash = isTrash,
            isLoading = true,
            notes = emptyList(),
            searchQuery = "",
            sortOrder = NoteSortOrder.UPDATED_DESC,
            pendingNavigationNoteId = null,
            error = null,
        )
    }
}

private const val CONTENT_PREVIEW_LENGTH = 140

internal fun NoteSummary.toNoteListItem(): NoteListItem = NoteListItem(
    id = note.id,
    title = note.title,
    contentPreview = note.content.trim().take(CONTENT_PREVIEW_LENGTH),
    isPinned = note.isPinned,
    flashcardCount = flashcardCount,
    updatedAtEpochMilliseconds = note.updatedAt.toEpochMilliseconds(),
)
