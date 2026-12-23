package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

class FakeFolderRepository(
    private val noteRepository: FakeNoteRepository = FakeNoteRepository(),
) : FolderRepository {
    private val foldersById = MutableStateFlow<Map<FolderId, Folder>>(emptyMap())
    val storageFailureSwitch = StorageFailureSwitch()

    fun seed(vararg folders: Folder) {
        foldersById.update { current -> current + folders.associateBy { it.id } }
    }

    fun storedFolder(folderId: FolderId): Folder? = foldersById.value[folderId]

    override fun observeFolderSummaries(): Flow<List<FolderSummary>> = foldersById.map { folders ->
        folders.values
            .sortedBy { it.sortOrder }
            .map { folder -> FolderSummary(folder = folder, noteCount = noteCountIn(folder.id), flashcardCount = 0) }
    }

    override suspend fun getFolderById(folderId: FolderId): DomainResult<Folder?> =
        DomainResult.Success(foldersById.value[folderId])

    override suspend fun existsByName(name: FolderName, excludingFolderId: FolderId?): DomainResult<Boolean> =
        DomainResult.Success(
            foldersById.value.values.any { folder ->
                folder.id != excludingFolderId && folder.name.value.equals(name.value, ignoreCase = true)
            },
        )

    override suspend fun createFolder(folder: Folder): DomainResult<Unit> = storageFailureSwitch.runWrite {
        foldersById.update { current -> current + (folder.id to folder) }
    }

    override suspend fun updateFolder(folder: Folder): DomainResult<Unit> = storageFailureSwitch.runWrite {
        foldersById.update { current -> current + (folder.id to folder) }
    }

    override suspend fun deleteCustomFolderMovingNotesToTrash(
        folderId: FolderId,
        trashFolderId: FolderId,
        deletedAt: Instant,
    ): DomainResult<Unit> = storageFailureSwitch.runWrite {
        noteRepository.moveNotesInFolderToTrash(folderId, trashFolderId, deletedAt)
        foldersById.update { current -> current - folderId }
    }

    private fun noteCountIn(folderId: FolderId): Int = noteRepository.allNotes.count { it.folderId == folderId }
}
