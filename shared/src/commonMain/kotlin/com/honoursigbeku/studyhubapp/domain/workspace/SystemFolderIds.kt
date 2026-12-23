package com.honoursigbeku.studyhubapp.domain.workspace

import com.honoursigbeku.studyhubapp.domain.library.FolderId

object SystemFolderIds {
    const val QUICK_NOTES = "system-quick-notes"
    const val TRASH = "system-trash"

    val quickNotesFolderId: FolderId = FolderId(QUICK_NOTES)
    val trashFolderId: FolderId = FolderId(TRASH)
}

object SystemFolderNames {
    const val QUICK_NOTES = "Quick Notes"
    const val TRASH = "Trash"
}
