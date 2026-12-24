package com.honoursigbeku.studyhubapp.presentation.notes

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem

enum class SaveStatus {
    IDLE,
    SAVING,
    SAVED,
    ERROR,
}

data class NoteEditorUiState(
    val noteId: NoteId,
    val isLoading: Boolean,
    val isNoteMissing: Boolean,
    val title: String,
    val content: String,
    val folderId: FolderId?,
    val isPinned: Boolean,
    val isInTrash: Boolean,
    val availableFolders: List<FolderListItem>,
    val flashcardCount: Int,
    val saveStatus: SaveStatus,
    val hasUnsavedChanges: Boolean,
    val shouldCloseEditor: Boolean,
    val error: DomainError?,
) {
    val wordCount: Int
        get() = content.split(whitespace).count { it.isNotEmpty() }

    val characterCount: Int
        get() = content.length

    companion object {
        private val whitespace = Regex("\\s+")

        fun initial(noteId: NoteId): NoteEditorUiState = NoteEditorUiState(
            noteId = noteId,
            isLoading = true,
            isNoteMissing = false,
            title = "",
            content = "",
            folderId = null,
            isPinned = false,
            isInTrash = false,
            availableFolders = emptyList(),
            flashcardCount = 0,
            saveStatus = SaveStatus.IDLE,
            hasUnsavedChanges = false,
            shouldCloseEditor = false,
            error = null,
        )
    }
}
