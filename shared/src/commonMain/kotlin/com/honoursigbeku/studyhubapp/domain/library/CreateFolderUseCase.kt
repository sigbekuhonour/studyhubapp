package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map
import kotlinx.coroutines.flow.first

class CreateFolderUseCase(
    private val folderRepository: FolderRepository,
    private val idGenerator: IdGenerator,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(rawName: String, accentKey: String? = null): DomainResult<Folder> =
        FolderName.create(rawName)
            .flatMap { name -> folderRepository.ensureNameAvailable(name) }
            .flatMap { name -> persistNewFolder(name, accentKey) }

    private suspend fun persistNewFolder(name: FolderName, accentKey: String?): DomainResult<Folder> {
        val folder = Folder.custom(
            id = FolderId(idGenerator.generate()),
            name = name,
            sortOrder = nextCustomSortOrder(),
            createdAt = clockProvider.now(),
            accentKey = accentKey,
        )
        return folderRepository.createFolder(folder).map { folder }
    }

    private suspend fun nextCustomSortOrder(): Int =
        folderRepository.observeFolderSummaries().first()
            .map { it.folder }
            .filter { it.type == FolderType.CUSTOM }
            .maxOfOrNull { it.sortOrder + 1 }
            ?: FolderSortOrders.FIRST_CUSTOM
}
