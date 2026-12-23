package com.honoursigbeku.studyhubapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspace_settings")
data class WorkspaceSettingsEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val hasCompletedOnboarding: Boolean,
    val themePreference: String,
    val createdAtEpochMillis: Long,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
