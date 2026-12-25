package com.honoursigbeku.studyhubapp.domain.common

sealed interface DomainResult<out T> {
    data class Success<out T>(val value: T) : DomainResult<T>
    data class Failure(val error: DomainError) : DomainResult<Nothing>
}

inline fun <T, R> DomainResult<T>.map(transform: (T) -> R): DomainResult<R> = when (this) {
    is DomainResult.Success -> DomainResult.Success(transform(value))
    is DomainResult.Failure -> this
}

inline fun <T, R> DomainResult<T>.flatMap(transform: (T) -> DomainResult<R>): DomainResult<R> =
    when (this) {
        is DomainResult.Success -> transform(value)
        is DomainResult.Failure -> this
    }

fun <T> DomainResult<T>.getOrNull(): T? = when (this) {
    is DomainResult.Success -> value
    is DomainResult.Failure -> null
}

fun DomainResult<*>.errorOrNull(): DomainError? = when (this) {
    is DomainResult.Success -> null
    is DomainResult.Failure -> error
}

fun <T : Any> DomainResult<T?>.failIfNull(error: DomainError): DomainResult<T> = flatMap { value ->
    if (value == null) DomainResult.Failure(error) else DomainResult.Success(value)
}

fun <T> List<DomainResult<T>>.allOrFirstFailure(): DomainResult<List<T>> {
    val values = mutableListOf<T>()
    for (result in this) {
        when (result) {
            is DomainResult.Success -> values.add(result.value)
            is DomainResult.Failure -> return result
        }
    }
    return DomainResult.Success(values)
}
