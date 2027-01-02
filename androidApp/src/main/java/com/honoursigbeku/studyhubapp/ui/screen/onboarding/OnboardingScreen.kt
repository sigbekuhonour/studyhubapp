package com.honoursigbeku.studyhubapp.ui.screen.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingStep
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingUiState
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    onSelectStep: (OnboardingStep) -> Unit,
    onToggleStarterFolder: (String) -> Unit,
    onCustomFolderInputChange: (String) -> Unit,
    onAddCustomFolder: () -> Unit,
    onSelectThemePreference: (ThemePreference) -> Unit,
    onSkipClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    val steps = OnboardingStep.entries
    val pagerState = rememberPagerState(
        initialPage = uiState.currentStep.ordinal,
        pageCount = { steps.size },
    )
    val latestCurrentStep by rememberUpdatedState(uiState.currentStep)
    val latestOnSelectStep by rememberUpdatedState(onSelectStep)

    LaunchedEffect(uiState.currentStep) {
        if (pagerState.currentPage != uiState.currentStep.ordinal) {
            pagerState.animateScrollToPage(uiState.currentStep.ordinal)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settledPage ->
                val step = steps.getOrElse(settledPage) { OnboardingStep.WELCOME }
                if (step != latestCurrentStep) {
                    latestOnSelectStep(step)
                }
            }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            OnboardingTopBar(
                currentStepIndex = uiState.currentStep.ordinal,
                totalSteps = steps.size,
                isSubmitting = uiState.isSubmitting,
                onSkipClick = onSkipClick,
            )
        },
        bottomBar = {
            OnboardingBottomBar(
                currentStep = uiState.currentStep,
                isSubmitting = uiState.isSubmitting,
                onBackClick = {
                    val previousIndex = (uiState.currentStep.ordinal - 1).coerceAtLeast(0)
                    onSelectStep(steps[previousIndex])
                },
                onNextClick = {
                    val nextIndex = (uiState.currentStep.ordinal + 1).coerceAtMost(steps.lastIndex)
                    onSelectStep(steps[nextIndex])
                },
                onCompleteClick = onCompleteClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            uiState.error?.let { domainError ->
                ErrorBanner(
                    message = domainError.toUserMessage(),
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(
                        horizontal = dimensions.spacingXxl,
                        vertical = dimensions.spacingSm,
                    ),
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { pageIndex ->
                when (steps[pageIndex]) {
                    OnboardingStep.WELCOME -> WelcomeStepPage()
                    OnboardingStep.FOLDERS -> StarterFoldersStepPage(
                        starterFolders = uiState.starterFolders,
                        customFolderInput = uiState.customFolderInput,
                        canAddCustomFolder = uiState.canAddCustomFolder,
                        onToggleStarterFolder = onToggleStarterFolder,
                        onCustomFolderInputChange = onCustomFolderInputChange,
                        onAddCustomFolder = onAddCustomFolder,
                    )
                    OnboardingStep.APPEARANCE -> AppearanceStepPage(
                        selectedPreference = uiState.themePreference,
                        onSelectThemePreference = onSelectThemePreference,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    currentStepIndex: Int,
    totalSteps: Int,
    isSubmitting: Boolean,
    onSkipClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val stepDescription = stringResource(
        R.string.onboarding_step_indicator_cd,
        currentStepIndex + 1,
        totalSteps,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.semantics { contentDescription = stepDescription },
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(totalSteps) { index ->
                val isSelected = index == currentStepIndex
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) dimensions.pagerDotActiveWidth else dimensions.pagerDotSize,
                    label = "stepDotWidth",
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    label = "stepDotColor",
                )
                Box(
                    modifier = Modifier
                        .height(dimensions.pagerDotSize)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
        }

        TextButton(
            onClick = onSkipClick,
            enabled = !isSubmitting,
            modifier = Modifier.defaultMinSize(
                minWidth = dimensions.minTouchTarget,
                minHeight = dimensions.minTouchTarget,
            ),
        ) {
            Text(
                text = stringResource(R.string.onboarding_skip),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    currentStep: OnboardingStep,
    isSubmitting: Boolean,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    onCompleteClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = dimensions.elevationNone,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (currentStep != OnboardingStep.WELCOME) {
                OutlinedButton(
                    onClick = onBackClick,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_back),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            if (currentStep != OnboardingStep.APPEARANCE) {
                Button(
                    onClick = onNextClick,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = dimensions.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_next),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                Button(
                    onClick = onCompleteClick,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = dimensions.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_start_studying),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
