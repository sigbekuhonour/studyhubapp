package com.honoursigbeku.studyhubapp.domain.flashcard

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.common.trimNonBlank
import kotlin.jvm.JvmInline

@JvmInline
value class FlashcardId(val value: String)

@JvmInline
value class CardPrompt private constructor(val value: String) {
    companion object {
        fun create(raw: String): DomainResult<CardPrompt> =
            trimNonBlank(raw, DomainError.ValidationError.BlankCardPrompt).map(::CardPrompt)
    }
}

@JvmInline
value class CardAnswer private constructor(val value: String) {
    companion object {
        fun create(raw: String): DomainResult<CardAnswer> =
            trimNonBlank(raw, DomainError.ValidationError.BlankCardAnswer).map(::CardAnswer)
    }
}
