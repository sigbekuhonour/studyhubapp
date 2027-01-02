package com.honoursigbeku.studyhubapp.ui.screen.flashcards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.presentation.flashcards.FlashcardItem
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun StudyModeContent(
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
