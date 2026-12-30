package com.daycue.app.core.database.migrations

import kotlinx.coroutines.test.runTest
import com.daycue.platform.io.Database
import com.daycue.platform.io.format
import com.daycue.platform.io.migrateTo
import com.daycue.platform.io.query
import com.daycue.app.core.BaseUnitTest
import kotlin.test.Test
import kotlin.test.assertEquals

class Version26Test : BaseUnitTest() {

    private lateinit var db: Database

    private suspend fun initDb() {
        db = openDatabaseResource("/databases/022.db")
    }

    private suspend fun migrateTo(version: Int) {
        db.migrateTo(version) { v ->
            val path = "migrations/${format("%02d.sql", v)}"
            fileOpener.openResourceFile(path).lines().joinToString("\n")
        }
    }

    private fun dbTest(block: suspend () -> Unit) = runTest {
        initDb()
        block()
    }

    @Test
    fun testMigrateTo26CreatesCategoryColumn() = dbTest {
        migrateTo(26)
        db.query("select category from Habits") {}
    }

    @Test
    fun testMigrateTo26DefaultsExistingRowsToBlank() = dbTest {
        migrateTo(26)
        db.query("select category from Habits") { stmt ->
            assertEquals("", stmt.getText(0))
        }
    }
}
