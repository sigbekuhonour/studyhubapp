package com.honoursigbeku.studyhubapp.ui.theme

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.honoursigbeku.studyhubapp.R
import kotlin.math.absoluteValue

enum class FolderAccentOption(
    val key: String,
    @param:StringRes val labelResId: Int,
) {
    SAGE(key = "sage", labelResId = R.string.accent_sage),
    OCEAN(key = "ocean", labelResId = R.string.accent_ocean),
    TERRACOTTA(key = "terracotta", labelResId = R.string.accent_terracotta),
    AMBER(key = "amber", labelResId = R.string.accent_amber),
    PLUM(key = "plum", labelResId = R.string.accent_plum),
    SLATE(key = "slate", labelResId = R.string.accent_slate),
}

@Immutable
data class FolderAccentColors(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
)

object FolderAccentPalette {

    fun optionForKey(accentKey: String?, fallbackSeed: String = ""): FolderAccentOption {
        val normalized = accentKey?.trim()?.lowercase()
        val matched = FolderAccentOption.entries.firstOrNull { it.key == normalized }
        if (matched != null) return matched
        if (fallbackSeed.isBlank()) return FolderAccentOption.SAGE
        val index = fallbackSeed.hashCode().absoluteValue % FolderAccentOption.entries.size
        return FolderAccentOption.entries[index]
    }

    @Composable
    fun resolve(accentKey: String?, fallbackSeed: String = ""): FolderAccentColors {
        val option = optionForKey(accentKey = accentKey, fallbackSeed = fallbackSeed)
        return colorsFor(option)
    }

    @Composable
    fun colorsFor(option: FolderAccentOption): FolderAccentColors =
        colorsFor(option = option, isDark = StudyHubTheme.colors.isDark)

    fun colorsFor(option: FolderAccentOption, isDark: Boolean): FolderAccentColors = when (option) {
        FolderAccentOption.SAGE -> if (isDark) {
            FolderAccentColors(accentSageDark, accentSageContainerDark, accentOnSageContainerDark)
        } else {
            FolderAccentColors(accentSageLight, accentSageContainerLight, accentOnSageContainerLight)
        }
        FolderAccentOption.OCEAN -> if (isDark) {
            FolderAccentColors(accentOceanDark, accentOceanContainerDark, accentOnOceanContainerDark)
        } else {
            FolderAccentColors(accentOceanLight, accentOceanContainerLight, accentOnOceanContainerLight)
        }
        FolderAccentOption.TERRACOTTA -> if (isDark) {
            FolderAccentColors(accentTerracottaDark, accentTerracottaContainerDark, accentOnTerracottaContainerDark)
        } else {
            FolderAccentColors(accentTerracottaLight, accentTerracottaContainerLight, accentOnTerracottaContainerLight)
        }
        FolderAccentOption.AMBER -> if (isDark) {
            FolderAccentColors(accentAmberDark, accentAmberContainerDark, accentOnAmberContainerDark)
        } else {
            FolderAccentColors(accentAmberLight, accentAmberContainerLight, accentOnAmberContainerLight)
        }
        FolderAccentOption.PLUM -> if (isDark) {
            FolderAccentColors(accentPlumDark, accentPlumContainerDark, accentOnPlumContainerDark)
        } else {
            FolderAccentColors(accentPlumLight, accentPlumContainerLight, accentOnPlumContainerLight)
        }
        FolderAccentOption.SLATE -> if (isDark) {
            FolderAccentColors(accentSlateDark, accentSlateContainerDark, accentOnSlateContainerDark)
        } else {
            FolderAccentColors(accentSlateLight, accentSlateContainerLight, accentOnSlateContainerLight)
        }
    }
}
