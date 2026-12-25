package com.honoursigbeku.studyhubapp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class EditorialDimensions(
    val spacingXxs: Dp = 2.dp,
    val spacingXs: Dp = 4.dp,
    val spacingSm: Dp = 8.dp,
    val spacingMd: Dp = 12.dp,
    val spacingLg: Dp = 16.dp,
    val spacingXl: Dp = 20.dp,
    val spacingXxl: Dp = 24.dp,
    val spacingXxxl: Dp = 32.dp,
    val spacingHero: Dp = 44.dp,
    val radiusXs: Dp = 6.dp,
    val radiusSm: Dp = 10.dp,
    val radiusMd: Dp = 14.dp,
    val radiusLg: Dp = 18.dp,
    val radiusXl: Dp = 24.dp,
    val radiusPill: Dp = 999.dp,
    val hairline: Dp = 1.dp,
    val activeBorder: Dp = 2.dp,
    val subjectStripeWidth: Dp = 5.dp,
    val minTouchTarget: Dp = 48.dp,
    val iconXs: Dp = 14.dp,
    val iconSm: Dp = 18.dp,
    val iconMd: Dp = 20.dp,
    val iconLg: Dp = 24.dp,
    val iconXl: Dp = 32.dp,
    val badgeIconBox: Dp = 40.dp,
    val heroIconBox: Dp = 64.dp,
    val statusDot: Dp = 8.dp,
    val pagerDotSize: Dp = 8.dp,
    val pagerDotActiveWidth: Dp = 24.dp,
    val accentSwatchSize: Dp = 48.dp,
    val accentSwatchInner: Dp = 34.dp,
    val progressHeight: Dp = 6.dp,
    val quickAccessCardMinHeight: Dp = 108.dp,
    val folderCardMinHeight: Dp = 92.dp,
    val flashcardStudyMinHeight: Dp = 320.dp,
    val editorBodyMinHeight: Dp = 260.dp,
    val previewSwatchHeight: Dp = 60.dp,
    val fabClearance: Dp = 96.dp,
    val elevationNone: Dp = 0.dp,
    val elevationSubtle: Dp = 2.dp,
    val flipCameraDistance: Float = 14f,
)

val DefaultEditorialDimensions = EditorialDimensions()

val LocalEditorialDimensions = staticCompositionLocalOf { DefaultEditorialDimensions }
