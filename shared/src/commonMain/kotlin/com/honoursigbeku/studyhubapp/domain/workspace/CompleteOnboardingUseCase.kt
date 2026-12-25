package com.honoursigbeku.studyhubapp.domain.workspace

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.allOrFirstFailure
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderSortOrders
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import kotlin.time.Instant

class CompleteOnboardingUseCase(
    private val workspaceRepository: WorkspaceRepository,
    private val idGenerator: IdGenerator,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        starterFolderNames: List<String>,
        themePreference: ThemePreference,
    ): DomainResult<Unit> {
        val completedAt = clockProvider.now()
        return starterFolderNames.map(FolderName::create)
            .allOrFirstFailure()
            .map(::withoutDuplicatesOrReservedNames)
            .flatMap { names ->
                buildSystemFolders(completedAt).flatMap { systemFolders ->
                    workspaceRepository.completeOnboarding(
                        starterFolders = buildStarterFolders(names, completedAt),
                        systemFolders = systemFolders,
                        themePreference = themePreference,
                        completedAt = completedAt,
                    )
                }
            }
    }

    private fun withoutDuplicatesOrReservedNames(names: List<FolderName>): List<FolderName> {
        val reservedKeys = setOf(SystemFolderNames.QUICK_NOTES, SystemFolderNames.TRASH).map(::comparisonKey)
        return names
            .distinctBy { comparisonKey(it.value) }
            .filterNot { comparisonKey(it.value) in reservedKeys }
    }

    private fun comparisonKey(name: String): String = name.lowercase()

    private fun buildStarterFolders(names: List<FolderName>, createdAt: Instant): List<Folder> =
        names.mapIndexed { index, name ->
            Folder.custom(
                id = FolderId(idGenerator.generate()),
                name = name,
                sortOrder = FolderSortOrders.FIRST_CUSTOM + index,
                createdAt = createdAt,
            )
        }

    private fun buildSystemFolders(createdAt: Instant): DomainResult<List<Folder>> = listOf(
        buildSystemFolder(
            id = SystemFolderIds.quickNotesFolderId,
            rawName = SystemFolderNames.QUICK_NOTES,
            type = FolderType.QUICK_NOTES,
            sortOrder = FolderSortOrders.QUICK_NOTES,
            createdAt = createdAt,
        ),
        buildSystemFolder(
            id = SystemFolderIds.trashFolderId,
            rawName = SystemFolderNames.TRASH,
            type = FolderType.TRASH,
            sortOrder = FolderSortOrders.TRASH,
            createdAt = createdAt,
        ),
    ).allOrFirstFailure()

    private fun buildSystemFolder(
        id: FolderId,
        rawName: String,
        type: FolderType,
        sortOrder: Int,
        createdAt: Instant,
    ): DomainResult<Folder> = FolderName.create(rawName).map { name ->
        Folder(
            id = id,
            name = name,
            type = type,
            sortOrder = sortOrder,
            createdAt = createdAt,
            updatedAt = createdAt,
        )
    }
}
