package com.honoursigbeku.studyhubapp.domain.common

sealed interface DomainError {

    sealed interface ValidationError : DomainError {
        data object BlankFolderName : ValidationError
        data object FolderNameTooLong : ValidationError
        data object DuplicateFolderName : ValidationError
        data object BlankCardPrompt : ValidationError
        data object BlankCardAnswer : ValidationError
    }

    sealed interface RuleViolation : DomainError {
        data object SystemFolderProtected : RuleViolation
        data object NoteNotFound : RuleViolation
        data object FolderNotFound : RuleViolation
        data object FlashcardNotFound : RuleViolation
    }

    data class StorageError(val message: String) : DomainError
}
