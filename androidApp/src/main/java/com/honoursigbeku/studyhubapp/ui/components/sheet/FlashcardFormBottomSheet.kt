package com.honoursigbeku.studyhubapp.ui.components.sheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.ui.components.button.EditorialSheetActions
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun FlashcardFormBottomSheet(
    title: String,
    confirmLabel: String,
    onConfirm: (prompt: String, answer: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialPrompt: String = "",
    initialAnswer: String = "",
) {
    val dimensions = StudyHubTheme.dimensions
    var promptInput by rememberSaveable(initialPrompt, initialAnswer) { mutableStateOf(initialPrompt) }
    var answerInput by rememberSaveable(initialPrompt, initialAnswer) { mutableStateOf(initialAnswer) }
    val canSave = promptInput.isNotBlank() && answerInput.isNotBlank()

    EditorialModalBottomSheet(
        title = title,
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = promptInput,
            onValueChange = { promptInput = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensions.radiusMd),
            label = { Text(stringResource(R.string.flashcards_prompt_label)) },
            placeholder = { Text(stringResource(R.string.flashcards_prompt_placeholder)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        OutlinedTextField(
            value = answerInput,
            onValueChange = { answerInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensions.quickAccessCardMinHeight),
            shape = RoundedCornerShape(dimensions.radiusMd),
            label = { Text(stringResource(R.string.flashcards_answer_label)) },
            placeholder = { Text(stringResource(R.string.flashcards_answer_placeholder)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
            ),
        )

        EditorialSheetActions(
            confirmLabel = confirmLabel,
            onConfirm = { onConfirm(promptInput, answerInput) },
            onDismiss = onDismiss,
            isConfirmEnabled = canSave,
        )
    }
}
