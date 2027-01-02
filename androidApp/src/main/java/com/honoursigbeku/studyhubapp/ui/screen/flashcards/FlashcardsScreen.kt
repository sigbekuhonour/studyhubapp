package com.honoursigbeku.studyhubapp.ui.screen.flashcards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardItem
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardMode
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsUiState
import com.honoursigbeku.studyhubapp.ui.components.button.BackNavigationButton
import com.honoursigbeku.studyhubapp.ui.components.dialog.ConfirmationDialog
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialEmptyStateCard
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialLoadingBox
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.components.sheet.FlashcardFormBottomSheet
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

private sealed interface FlashcardSheetMode {
    data object Create : FlashcardSheetMode
    data class Edit(val card: FlashcardItem) : FlashcardSheetMode
}

@Composable
fun FlashcardsScreen(
    uiState: FlashcardsUiState,
    onNavigateBack: () -> Unit,
    onSelectMode: (FlashcardMode) -> Unit,
    onFlipCard: () -> Unit,
    onPreviousCard: () -> Unit,
    onNextCard: () -> Unit,
    onCreateFlashcard: (prompt: String, answer: String) -> Unit,
    onUpdateFlashcard: (FlashcardId, prompt: String, answer: String) -> Unit,
    onDeleteFlashcard: (FlashcardId) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    var activeSheetMode by remember { mutableStateOf<FlashcardSheetMode?>(null) }
    var cardPendingDeletion by remember { mutableStateOf<FlashcardItem?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FlashcardsTopBar(
                noteTitle = uiState.noteTitle,
                onNavigateBack = onNavigateBack,
                onAddCardClick = { activeSheetMode = FlashcardSheetMode.Create },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            FlashcardModeSegmentedToggle(
                selectedMode = uiState.mode,
                onSelectMode = onSelectMode,
                modifier = Modifier.padding(
                    horizontal = dimensions.spacingXxl,
                    vertical = dimensions.spacingSm,
                ),
            )

            uiState.error?.let { domainError ->
                ErrorBanner(
                    message = domainError.toUserMessage(),
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(
                        horizontal = dimensions.spacingXxl,
                        vertical = dimensions.spacingXs,
                    ),
                )
            }

            when {
                uiState.isLoading -> {
                    EditorialLoadingBox(modifier = Modifier.fillMaxSize())
                }
                uiState.flashcards.isEmpty() -> {
                    EmptyFlashcardsContent(
                        onCreateFirstCardClick = { activeSheetMode = FlashcardSheetMode.Create },
                    )
                }
                uiState.mode == FlashcardMode.STUDY -> {
                    val activeCard = uiState.currentCard
                    if (activeCard != null) {
                        StudyModeContent(
                            currentCard = activeCard,
                            currentIndex = uiState.currentIndex,
                            totalCount = uiState.cardCount,
                            isAnswerVisible = uiState.isAnswerVisible,
                            canGoPrevious = uiState.canGoToPreviousCard,
                            canGoNext = uiState.canGoToNextCard,
                            onFlipCard = onFlipCard,
                            onPreviousCard = onPreviousCard,
                            onNextCard = onNextCard,
                        )
                    }
                }
                else -> {
                    ManageModeContent(
                        flashcards = uiState.flashcards,
                        onEditCardClick = { card -> activeSheetMode = FlashcardSheetMode.Edit(card) },
                        onDeleteCardClick = { card -> cardPendingDeletion = card },
                    )
                }
            }
        }
    }

    activeSheetMode?.let { mode ->
        when (mode) {
            FlashcardSheetMode.Create -> FlashcardFormBottomSheet(
                title = stringResource(R.string.flashcards_sheet_create_title),
                confirmLabel = stringResource(R.string.common_create),
                onConfirm = { prompt, answer ->
                    onCreateFlashcard(prompt, answer)
                    activeSheetMode = null
                },
                onDismiss = { activeSheetMode = null },
            )
            is FlashcardSheetMode.Edit -> FlashcardFormBottomSheet(
                title = stringResource(R.string.flashcards_sheet_edit_title),
                confirmLabel = stringResource(R.string.common_save),
                onConfirm = { prompt, answer ->
                    onUpdateFlashcard(mode.card.id, prompt, answer)
                    activeSheetMode = null
                },
                onDismiss = { activeSheetMode = null },
                initialPrompt = mode.card.prompt,
                initialAnswer = mode.card.answer,
            )
        }
    }

    cardPendingDeletion?.let { card ->
        ConfirmationDialog(
            title = stringResource(R.string.flashcards_delete_dialog_title),
            body = stringResource(R.string.flashcards_delete_dialog_body),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = {
                onDeleteFlashcard(card.id)
                cardPendingDeletion = null
            },
            onDismiss = { cardPendingDeletion = null },
        )
    }
}

@Composable
private fun FlashcardsTopBar(
    noteTitle: String,
    onNavigateBack: () -> Unit,
    onAddCardClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val displayTitle = noteTitle.ifBlank { stringResource(R.string.flashcards_title_fallback) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = dimensions.spacingSm,
                end = dimensions.spacingLg,
                top = dimensions.spacingSm,
                bottom = dimensions.spacingXs,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
    ) {
        BackNavigationButton(onClick = onNavigateBack)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.flashcards_deck_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        TextButton(
            onClick = onAddCardClick,
            modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
        ) {
            Icon(
                painter = painterResource(R.drawable.add_circle),
                contentDescription = null,
                modifier = Modifier.size(dimensions.iconSm),
            )
            Spacer(modifier = Modifier.width(dimensions.spacingXs))
            Text(
                text = stringResource(R.string.flashcards_add_card_action),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun FlashcardModeSegmentedToggle(
    selectedMode: FlashcardMode,
    onSelectMode: (FlashcardMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    val modes = FlashcardMode.entries

    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth(),
    ) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onSelectMode(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
            ) {
                Text(
                    text = when (mode) {
                        FlashcardMode.STUDY -> stringResource(R.string.flashcards_mode_study)
                        FlashcardMode.MANAGE -> stringResource(R.string.flashcards_mode_manage)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun EmptyFlashcardsContent(
    onCreateFirstCardClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensions.spacingXxl),
        contentAlignment = Alignment.Center,
    ) {
        EditorialEmptyStateCard(
            iconResId = R.drawable.flashcards_icon,
            title = stringResource(R.string.flashcards_empty_title),
            body = stringResource(R.string.flashcards_empty_body),
            actionLabel = stringResource(R.string.flashcards_create_first_action),
            onActionClick = onCreateFirstCardClick,
        )
    }
}
