package com.honoursigbeku.studyhubapp.presentation

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.fakes.FakeNoteRepository
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

class StubWorkspaceRepository(private val settings: Flow<WorkspaceSettings?>) : WorkspaceRepository {
    override fun observeSettings(): Flow<WorkspaceSettings?> = settings

    override suspend fun updateThemePreference(preference: ThemePreference): DomainResult<Unit> =
        DomainResult.Success(Unit)

    override suspend fun completeOnboarding(
        starterFolders: List<Folder>,
        systemFolders: List<Folder>,
        themePreference: ThemePreference,
        completedAt: Instant,
    ): DomainResult<Unit> = DomainResult.Success(Unit)
}

class GatedNoteRepository(private val delegate: FakeNoteRepository) : NoteRepository by delegate {
    var writeGate: CompletableDeferred<Unit>? = null

    override suspend fun upsertNote(note: Note): DomainResult<Unit> {
        writeGate?.await()
        return delegate.upsertNote(note)
    }
}

fun Note.updatedAtMilliseconds(epochMilliseconds: Long): Note =
    copy(updatedAt = Instant.fromEpochMilliseconds(epochMilliseconds))
