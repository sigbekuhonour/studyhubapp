package com.honoursigbeku.studyhubapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference

private val lightScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

@Immutable
data class EditorialColors(
    val isDark: Boolean,
    val offlineBadgeContainer: Color,
    val onOfflineBadge: Color,
    val offlineDot: Color,
    val savedBadgeContainer: Color,
    val onSavedBadge: Color,
    val savingBadgeContainer: Color,
    val onSavingBadge: Color,
    val pinnedContainer: Color,
    val onPinnedContainer: Color,
    val previewLightSurface: Color,
    val previewLightCardSurface: Color,
    val previewLightText: Color,
    val previewDarkSurface: Color,
    val previewDarkCardSurface: Color,
    val previewDarkText: Color,
)

private val lightEditorialColors = EditorialColors(
    isDark = false,
    offlineBadgeContainer = offlineBadgeContainerLight,
    onOfflineBadge = onOfflineBadgeLight,
    offlineDot = offlineDotLight,
    savedBadgeContainer = savedBadgeContainerLight,
    onSavedBadge = onSavedBadgeLight,
    savingBadgeContainer = savingBadgeContainerLight,
    onSavingBadge = onSavingBadgeLight,
    pinnedContainer = pinnedContainerLight,
    onPinnedContainer = onPinnedContainerLight,
    previewLightSurface = previewLightPaper,
    previewLightCardSurface = previewLightCard,
    previewLightText = previewLightInk,
    previewDarkSurface = previewDarkPaper,
    previewDarkCardSurface = previewDarkCard,
    previewDarkText = previewDarkInk,
)

private val darkEditorialColors = EditorialColors(
    isDark = true,
    offlineBadgeContainer = offlineBadgeContainerDark,
    onOfflineBadge = onOfflineBadgeDark,
    offlineDot = offlineDotDark,
    savedBadgeContainer = savedBadgeContainerDark,
    onSavedBadge = onSavedBadgeDark,
    savingBadgeContainer = savingBadgeContainerDark,
    onSavingBadge = onSavingBadgeDark,
    pinnedContainer = pinnedContainerDark,
    onPinnedContainer = onPinnedContainerDark,
    previewLightSurface = previewLightPaper,
    previewLightCardSurface = previewLightCard,
    previewLightText = previewLightInk,
    previewDarkSurface = previewDarkPaper,
    previewDarkCardSurface = previewDarkCard,
    previewDarkText = previewDarkInk,
)

val LocalEditorialColors = staticCompositionLocalOf { lightEditorialColors }

object StudyHubTheme {
    val colors: EditorialColors
        @Composable
        @ReadOnlyComposable
        get() = LocalEditorialColors.current

    val dimensions: EditorialDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalEditorialDimensions.current
}

fun ThemePreference.resolveIsDarkTheme(systemInDarkTheme: Boolean): Boolean = when (this) {
    ThemePreference.SYSTEM -> systemInDarkTheme
    ThemePreference.LIGHT -> false
    ThemePreference.DARK -> true
}

@Composable
fun StudyHubAppTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = themePreference.resolveIsDarkTheme(isSystemInDarkTheme())
    val colorScheme = if (isDark) darkScheme else lightScheme
    val editorialColors = if (isDark) darkEditorialColors else lightEditorialColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(activity.window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalEditorialColors provides editorialColors,
        LocalEditorialDimensions provides DefaultEditorialDimensions,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
