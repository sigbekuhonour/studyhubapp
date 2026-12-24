package com.honoursigbeku.studyhubapp.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.di.flashcard.usecases.FlashcardUseCases
import com.honoursigbeku.studyhubapp.di.note.usecases.NoteUseCases
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import com.honoursigbeku.studyhubapp.presentation.common.launchDomainOperation
import com.honoursigbeku.studyhubapp.presentation.common.reportErrorsTo
import com.honoursigbeku.studyhubapp.presentation.common.runDomainOperation
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.presentation.folders.toFolderListItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class NoteEditorViewModel(
    private val noteId: NoteId,
    private val noteRepository: NoteRepository,
    private val folderRepository: FolderRepository,
    private val flashcardRepository: FlashcardRepository,
    private val noteUseCases: NoteUseCases,
    private val flashcardUseCases: FlashcardUseCases,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(NoteEditorUiState.initial(noteId))
    val uiState: StateFlow<NoteEditorUiState> = mutableUiState.asStateFlow()

    private val flushScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val saveMutex = Mutex()
    private var lastSavedDraft: NoteDraft? = null
    private var pendingSaveJob: Job? = null

    init {
        observeNote()
        observeAvailableFolders()
        observeFlashcardCount()
    }

    fun updateTitle(value: String) {
        updateDraft { state -> state.copy(title = value) }
    }

    fun updateContent(value: String) {
        updateDraft { state -> state.copy(content = value) }
    }

    fun flushPendingSave() {
        flushScope.launch {
            withContext(NonCancellable) {
                saveMutex.withLock { saveImmediatelyLocked() }
            }
        }
    }

    fun togglePin() {
        launchAfterSaving(
            operation = { noteUseCases.togglePinNote(noteId) },
            onSuccess = {},
        )
    }

    fun moveToFolder(targetFolderId: FolderId) {
        launchAfterSaving(
            operation = { noteUseCases.moveNoteToFolder(noteId, targetFolderId) },
            onSuccess = {},
        )
    }

    fun moveToTrash() {
        launchAfterSaving(
            operation = { noteUseCases.moveNoteToTrash(noteId) },
            onSuccess = { mutableUiState.update { it.copy(shouldCloseEditor = true) } },
        )
    }

    fun quickAddFlashcard(prompt: String, answer: String) {
        viewModelScope.launchDomainOperation(
            operation = { flashcardUseCases.createFlashcard(noteId, prompt, answer) },
            onFailure = ::showError,
        )
    }

    fun dismissError() {
        mutableUiState.update { it.copy(error = null) }
    }

    override fun onCleared() {
        flushPendingSave()
        super.onCleared()
    }

    private fun observeNote() {
        viewModelScope.launch {
            noteRepository.observeNoteById(noteId)
                .reportErrorsTo(::showError)
                .collect { note -> applyStoredNote(note) }
        }
    }

    private fun observeAvailableFolders() {
        viewModelScope.launch {
            folderRepository.observeFolderSummaries()
                .map(::foldersAcceptingNotes)
                .reportErrorsTo(::showError)
                .collect { folders -> mutableUiState.update { it.copy(availableFolders = folders) } }
        }
    }

    private fun observeFlashcardCount() {
        viewModelScope.launch {
            flashcardRepository.observeFlashcardCount(noteId)
                .reportErrorsTo(::showError)
                .collect { count -> mutableUiState.update { it.copy(flashcardCount = count) } }
        }
    }

    private fun foldersAcceptingNotes(summaries: List<FolderSummary>): List<FolderListItem> =
        summaries
            .filter { it.folder.id != SystemFolderIds.trashFolderId }
            .sortedBy { it.folder.sortOrder }
            .map { it.toFolderListItem() }

    private fun applyStoredNote(note: Note?) {
        if (note == null) {
            mutableUiState.update { it.copy(isLoading = false, isNoteMissing = true) }
            return
        }
        val isFirstLoad = lastSavedDraft == null
        if (isFirstLoad) lastSavedDraft = NoteDraft(title = note.title, content = note.content)
        mutableUiState.update { state ->
            val withMetadata = state.copy(
                isLoading = false,
                isNoteMissing = false,
                folderId = note.folderId,
                isPinned = note.isPinned,
                isInTrash = note.isInTrash,
            )
            if (isFirstLoad) withMetadata.copy(title = note.title, content = note.content) else withMetadata
        }
    }

    private fun updateDraft(transform: (NoteEditorUiState) -> NoteEditorUiState) {
        val savedDraft = lastSavedDraft ?: return
        mutableUiState.update { state ->
            val edited = transform(state)
            edited.copy(saveStatus = SaveStatus.IDLE, hasUnsavedChanges = edited.draft() != savedDraft)
        }
        scheduleSave()
    }

    private fun scheduleSave() {
        pendingSaveJob?.cancel()
        pendingSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY)
            withContext(NonCancellable) { saveDraft() }
        }
    }

    private suspend fun saveImmediatelyLocked(): Boolean {
        pendingSaveJob?.cancel()
        pendingSaveJob = null
        return saveDraftLocked()
    }

    private suspend fun saveDraft(): Boolean = saveMutex.withLock {
        saveDraftLocked()
    }

    private suspend fun saveDraftLocked(): Boolean {
        val draft = mutableUiState.value.draft()
        if (lastSavedDraft == null || draft == lastSavedDraft) return true
        mutableUiState.update { it.copy(saveStatus = SaveStatus.SAVING) }
        return when (val result = runDomainOperation { noteUseCases.saveNote(noteId, draft.title, draft.content) }) {
            is DomainResult.Success -> {
                markSaved(draft)
                true
            }
            is DomainResult.Failure -> {
                mutableUiState.update { it.copy(saveStatus = SaveStatus.ERROR, error = result.error) }
                false
            }
        }
    }

    private fun markSaved(draft: NoteDraft) {
        lastSavedDraft = draft
        mutableUiState.update { state ->
            val hasNewerEdits = state.draft() != draft
            state.copy(
                saveStatus = if (hasNewerEdits) SaveStatus.IDLE else SaveStatus.SAVED,
                hasUnsavedChanges = hasNewerEdits,
            )
        }
    }

    private fun <T> launchAfterSaving(operation: suspend () -> DomainResult<T>, onSuccess: (T) -> Unit) {
        viewModelScope.launch {
            saveMutex.withLock {
                if (!saveImmediatelyLocked()) return@withLock
                when (val result = runDomainOperation(operation)) {
                    is DomainResult.Success -> onSuccess(result.value)
                    is DomainResult.Failure -> showError(result.error)
                }
            }
        }
    }

    private fun showError(error: DomainError) {
        mutableUiState.update { it.copy(isLoading = false, error = error) }
    }

    private fun NoteEditorUiState.draft(): NoteDraft = NoteDraft(title = title, content = content)

    private data class NoteDraft(val title: String, val content: String)

    private companion object {
        val AUTO_SAVE_DELAY = 500.milliseconds
    }
}
