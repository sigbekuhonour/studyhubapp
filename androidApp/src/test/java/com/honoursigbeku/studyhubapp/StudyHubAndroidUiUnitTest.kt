package com.honoursigbeku.studyhubapp

import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.navigation.FlashcardsRoute
import com.honoursigbeku.studyhubapp.navigation.FoldersRoute
import com.honoursigbeku.studyhubapp.navigation.NoteEditorRoute
import com.honoursigbeku.studyhubapp.navigation.NoteListRoute
import com.honoursigbeku.studyhubapp.ui.formatter.TimestampFormatter
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentOption
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.resolveIsDarkTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.util.Locale

class StudyHubAndroidUiUnitTest {

    @Test
    fun systemThemePreferenceFollowsSystemDarkState() {
        assertTrue(ThemePreference.SYSTEM.resolveIsDarkTheme(systemInDarkTheme = true))
        assertFalse(ThemePreference.SYSTEM.resolveIsDarkTheme(systemInDarkTheme = false))
    }

    @Test
    fun explicitLightPreferenceAlwaysResolvesLight() {
        assertFalse(ThemePreference.LIGHT.resolveIsDarkTheme(systemInDarkTheme = true))
        assertFalse(ThemePreference.LIGHT.resolveIsDarkTheme(systemInDarkTheme = false))
    }

    @Test
    fun explicitDarkPreferenceAlwaysResolvesDark() {
        assertTrue(ThemePreference.DARK.resolveIsDarkTheme(systemInDarkTheme = false))
        assertTrue(ThemePreference.DARK.resolveIsDarkTheme(systemInDarkTheme = true))
    }

    @Test
    fun folderAccentPaletteResolvesExplicitAccentKeyIgnoringCase() {
        assertEquals(FolderAccentOption.OCEAN, FolderAccentPalette.optionForKey("ocean"))
        assertEquals(FolderAccentOption.TERRACOTTA, FolderAccentPalette.optionForKey("  TERRACOTTA "))
    }

    @Test
    fun folderAccentPaletteFallsBackDeterministicallyForNullKey() {
        val firstResolution = FolderAccentPalette.optionForKey(null, fallbackSeed = "folder-biology")
        val secondResolution = FolderAccentPalette.optionForKey(null, fallbackSeed = "folder-biology")
        assertEquals(firstResolution, secondResolution)
        assertEquals(FolderAccentOption.SAGE, FolderAccentPalette.optionForKey(null, fallbackSeed = ""))
    }

    @Test
    fun folderAccentPaletteProvidesDistinctLightAndDarkColors() {
        FolderAccentOption.entries.forEach { option ->
            val lightColors = FolderAccentPalette.colorsFor(option, isDark = false)
            val darkColors = FolderAccentPalette.colorsFor(option, isDark = true)
            assertNotEquals(lightColors.container, darkColors.container)
            assertNotEquals(lightColors.accent, darkColors.accent)
        }
    }

    @Test
    fun navigationRoutesRoundTripThroughKotlinxSerialization() {
        val foldersEncoded = Json.encodeToString(FoldersRoute)
        assertEquals(FoldersRoute, Json.decodeFromString<FoldersRoute>(foldersEncoded))

        val noteListRoute = NoteListRoute(folderId = "folder-123")
        assertEquals(noteListRoute, Json.decodeFromString<NoteListRoute>(Json.encodeToString(noteListRoute)))

        val noteEditorRoute = NoteEditorRoute(noteId = "note-456")
        assertEquals(noteEditorRoute, Json.decodeFromString<NoteEditorRoute>(Json.encodeToString(noteEditorRoute)))

        val flashcardsRoute = FlashcardsRoute(noteId = "note-456")
        assertEquals(flashcardsRoute, Json.decodeFromString<FlashcardsRoute>(Json.encodeToString(flashcardsRoute)))
    }

    @Test
    fun timestampFormatterRendersLocalizedMediumDate() {
        val epochMillis = 1766534400000L
        val formatted = TimestampFormatter.formatShortDate(
            epochMilliseconds = epochMillis,
            zoneId = ZoneId.of("UTC"),
            locale = Locale.US,
        )
        assertTrue(formatted.contains("2025"))
    }
}
