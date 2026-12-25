package com.honoursigbeku.studyhubapp.presentation.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.di.library.usecases.LibraryUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.presentation.common.launchDomainOperation
import com.honoursigbeku.studyhubapp.presentation.common.reportErrorsTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FoldersViewModel(
    private val folderRepository: FolderRepository,
    private val workspaceRepository: WorkspaceRepository,
    private val libraryUseCases: LibraryUseCases,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(FoldersUiState.initial())
    val uiState: StateFlow<FoldersUiState> = mutableUiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    init {
        observeFolders()
        observeThemePreference()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        mutableUiState.update { it.copy(searchQuery = query) }
    }

    fun createFolder(name: String) {
        createFolder(name = name, accentKey = null)
    }

    fun createFolder(name: String, accentKey: String?) {
        performAction { libraryUseCases.createFolder(name, accentKey) }
    }

    fun renameFolder(folderId: FolderId, newName: String) {
        performAction { libraryUseCases.renameFolder(folderId, newName) }
    }

    fun deleteFolder(folderId: FolderId) {
        performAction { libraryUseCases.deleteFolder(folderId) }
    }

    fun updateThemePreference(preference: ThemePreference) {
        performAction { workspaceRepository.updateThemePreference(preference) }
    }

    fun dismissError() {
        mutableUiState.update { it.copy(error = null) }
    }

    private fun observeFolders() {
        viewModelScope.launch {
            combine(folderRepository.observeFolderSummaries(), searchQuery, ::matchingFolderItems)
                .reportErrorsTo(::showError)
                .collect { folderItems -> showFolderItems(folderItems) }
        }
    }

    private fun observeThemePreference() {
        viewModelScope.launch {
            workspaceRepository.observeSettings()
                .reportErrorsTo(::showError)
                .collect { settings ->
                    val preference = settings?.themePreference ?: ThemePreference.SYSTEM
                    mutableUiState.update { it.copy(themePreference = preference) }
                }
        }
    }

    private fun matchingFolderItems(summaries: List<FolderSummary>, query: String): List<FolderListItem> =
        summaries
            .sortedBy { it.folder.sortOrder }
            .map { it.toFolderListItem() }
            .filter { item -> item.name.contains(query.trim(), ignoreCase = true) }

    private fun showFolderItems(folderItems: List<FolderListItem>) {
        val (quickAccessFolders, customFolders) = folderItems.partition { it.id in quickAccessFolderIds }
        mutableUiState.update { state ->
            state.copy(isLoading = false, quickAccessFolders = quickAccessFolders, customFolders = customFolders)
        }
    }

    private fun <T> performAction(operation: suspend () -> DomainResult<T>) {
        viewModelScope.launchDomainOperation(operation = operation, onFailure = ::showError)
    }

    private fun showError(error: DomainError) {
        mutableUiState.update { it.copy(isLoading = false, error = error) }
    }

    private companion object {
        val quickAccessFolderIds: Set<FolderId> = setOf(SystemFolderIds.quickNotesFolderId, SystemFolderIds.trashFolderId)
    }
}
