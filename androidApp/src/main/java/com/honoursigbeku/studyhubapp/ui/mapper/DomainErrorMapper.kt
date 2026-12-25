package com.honoursigbeku.studyhubapp.ui.mapper

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.common.DomainError

@Composable
fun DomainError.toUserMessage(): String = when (this) {
    DomainError.ValidationError.BlankFolderName -> stringResource(R.string.error_blank_folder_name)
    DomainError.ValidationError.FolderNameTooLong -> stringResource(R.string.error_folder_name_too_long)
    DomainError.ValidationError.DuplicateFolderName -> stringResource(R.string.error_duplicate_folder_name)
    DomainError.ValidationError.BlankCardPrompt -> stringResource(R.string.error_blank_card_prompt)
    DomainError.ValidationError.BlankCardAnswer -> stringResource(R.string.error_blank_card_answer)
    DomainError.RuleViolation.SystemFolderProtected -> stringResource(R.string.error_system_folder_protected)
    DomainError.RuleViolation.NoteNotFound -> stringResource(R.string.error_note_not_found)
    DomainError.RuleViolation.FolderNotFound -> stringResource(R.string.error_folder_not_found)
    DomainError.RuleViolation.FlashcardNotFound -> stringResource(R.string.error_flashcard_not_found)
    is DomainError.StorageError -> stringResource(R.string.error_storage_failure)
}
