package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.dao.WorkspaceSettingsDao
import com.honoursigbeku.studyhubapp.data.mapper.FolderEntityMapper
import com.honoursigbeku.studyhubapp.data.mapper.WorkspaceSettingsEntityMapper
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

class OfflineWorkspaceRepository(
    private val workspaceSettingsDao: WorkspaceSettingsDao,
) : WorkspaceRepository {

    override fun observeSettings(): Flow<WorkspaceSettings?> =
        workspaceSettingsDao.observeSettings().map { entity ->
            entity?.let { unwrapOrThrowStorageException(WorkspaceSettingsEntityMapper.toDomain(it)) }
        }

    override suspend fun updateThemePreference(preference: ThemePreference): DomainResult<Unit> =
        runStorageOperation {
            workspaceSettingsDao.updateThemePreference(themePreference = preference.name)
            DomainResult.Success(Unit)
        }

    override suspend fun completeOnboarding(
        starterFolders: List<Folder>,
        systemFolders: List<Folder>,
        themePreference: ThemePreference,
        completedAt: Instant,
    ): DomainResult<Unit> = runStorageOperation {
        val settingsEntity = WorkspaceSettingsEntityMapper.toEntity(
            WorkspaceSettings(
                hasCompletedOnboarding = true,
                themePreference = themePreference,
                createdAt = completedAt,
            ),
        )
        val folderEntities = (systemFolders + starterFolders).map(FolderEntityMapper::toEntity)
        workspaceSettingsDao.completeOnboarding(
            settings = settingsEntity,
            folders = folderEntities,
        )
        DomainResult.Success(Unit)
    }
}
