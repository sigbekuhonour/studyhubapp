package com.honoursigbeku.studyhubapp.ui.screen.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingStep
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingUiState
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderOption
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.EditorialColors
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

@Composable
private fun WelcomeStepPage() {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        EditorialPillBadge(
            text = stringResource(R.string.onboarding_welcome_badge),
            containerColor = editorialColors.offlineBadgeContainer,
            contentColor = editorialColors.onOfflineBadge,
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.offline_shield),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconXs),
                    tint = editorialColors.offlineDot,
                )
            },
        )

        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd)) {
            Text(
                text = stringResource(R.string.onboarding_welcome_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_welcome_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd)) {
            EditorialFeatureCard(
                iconResId = R.drawable.folder_icon,
                title = stringResource(R.string.onboarding_feature_folders_title),
                description = stringResource(R.string.onboarding_feature_folders_body),
            )
            EditorialFeatureCard(
                iconResId = R.drawable.add_notes,
                title = stringResource(R.string.onboarding_feature_notes_title),
                description = stringResource(R.string.onboarding_feature_notes_body),
            )
            EditorialFeatureCard(
                iconResId = R.drawable.flashcards_icon,
                title = stringResource(R.string.onboarding_feature_cards_title),
                description = stringResource(R.string.onboarding_feature_cards_body),
            )
        }
    }
}

@Composable
private fun EditorialFeatureCard(
    iconResId: Int,
    title: String,
    description: String,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(dimensions.spacingLg),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                modifier = Modifier.size(dimensions.badgeIconBox),
                shape = RoundedCornerShape(dimensions.radiusSm),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconResId),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconMd),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarterFoldersStepPage(
    starterFolders: List<StarterFolderOption>,
    customFolderInput: String,
    canAddCustomFolder: Boolean,
    onToggleStarterFolder: (String) -> Unit,
    onCustomFolderInputChange: (String) -> Unit,
    onAddCustomFolder: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            Text(
                text = stringResource(R.string.onboarding_folders_overline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.onboarding_folders_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_folders_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
        ) {
            starterFolders.forEach { option ->
                FilterChip(
                    selected = option.isSelected,
                    onClick = { onToggleStarterFolder(option.name) },
                    modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    label = {
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    leadingIcon = if (option.isSelected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.check),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconSm),
                            )
                        }
                    } else {
                        null
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customFolderInput,
                onValueChange = onCustomFolderInputChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(dimensions.radiusMd),
                placeholder = {
                    Text(
                        text = stringResource(R.string.onboarding_custom_folder_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (canAddCustomFolder) {
                            onAddCustomFolder()
                        }
                    },
                ),
            )

            FilledTonalButton(
                onClick = onAddCustomFolder,
                enabled = canAddCustomFolder,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_custom_folder_add),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun AppearanceStepPage(
    selectedPreference: ThemePreference,
    onSelectThemePreference: (ThemePreference) -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            Text(
                text = stringResource(R.string.onboarding_appearance_overline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.onboarding_appearance_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_appearance_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        EditorialLivePreviewCard()

        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
        ) {
            ThemeOptionCard(
                preference = ThemePreference.SYSTEM,
                title = stringResource(R.string.theme_system),
                subtitle = stringResource(R.string.theme_system_subtitle),
                isSelected = selectedPreference == ThemePreference.SYSTEM,
                onClick = { onSelectThemePreference(ThemePreference.SYSTEM) },
            )
            ThemeOptionCard(
                preference = ThemePreference.LIGHT,
                title = stringResource(R.string.theme_light),
                subtitle = stringResource(R.string.theme_light_subtitle),
                isSelected = selectedPreference == ThemePreference.LIGHT,
                onClick = { onSelectThemePreference(ThemePreference.LIGHT) },
            )
            ThemeOptionCard(
                preference = ThemePreference.DARK,
                title = stringResource(R.string.theme_dark),
                subtitle = stringResource(R.string.theme_dark_subtitle),
                isSelected = selectedPreference == ThemePreference.DARK,
                onClick = { onSelectThemePreference(ThemePreference.DARK) },
            )
        }
    }
}

@Composable
private fun EditorialLivePreviewCard() {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(dimensions.subjectStripeWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
            )
            Column(
                modifier = Modifier.padding(dimensions.spacingLg),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_preview_card_overline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.onboarding_preview_card_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.onboarding_preview_card_meta),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    preference: ThemePreference,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (isSelected) dimensions.activeBorder else dimensions.hairline

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensions.radiusLg))
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensions.spacingLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
        ) {
            ThemeSwatchThumbnail(
                preference = preference,
                editorialColors = editorialColors,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacingXxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            RadioButton(
                selected = isSelected,
                onClick = null,
            )
        }
    }
}

@Composable
private fun ThemeSwatchThumbnail(
    preference: ThemePreference,
    editorialColors: EditorialColors,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.size(
            width = dimensions.previewSwatchHeight,
            height = dimensions.badgeIconBox,
        ),
        shape = RoundedCornerShape(dimensions.radiusSm),
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        when (preference) {
            ThemePreference.LIGHT -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(editorialColors.previewLightSurface)
                    .padding(dimensions.spacingSm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensions.spacingSm)
                        .clip(RoundedCornerShape(dimensions.radiusXs))
                        .background(editorialColors.previewLightText),
                )
            }
            ThemePreference.DARK -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(editorialColors.previewDarkSurface)
                    .padding(dimensions.spacingSm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensions.spacingSm)
                        .clip(RoundedCornerShape(dimensions.radiusXs))
                        .background(editorialColors.previewDarkText),
                )
            }
            ThemePreference.SYSTEM -> Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(editorialColors.previewLightSurface),
                )
                Spacer(
                    modifier = Modifier
                        .width(dimensions.hairline)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(editorialColors.previewDarkSurface),
                )
            }
        }
    }
}
