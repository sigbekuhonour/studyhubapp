package com.honoursigbeku.studyhubapp.domain.library

import kotlin.jvm.JvmInline

@JvmInline
value class FolderId(val value: String)

enum class FolderType {
    QUICK_NOTES,
    CUSTOM,
    TRASH,
}

object FolderSortOrders {
    const val QUICK_NOTES = 0
    const val FIRST_CUSTOM = 1
    const val TRASH = Int.MAX_VALUE
}
