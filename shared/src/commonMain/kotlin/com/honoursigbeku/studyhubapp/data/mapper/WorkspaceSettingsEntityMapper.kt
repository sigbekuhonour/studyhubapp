package com.honoursigbeku.studyhubapp.data.mapper

import com.honoursigbeku.studyhubapp.data.entity.WorkspaceSettingsEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlin.time.Instant

object WorkspaceSettingsEntityMapper {
    fun toEntity(settings: WorkspaceSettings): WorkspaceSettingsEntity = WorkspaceSettingsEntity(
        id = WorkspaceSettingsEntity.SINGLETON_ID,
        hasCompletedOnboarding = settings.hasCompletedOnboarding,
        themePreference = settings.themePreference.name,
        createdAtEpochMillis = settings.createdAt.toEpochMilliseconds(),
    )

    fun toDomain(entity: WorkspaceSettingsEntity): DomainResult<WorkspaceSettings> =
        parseThemePreference(entity.themePreference).map { preference ->
            WorkspaceSettings(
                hasCompletedOnboarding = entity.hasCompletedOnboarding,
                themePreference = preference,
                createdAt = Instant.fromEpochMilliseconds(entity.createdAtEpochMillis),
            )
        }

    private fun parseThemePreference(rawPreference: String): DomainResult<ThemePreference> {
        val matchingPreference = ThemePreference.entries.firstOrNull { it.name == rawPreference }
        return if (matchingPreference != null) {
            DomainResult.Success(matchingPreference)
        } else {
            DomainResult.Failure(
                DomainError.StorageError("Invalid stored theme preference: $rawPreference"),
            )
        }
    }
}
