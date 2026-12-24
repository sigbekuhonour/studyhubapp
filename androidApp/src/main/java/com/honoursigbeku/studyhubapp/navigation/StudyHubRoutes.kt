package com.honoursigbeku.studyhubapp.navigation

import kotlinx.serialization.Serializable

@Serializable
data object FoldersRoute

@Serializable
data class NoteListRoute(
    val folderId: String,
)

@Serializable
data class NoteEditorRoute(
    val noteId: String,
)

@Serializable
data class FlashcardsRoute(
    val noteId: String,
)
