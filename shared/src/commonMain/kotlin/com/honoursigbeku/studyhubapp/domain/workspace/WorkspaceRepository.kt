package com.honoursigbeku.studyhubapp.domain.workspace

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.Folder
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface WorkspaceRepository {
    fun observeSettings(): Flow<WorkspaceSettings?>

    suspend fun updateThemePreference(preference: ThemePreference): DomainResult<Unit>

    suspend fun completeOnboarding(
        starterFolders: List<Folder>,
        systemFolders: List<Folder>,
        themePreference: ThemePreference,
        completedAt: Instant,
    ): DomainResult<Unit>
}
