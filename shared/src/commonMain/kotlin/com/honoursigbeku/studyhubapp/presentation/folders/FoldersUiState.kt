package com.honoursigbeku.studyhubapp.presentation.folders

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference

data class FolderListItem(
    val id: FolderId,
    val name: String,
    val type: FolderType,
    val accentKey: String?,
    val noteCount: Int,
    val flashcardCount: Int,
) {
    val isSystemFolder: Boolean
        get() = type != FolderType.CUSTOM
}

data class FoldersUiState(
    val isLoading: Boolean,
    val quickAccessFolders: List<FolderListItem>,
    val customFolders: List<FolderListItem>,
    val searchQuery: String,
    val themePreference: ThemePreference,
    val error: DomainError?,
) {
    companion object {
        fun initial(): FoldersUiState = FoldersUiState(
            isLoading = true,
            quickAccessFolders = emptyList(),
            customFolders = emptyList(),
            searchQuery = "",
            themePreference = ThemePreference.SYSTEM,
            error = null,
        )
    }
}

internal fun FolderSummary.toFolderListItem(): FolderListItem = FolderListItem(
    id = folder.id,
    name = folder.name.value,
    type = folder.type,
    accentKey = folder.accentKey,
    noteCount = noteCount,
    flashcardCount = flashcardCount,
)
