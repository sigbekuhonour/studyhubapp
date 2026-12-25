package com.honoursigbeku.studyhubapp.ui.screen.flashcards

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardItem
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardMode
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardsUiState
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadgeSize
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
private fun StudyModeContent(
    currentCard: FlashcardItem,
    currentIndex: Int,
    totalCount: Int,
    isAnswerVisible: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onFlipCard: () -> Unit,
    onPreviousCard: () -> Unit,
    onNextCard: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val progressFraction = (currentIndex + 1).toFloat() / totalCount.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(
                start = dimensions.spacingXxl,
                end = dimensions.spacingXxl,
                top = dimensions.spacingMd,
                bottom = dimensions.spacingXl,
            ),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.flashcards_progress_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.flashcards_progress_format,
                        currentIndex + 1,
                        totalCount,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensions.progressHeight)
                    .clip(RoundedCornerShape(dimensions.radiusPill)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                strokeCap = StrokeCap.Round,
            )
        }

        EditorialFlipStudyCard(
            card = currentCard,
            cardNumber = currentIndex + 1,
            totalCount = totalCount,
            isAnswerVisible = isAnswerVisible,
            onFlip = onFlipCard,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onPreviousCard,
                enabled = canGoPrevious,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.chevron_left),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconMd),
                )
                Spacer(modifier = Modifier.width(dimensions.spacingXs))
                Text(
                    text = stringResource(R.string.flashcards_previous),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Button(
                onClick = onFlipCard,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = dimensions.minTouchTarget),
            ) {
                Icon(
                    painter = painterResource(R.drawable.flip_icon),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconMd),
                )
                Spacer(modifier = Modifier.width(dimensions.spacingSm))
                Text(
                    text = stringResource(R.string.flashcards_flip),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = onNextCard,
                enabled = canGoNext,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Text(
                    text = stringResource(R.string.flashcards_next),
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.width(dimensions.spacingXs))
                Icon(
                    painter = painterResource(R.drawable.chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconMd),
                )
            }
        }
    }
}

@Composable
private fun EditorialFlipStudyCard(
    card: FlashcardItem,
    cardNumber: Int,
    totalCount: Int,
    isAnswerVisible: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    val rotationYDegrees by animateFloatAsState(
        targetValue = if (isAnswerVisible) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "flashcardFlipRotation",
    )

    val showingBackFace = rotationYDegrees > 90f
    val activeText = if (showingBackFace) card.answer else card.prompt
    val cardAccessibilityLabel = stringResource(
        R.string.flashcards_card_flip_cd,
        cardNumber,
        totalCount,
        activeText,
    )

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = dimensions.flashcardStudyMinHeight)
            .graphicsLayer {
                rotationY = rotationYDegrees
                cameraDistance = dimensions.flipCameraDistance * density
            }
            .clip(RoundedCornerShape(dimensions.radiusXl))
            .clickable(role = Role.Button, onClick = onFlip)
            .semantics { contentDescription = cardAccessibilityLabel },
        shape = RoundedCornerShape(dimensions.radiusXl),
        color = if (showingBackFace) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (showingBackFace) dimensions.activeBorder else dimensions.hairline,
            color = if (showingBackFace) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = if (showingBackFace) 180f else 0f
                }
                .padding(dimensions.spacingXxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            EditorialPillBadge(
                text = stringResource(
                    if (showingBackFace) {
                        R.string.flashcards_face_answer
                    } else {
                        R.string.flashcards_face_question
                    }
                ),
                containerColor = if (showingBackFace) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                contentColor = if (showingBackFace) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                size = EditorialPillBadgeSize.Compact,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = activeText,
                    style = if (showingBackFace) {
                        MaterialTheme.typography.bodyLarge
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = stringResource(
                    if (showingBackFace) {
                        R.string.flashcards_tap_to_flip_answer
                    } else {
                        R.string.flashcards_tap_to_flip_question
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun ManageModeContent(
    flashcards: List<FlashcardItem>,
    onEditCardClick: (FlashcardItem) -> Unit,
    onDeleteCardClick: (FlashcardItem) -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = dimensions.spacingXxl,
            end = dimensions.spacingXxl,
            top = dimensions.spacingSm,
            bottom = dimensions.spacingXxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
    ) {
        items(
            items = flashcards,
            key = { card -> card.id.value },
        ) { card ->
            ManageFlashcardRow(
                card = card,
                onEditClick = { onEditCardClick(card) },
                onDeleteClick = { onDeleteCardClick(card) },
            )
        }
    }
}

@Composable
private fun ManageFlashcardRow(
    card: FlashcardItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensions.spacingLg),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.flashcards_face_question),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.defaultMinSize(
                            minWidth = dimensions.minTouchTarget,
                            minHeight = dimensions.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add_notes),
                            contentDescription = stringResource(R.string.flashcards_edit_card_cd),
                            modifier = Modifier.size(dimensions.iconMd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.defaultMinSize(
                            minWidth = dimensions.minTouchTarget,
                            minHeight = dimensions.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.delete_icon),
                            contentDescription = stringResource(R.string.flashcards_delete_card_cd),
                            modifier = Modifier.size(dimensions.iconMd),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Text(
                text = card.prompt,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = stringResource(R.string.flashcards_face_answer),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = card.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
