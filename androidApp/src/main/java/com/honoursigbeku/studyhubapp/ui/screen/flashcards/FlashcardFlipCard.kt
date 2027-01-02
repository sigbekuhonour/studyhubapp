package com.honoursigbeku.studyhubapp.ui.screen.flashcards

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardItem
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadgeSize
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun EditorialFlipStudyCard(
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
