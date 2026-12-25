package com.honoursigbeku.studyhubapp.data.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.honoursigbeku.studyhubapp.data.dao.EMPTY_TRASH_SQL
import com.honoursigbeku.studyhubapp.data.dao.EXISTS_FOLDER_BY_NAME_SQL
import com.honoursigbeku.studyhubapp.data.dao.MOVE_FOLDER_NOTES_TO_TRASH_SQL
import com.honoursigbeku.studyhubapp.data.dao.OBSERVE_FOLDER_SUMMARIES_SQL
import com.honoursigbeku.studyhubapp.data.dao.OBSERVE_NOTES_IN_FOLDER_TITLE_ASC_SQL
import com.honoursigbeku.studyhubapp.data.dao.OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL
import com.honoursigbeku.studyhubapp.data.dao.OBSERVE_TRASH_NOTES_SQL
import com.honoursigbeku.studyhubapp.data.dao.escapeSqliteLikeQuery
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StudyHubSqliteQueryTest {

    private var activeConnection: SQLiteConnection? = null

    @BeforeTest
    fun setUp() {
        val openedConnection = openInMemoryConnectionIfSupported() ?: return
        activeConnection = openedConnection
        openedConnection.execSQL("PRAGMA foreign_keys = ON")
        createSchema(openedConnection)
        insertFolder(openedConnection, SystemFolderIds.QUICK_NOTES, "Quick Notes", "QUICK_NOTES", 0)
        insertFolder(openedConnection, SystemFolderIds.TRASH, "Trash", "TRASH", Int.MAX_VALUE)
    }

    @AfterTest
    fun tearDown() {
        activeConnection?.close()
        activeConnection = null
    }

    @Test
    fun escapeSqliteLikeQueryTrimsAndEscapesWildcardCharacters() {
        assertEquals("100\\%\\_done\\\\now", escapeSqliteLikeQuery("  100%_done\\now  "))
        assertEquals("", escapeSqliteLikeQuery("   "))
    }

    @Test
    fun folderSummariesLeftJoinCountsActiveNotesTrashNotesAndFlashcardsWithoutFanOutOvercounting() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)
        insertFolder(connection, "folder-empty", "Empty Folder", "CUSTOM", 2)

        insertNote(connection, "note-bio-1", "folder-bio", "Cells", "ATP", isPinned = 0, deletedAt = null, updatedAt = 100L)
        insertNote(connection, "note-bio-2", "folder-bio", "Genetics", "DNA", isPinned = 0, deletedAt = null, updatedAt = 200L)
        insertFlashcard(connection, "card-1", "note-bio-1", "Q1", "A1")
        insertFlashcard(connection, "card-2", "note-bio-1", "Q2", "A2")
        insertFlashcard(connection, "card-3", "note-bio-1", "Q3", "A3")

        insertNote(
            targetConnection = connection,
            id = "note-trashed",
            folderId = SystemFolderIds.TRASH,
            title = "Old Note",
            content = "Trashed",
            isPinned = 0,
            deletedAt = 300L,
            updatedAt = 300L,
            originalFolderId = "folder-bio",
        )
        insertFlashcard(connection, "card-trash-1", "note-trashed", "QT1", "AT1")
        insertFlashcard(connection, "card-trash-2", "note-trashed", "QT2", "AT2")

        val summaries = queryFolderSummaries(connection)

        assertEquals(
            listOf(
                Triple(SystemFolderIds.QUICK_NOTES, 0, 0),
                Triple("folder-bio", 2, 3),
                Triple("folder-empty", 0, 0),
                Triple(SystemFolderIds.TRASH, 1, 2),
            ),
            summaries,
        )
    }

    @Test
    fun existsByNameMatchesTrimmedCaseInsensitiveAcrossAllFoldersAndRespectsExclusion() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)

        assertTrue(queryExistsByName(connection, "  quick notes  ", excludingFolderId = null))
        assertTrue(queryExistsByName(connection, "TRASH", excludingFolderId = null))
        assertTrue(queryExistsByName(connection, "biology", excludingFolderId = null))
        assertFalse(queryExistsByName(connection, "biology", excludingFolderId = "folder-bio"))
        assertFalse(queryExistsByName(connection, "Physics", excludingFolderId = null))
    }

    @Test
    fun notesInFolderSortsPinnedFirstByUpdatedDescAndTitleAsc() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)
        insertNote(connection, "n-unpinned-new", "folder-bio", "Zebra", "Body", isPinned = 0, deletedAt = null, updatedAt = 300L)
        insertNote(connection, "n-pinned-old", "folder-bio", "charlie", "Body", isPinned = 1, deletedAt = null, updatedAt = 100L)
        insertNote(connection, "n-pinned-new", "folder-bio", "Alpha", "Body", isPinned = 1, deletedAt = null, updatedAt = 250L)
        insertNote(connection, "n-unpinned-old", "folder-bio", "beta", "Body", isPinned = 0, deletedAt = null, updatedAt = 200L)
        insertFlashcard(connection, "c1", "n-pinned-new", "Q1", "A1")
        insertFlashcard(connection, "c2", "n-pinned-new", "Q2", "A2")

        val byUpdated = queryNoteSummariesInFolder(
            targetConnection = connection,
            sql = OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL,
            folderId = "folder-bio",
            rawSearch = "",
        )
        assertEquals(
            listOf("n-pinned-new" to 2, "n-pinned-old" to 0, "n-unpinned-new" to 0, "n-unpinned-old" to 0),
            byUpdated,
        )

        val byTitle = queryNoteSummariesInFolder(
            targetConnection = connection,
            sql = OBSERVE_NOTES_IN_FOLDER_TITLE_ASC_SQL,
            folderId = "folder-bio",
            rawSearch = "",
        )
        assertEquals(
            listOf("n-pinned-new", "n-pinned-old", "n-unpinned-old", "n-unpinned-new"),
            byTitle.map { it.first },
        )
    }

    @Test
    fun notesInFolderSearchIsFolderScopedCaseInsensitiveAndEscapesWildcards() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)
        insertFolder(connection, "folder-chem", "Chemistry", "CUSTOM", 2)

        insertNote(connection, "bio-percent", "folder-bio", "100% Exam Ready", " Mitosis overview ", isPinned = 0, deletedAt = null, updatedAt = 100L)
        insertNote(connection, "bio-other", "folder-bio", "1000 Facts", "Meiosis details", isPinned = 0, deletedAt = null, updatedAt = 200L)
        insertNote(connection, "chem-note", "folder-chem", "100% Chemistry", "Mitosis mention", isPinned = 0, deletedAt = null, updatedAt = 300L)

        val percentResults = queryNoteSummariesInFolder(
            targetConnection = connection,
            sql = OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL,
            folderId = "folder-bio",
            rawSearch = "100%",
        )
        assertEquals(listOf("bio-percent"), percentResults.map { it.first })

        val contentResults = queryNoteSummariesInFolder(
            targetConnection = connection,
            sql = OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL,
            folderId = "folder-bio",
            rawSearch = "MITOSIS",
        )
        assertEquals(listOf("bio-percent"), contentResults.map { it.first })
    }

    @Test
    fun deletingFolderDirectlyWhileNotesStillReferenceItIsBlockedByRestrictForeignKey() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)
        insertNote(connection, "note-1", "folder-bio", "Cells", "Content", isPinned = 0, deletedAt = null, updatedAt = 100L)

        assertFails {
            connection.execSQL("DELETE FROM folders WHERE id = 'folder-bio'")
        }
    }

    @Test
    fun customFolderDeletionTransactionMovesNotesToTrashAndPreservesFlashcards() {
        val connection = activeConnection ?: return
        insertFolder(connection, "folder-bio", "Biology", "CUSTOM", 1)
        insertNote(connection, "note-1", "folder-bio", "Cells", "Content", isPinned = 1, deletedAt = null, updatedAt = 100L)
        insertFlashcard(connection, "card-1", "note-1", "Prompt", "Answer")

        connection.execSQL("BEGIN IMMEDIATE TRANSACTION")
        val moveSql = MOVE_FOLDER_NOTES_TO_TRASH_SQL
            .replace(":trashFolderId", "?1")
            .replace(":folderId", "?2")
            .replace(":deletedAtEpochMillis", "?3")
        connection.prepare(moveSql).use { statement ->
            statement.bindText(1, SystemFolderIds.TRASH)
            statement.bindText(2, "folder-bio")
            statement.bindLong(3, 999L)
            statement.step()
        }
        connection.prepare("DELETE FROM folders WHERE id = ?1").use { statement ->
            statement.bindText(1, "folder-bio")
            statement.step()
        }
        connection.execSQL("COMMIT")

        val trashNotes = queryTrashNotes(connection, "")
        assertEquals(listOf("note-1" to 1), trashNotes)
        assertEquals(1, countFlashcardsForNote(connection, "note-1"))

        connection.prepare("SELECT folderId, originalFolderId, deletedAtEpochMillis FROM notes WHERE id = 'note-1'").use { statement ->
            assertTrue(statement.step())
            assertEquals(SystemFolderIds.TRASH, statement.getText(0))
            assertEquals("folder-bio", statement.getText(1))
            assertEquals(999L, statement.getLong(2))
        }
    }

    @Test
    fun permanentDeleteAndEmptyTrashCascadeDeleteLinkedFlashcards() {
        val connection = activeConnection ?: return
        insertNote(connection, "note-active", SystemFolderIds.QUICK_NOTES, "Keep", "Active", isPinned = 0, deletedAt = null, updatedAt = 100L)
        insertNote(connection, "note-trash-1", SystemFolderIds.TRASH, "Trash 1", "Body", isPinned = 0, deletedAt = 200L, updatedAt = 200L)
        insertNote(connection, "note-trash-2", SystemFolderIds.TRASH, "Trash 2", "Body", isPinned = 0, deletedAt = 300L, updatedAt = 300L)

        insertFlashcard(connection, "card-active", "note-active", "Q", "A")
        insertFlashcard(connection, "card-trash-1", "note-trash-1", "Q1", "A1")
        insertFlashcard(connection, "card-trash-2", "note-trash-2", "Q2", "A2")

        connection.execSQL("DELETE FROM notes WHERE id = 'note-trash-1'")
        assertEquals(0, countFlashcardsForNote(connection, "note-trash-1"))
        assertEquals(1, countFlashcardsForNote(connection, "note-trash-2"))

        val emptyTrashSql = EMPTY_TRASH_SQL.replace(":trashFolderId", "?1")
        connection.prepare(emptyTrashSql).use { statement ->
            statement.bindText(1, SystemFolderIds.TRASH)
            statement.step()
        }

        assertEquals(emptyList(), queryTrashNotes(connection, ""))
        assertEquals(0, countFlashcardsForNote(connection, "note-trash-2"))
        assertEquals(1, countFlashcardsForNote(connection, "note-active"))
    }

    private fun openInMemoryConnectionIfSupported(): SQLiteConnection? = try {
        BundledSQLiteDriver().open(":memory:")
    } catch (linkageFailure: Error) {
        if (linkageFailure is AssertionError) {
            throw linkageFailure
        }
        null
    }

    private fun createSchema(targetConnection: SQLiteConnection) {
        targetConnection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `workspace_settings` (
                `id` INTEGER NOT NULL,
                `hasCompletedOnboarding` INTEGER NOT NULL,
                `themePreference` TEXT NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        targetConnection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `folders` (
                `id` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `folderType` TEXT NOT NULL,
                `accentKey` TEXT,
                `sortOrder` INTEGER NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `updatedAtEpochMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent(),
        )
        targetConnection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notes` (
                `id` TEXT NOT NULL,
                `folderId` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `content` TEXT NOT NULL,
                `isPinned` INTEGER NOT NULL,
                `originalFolderId` TEXT,
                `deletedAtEpochMillis` INTEGER,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `updatedAtEpochMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`folderId`) REFERENCES `folders`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent(),
        )
        targetConnection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `flashcards` (
                `id` TEXT NOT NULL,
                `noteId` TEXT NOT NULL,
                `prompt` TEXT NOT NULL,
                `answer` TEXT NOT NULL,
                `createdAtEpochMillis` INTEGER NOT NULL,
                `updatedAtEpochMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`noteId`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
    }

    private fun insertFolder(
        targetConnection: SQLiteConnection,
        id: String,
        name: String,
        folderType: String,
        sortOrder: Int,
    ) {
        targetConnection.prepare(
            """
            INSERT INTO folders (id, name, folderType, accentKey, sortOrder, createdAtEpochMillis, updatedAtEpochMillis)
            VALUES (?1, ?2, ?3, NULL, ?4, 100, 100)
            """.trimIndent(),
        ).use { statement ->
            statement.bindText(1, id)
            statement.bindText(2, name)
            statement.bindText(3, folderType)
            statement.bindInt(4, sortOrder)
            statement.step()
        }
    }

    private fun insertNote(
        targetConnection: SQLiteConnection,
        id: String,
        folderId: String,
        title: String,
        content: String,
        isPinned: Int,
        deletedAt: Long?,
        updatedAt: Long,
        originalFolderId: String? = null,
    ) {
        targetConnection.prepare(
            """
            INSERT INTO notes (
                id, folderId, title, content, isPinned, originalFolderId,
                deletedAtEpochMillis, createdAtEpochMillis, updatedAtEpochMillis
            ) VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, 100, ?8)
            """.trimIndent(),
        ).use { statement ->
            statement.bindText(1, id)
            statement.bindText(2, folderId)
            statement.bindText(3, title)
            statement.bindText(4, content)
            statement.bindInt(5, isPinned)
            if (originalFolderId == null) statement.bindNull(6) else statement.bindText(6, originalFolderId)
            if (deletedAt == null) statement.bindNull(7) else statement.bindLong(7, deletedAt)
            statement.bindLong(8, updatedAt)
            statement.step()
        }
    }

    private fun insertFlashcard(
        targetConnection: SQLiteConnection,
        id: String,
        noteId: String,
        prompt: String,
        answer: String,
    ) {
        targetConnection.prepare(
            """
            INSERT INTO flashcards (id, noteId, prompt, answer, createdAtEpochMillis, updatedAtEpochMillis)
            VALUES (?1, ?2, ?3, ?4, 100, 100)
            """.trimIndent(),
        ).use { statement ->
            statement.bindText(1, id)
            statement.bindText(2, noteId)
            statement.bindText(3, prompt)
            statement.bindText(4, answer)
            statement.step()
        }
    }

    private fun queryFolderSummaries(targetConnection: SQLiteConnection): List<Triple<String, Int, Int>> {
        val results = mutableListOf<Triple<String, Int, Int>>()
        targetConnection.prepare(OBSERVE_FOLDER_SUMMARIES_SQL).use { statement ->
            while (statement.step()) {
                results.add(
                    Triple(
                        statement.getText(0),
                        statement.getInt(7),
                        statement.getInt(8),
                    ),
                )
            }
        }
        return results
    }

    private fun queryExistsByName(
        targetConnection: SQLiteConnection,
        name: String,
        excludingFolderId: String?,
    ): Boolean {
        val positionalSql = EXISTS_FOLDER_BY_NAME_SQL
            .replace(":name", "?1")
            .replace(":excludingFolderId", "?2")
        return targetConnection.prepare(positionalSql).use { statement ->
            statement.bindText(1, name)
            if (excludingFolderId == null) statement.bindNull(2) else statement.bindText(2, excludingFolderId)
            statement.step()
            statement.getInt(0) == 1
        }
    }

    private fun queryNoteSummariesInFolder(
        targetConnection: SQLiteConnection,
        sql: String,
        folderId: String,
        rawSearch: String,
    ): List<Pair<String, Int>> {
        val escaped = escapeSqliteLikeQuery(rawSearch)
        val positionalSql = sql
            .replace(":folderId", "?1")
            .replace(":escapedSearchQuery", "?2")
        val results = mutableListOf<Pair<String, Int>>()
        targetConnection.prepare(positionalSql).use { statement ->
            statement.bindText(1, folderId)
            statement.bindText(2, escaped)
            while (statement.step()) {
                results.add(statement.getText(0) to statement.getInt(9))
            }
        }
        return results
    }

    private fun queryTrashNotes(targetConnection: SQLiteConnection, rawSearch: String): List<Pair<String, Int>> {
        val escaped = escapeSqliteLikeQuery(rawSearch)
        val positionalSql = OBSERVE_TRASH_NOTES_SQL.replace(":escapedSearchQuery", "?1")
        val results = mutableListOf<Pair<String, Int>>()
        targetConnection.prepare(positionalSql).use { statement ->
            statement.bindText(1, escaped)
            while (statement.step()) {
                results.add(statement.getText(0) to statement.getInt(9))
            }
        }
        return results
    }

    private fun countFlashcardsForNote(targetConnection: SQLiteConnection, noteId: String): Int =
        targetConnection.prepare("SELECT COUNT(*) FROM flashcards WHERE noteId = ?1").use { statement ->
            statement.bindText(1, noteId)
            statement.step()
            statement.getInt(0)
        }
}
