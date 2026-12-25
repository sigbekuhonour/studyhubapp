package com.honoursigbeku.studyhubapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.data.entity.WorkspaceSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceSettingsDao {
    @Query("SELECT * FROM workspace_settings WHERE id = :id LIMIT 1")
    fun observeSettings(id: Int = WorkspaceSettingsEntity.SINGLETON_ID): Flow<WorkspaceSettingsEntity?>

    @Query("SELECT * FROM workspace_settings WHERE id = :id LIMIT 1")
    suspend fun getSettings(id: Int = WorkspaceSettingsEntity.SINGLETON_ID): WorkspaceSettingsEntity?

    @Upsert
    suspend fun upsertSettings(settings: WorkspaceSettingsEntity)

    @Query("UPDATE workspace_settings SET themePreference = :themePreference WHERE id = :id")
    suspend fun updateThemePreference(
        themePreference: String,
        id: Int = WorkspaceSettingsEntity.SINGLETON_ID,
    )

    @Upsert
    suspend fun upsertFolders(folders: List<FolderEntity>)

    @Transaction
    suspend fun completeOnboarding(
        settings: WorkspaceSettingsEntity,
        folders: List<FolderEntity>,
    ) {
        upsertFolders(folders)
        upsertSettings(settings)
    }
}
