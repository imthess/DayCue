package com.daycue.app.core.utils

import kotlinx.coroutines.test.runTest
import com.daycue.app.core.BaseUnitTest
import kotlin.test.Test
import kotlin.test.assertTrue

class FileExtensionsTest : BaseUnitTest() {

    @Test
    fun testIsSQLite3File() = runTest {
        val userFile = copyResourceToTempFile("daycue.db")
        val isSqlite3File = isSQLite3File(userFile)
        assertTrue(isSqlite3File)
    }
}
