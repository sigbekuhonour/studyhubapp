package com.honoursigbeku.studyhubapp.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.honoursigbeku.studyhubapp.data.dao.FlashcardDao
import com.honoursigbeku.studyhubapp.data.dao.FolderDao
import com.honoursigbeku.studyhubapp.data.dao.NoteDao
import com.honoursigbeku.studyhubapp.data.dao.WorkspaceSettingsDao
import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.data.entity.NoteEntity
import com.honoursigbeku.studyhubapp.data.entity.WorkspaceSettingsEntity

@Database(
    entities = [
        WorkspaceSettingsEntity::class,
        FolderEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(StudyHubDatabaseConstructor::class)
abstract class StudyHubDatabase : RoomDatabase() {
    abstract fun workspaceSettingsDao(): WorkspaceSettingsDao
    abstract fun folderDao(): FolderDao
    abstract fun noteDao(): NoteDao
    abstract fun flashcardDao(): FlashcardDao
}

@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object StudyHubDatabaseConstructor : RoomDatabaseConstructor<StudyHubDatabase> {
    override fun initialize(): StudyHubDatabase
}
