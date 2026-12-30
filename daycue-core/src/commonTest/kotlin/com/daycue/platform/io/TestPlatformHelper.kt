package com.daycue.platform.io

import com.daycue.platform.gui.Canvas
import com.daycue.platform.time.LocalDateFormatter

expect fun createTestFileOpener(): FileOpener
expect fun createTestDatabaseOpener(): DatabaseOpener
expect suspend fun createTestDatabaseOpenerSuspend(): DatabaseOpener
expect fun createTestCanvas(width: Int, height: Int): Canvas
expect fun createTestDateFormatter(): LocalDateFormatter
expect suspend fun ensureFontsLoaded()
