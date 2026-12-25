package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.trimNonBlank
import kotlin.jvm.JvmInline

@JvmInline
value class FolderName private constructor(val value: String) {

    companion object {
        const val MAX_LENGTH = 60

        fun create(raw: String): DomainResult<FolderName> =
            trimNonBlank(raw, DomainError.ValidationError.BlankFolderName)
                .flatMap(::requireWithinMaxLength)

        private fun requireWithinMaxLength(trimmed: String): DomainResult<FolderName> =
            if (trimmed.length > MAX_LENGTH) {
                DomainResult.Failure(DomainError.ValidationError.FolderNameTooLong)
            } else {
                DomainResult.Success(FolderName(trimmed))
            }
    }
}
