package com.honoursigbeku.studyhubapp.domain.workspace

import kotlin.time.Instant

data class WorkspaceSettings(
    val hasCompletedOnboarding: Boolean,
    val themePreference: ThemePreference,
    val createdAt: Instant,
)
