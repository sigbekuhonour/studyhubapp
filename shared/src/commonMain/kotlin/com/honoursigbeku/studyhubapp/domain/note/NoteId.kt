package com.honoursigbeku.studyhubapp.domain.note

import kotlin.jvm.JvmInline

@JvmInline
value class NoteId(val value: String)

enum class NoteSortOrder {
    UPDATED_DESC,
    TITLE_ASC,
}
