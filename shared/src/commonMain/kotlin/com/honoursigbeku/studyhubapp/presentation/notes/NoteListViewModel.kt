package com.honoursigbeku.studyhubapp.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.note.NoteSummary
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.common.launchDomainOperation
import com.honoursigbeku.studyhubapp.presentation.common.reportErrorsTo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoteListViewModel(
    private val folderId: FolderId,
    private val folderRepository: FolderRepository,
    private val noteRepository: NoteRepository,
    private val noteUseCases: NoteUseCases,
) : ViewModel() {

    private val isTrash: Boolean = folderId == SystemFolderIds.trashFolderId

    private val mutableUiState = MutableStateFlow(NoteListUiState.initial(folderId = folderId, isTrash = isTrash))
    val uiState: StateFlow<NoteListUiState> = mutableUiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(NoteSortOrder.UPDATED_DESC)

    init {
        observeFolderName()
        observeNotes()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        mutableUiState.update { it.copy(searchQuery = query) }
    }

    fun selectSortOrder(sortOrder: NoteSortOrder) {
        this.sortOrder.value = sortOrder
        mutableUiState.update { it.copy(sortOrder = sortOrder) }
    }

    fun toggleSortOrder() {
        val nextSortOrder = when (sortOrder.value) {
            NoteSortOrder.UPDATED_DESC -> NoteSortOrder.TITLE_ASC
            NoteSortOrder.TITLE_ASC -> NoteSortOrder.UPDATED_DESC
        }
        selectSortOrder(nextSortOrder)
    }

    fun togglePin(noteId: NoteId) {
        performAction { noteUseCases.togglePinNote(noteId) }
    }

    fun moveToTrash(noteId: NoteId) {
        performAction { noteUseCases.moveNoteToTrash(noteId) }
    }

    fun restoreNote(noteId: NoteId) {
        performAction { noteUseCases.restoreNote(noteId) }
    }

    fun deletePermanently(noteId: NoteId) {
        performAction { noteUseCases.deleteNotePermanently(noteId) }
    }

    fun emptyTrash() {
        performAction { noteUseCases.emptyTrash() }
    }

    fun createNote() {
        val wasCreatingNote = mutableUiState.getAndUpdate { it.copy(isCreatingNote = true) }.isCreatingNote
        if (wasCreatingNote) return
        viewModelScope.launchDomainOperation(
            operation = { noteUseCases.createNote(folderId = folderId, title = "", content = "") },
            onFailure = { error ->
                mutableUiState.update { it.copy(isCreatingNote = false) }
                showError(error)
            },
            onSuccess = { note ->
                mutableUiState.update { it.copy(isCreatingNote = false, pendingNavigationNoteId = note.id) }
            },
        )
    }

    fun consumePendingNavigationNoteId() {
        mutableUiState.update { it.copy(pendingNavigationNoteId = null) }
    }

    fun dismissError() {
        mutableUiState.update { it.copy(error = null) }
    }

    private fun observeFolderName() {
        viewModelScope.launch {
            folderRepository.observeFolderSummaries()
                .map { summaries -> summaries.firstOrNull { it.folder.id == folderId }?.folder?.name?.value.orEmpty() }
                .reportErrorsTo(::showError)
                .collect { folderName -> mutableUiState.update { it.copy(folderName = folderName) } }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeNotes() {
        viewModelScope.launch {
            combine(searchQuery, sortOrder) { query, order -> query to order }
                .flatMapLatest { (query, order) -> notesMatching(query, order).map { sortedForDisplay(it, order) } }
                .reportErrorsTo(::showError)
                .collect { notes -> mutableUiState.update { it.copy(isLoading = false, notes = notes) } }
        }
    }

    private fun notesMatching(query: String, order: NoteSortOrder): Flow<List<NoteSummary>> =
        if (isTrash) {
            noteRepository.observeTrashNotes(searchQuery = query)
        } else {
            noteRepository.observeNotesInFolder(folderId = folderId, searchQuery = query, sortOrder = order)
        }

    private fun sortedForDisplay(summaries: List<NoteSummary>, order: NoteSortOrder): List<NoteListItem> =
        summaries
            .sortedWith(compareByDescending<NoteSummary> { it.note.isPinned }.then(comparatorFor(order)))
            .map { it.toNoteListItem() }

    private fun comparatorFor(order: NoteSortOrder): Comparator<NoteSummary> = when (order) {
        NoteSortOrder.UPDATED_DESC -> compareByDescending { it.note.updatedAt }
        NoteSortOrder.TITLE_ASC -> compareBy { it.note.title.lowercase() }
    }

    private fun <T> performAction(operation: suspend () -> DomainResult<T>) {
        viewModelScope.launchDomainOperation(operation = operation, onFailure = ::showError)
    }

    private fun showError(error: DomainError) {
        mutableUiState.update { it.copy(isLoading = false, error = error) }
    }
}
