package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

data class OnboardingCompletion(
    val starterFolders: List<Folder>,
    val systemFolders: List<Folder>,
    val themePreference: ThemePreference,
    val completedAt: Instant,
)

class FakeWorkspaceRepository : WorkspaceRepository {
    private val settings = MutableStateFlow<WorkspaceSettings?>(null)
    val storageFailureSwitch = StorageFailureSwitch()
    var lastCompletion: OnboardingCompletion? = null
        private set

    override fun observeSettings(): Flow<WorkspaceSettings?> = settings

    override suspend fun updateThemePreference(preference: ThemePreference): DomainResult<Unit> =
        storageFailureSwitch.runWrite {
            settings.update { current -> current?.copy(themePreference = preference) }
        }

    override suspend fun completeOnboarding(
        starterFolders: List<Folder>,
        systemFolders: List<Folder>,
        themePreference: ThemePreference,
        completedAt: Instant,
    ): DomainResult<Unit> = storageFailureSwitch.runWrite {
        lastCompletion = OnboardingCompletion(starterFolders, systemFolders, themePreference, completedAt)
        settings.value = WorkspaceSettings(
            hasCompletedOnboarding = true,
            themePreference = themePreference,
            createdAt = completedAt,
        )
    }
}
