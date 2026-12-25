package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.assertFailure
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.folderName
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class FolderNameTest {

    @Test
    fun createTrimsSurroundingWhitespace() {
        assertEquals("Biology", FolderName.create("  Biology \n").assertSuccess().value)
    }

    @Test
    fun createRejectsEmptyName() {
        FolderName.create("").assertFailure(DomainError.ValidationError.BlankFolderName)
    }

    @Test
    fun createRejectsWhitespaceOnlyName() {
        FolderName.create("   \t ").assertFailure(DomainError.ValidationError.BlankFolderName)
    }

    @Test
    fun createAcceptsNameAtMaximumLength() {
        assertEquals(FolderName.MAX_LENGTH, FolderName.create("a".repeat(60)).assertSuccess().value.length)
    }

    @Test
    fun createRejectsNameLongerThanMaximumLength() {
        FolderName.create("a".repeat(61)).assertFailure(DomainError.ValidationError.FolderNameTooLong)
    }

    @Test
    fun createMeasuresLengthAfterTrimming() {
        FolderName.create("  ${"a".repeat(60)}  ").assertSuccess()
    }
}

class FolderTest {

    private val renamedAt = Instant.fromEpochMilliseconds(900_000)

    @Test
    fun quickNotesIsSystemFolder() {
        assertTrue(quickNotesFolder().isSystemFolder)
    }

    @Test
    fun trashIsSystemFolder() {
        assertTrue(trashFolder().isSystemFolder)
    }

    @Test
    fun customFolderIsNotSystemFolder() {
        assertFalse(customFolder("folder-1", "Biology").isSystemFolder)
    }

    @Test
    fun renameCustomFolderUpdatesNameAndTimestamp() {
        val renamed = customFolder("folder-1", "Biology").rename(folderName("Chemistry"), renamedAt).assertSuccess()
        assertEquals(folderName("Chemistry") to renamedAt, renamed.name to renamed.updatedAt)
    }

    @Test
    fun renameQuickNotesIsRejected() {
        quickNotesFolder().rename(folderName("Inbox"), renamedAt)
            .assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun renameTrashIsRejected() {
        trashFolder().rename(folderName("Bin"), renamedAt)
            .assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun trashDoesNotAcceptActiveNotes() {
        trashFolder().ensureAcceptsActiveNotes().assertFailure(DomainError.RuleViolation.SystemFolderProtected)
    }

    @Test
    fun quickNotesAcceptsActiveNotes() {
        quickNotesFolder().ensureAcceptsActiveNotes().assertSuccess()
    }
}
