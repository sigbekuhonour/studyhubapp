package com.honoursigbeku.studyhubapp.domain.common

internal fun trimNonBlank(raw: String, blankError: DomainError): DomainResult<String> {
    val trimmed = raw.trim()
    return if (trimmed.isEmpty()) DomainResult.Failure(blankError) else DomainResult.Success(trimmed)
}
