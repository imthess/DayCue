package com.daycue.platform.io

import com.daycue.platform.gui.Canvas
import com.daycue.platform.gui.JavaCanvas
import com.daycue.platform.time.JavaLocalDateFormatter
import com.daycue.platform.time.LocalDateFormatter
import java.awt.image.BufferedImage
import java.awt.image.BufferedImage.TYPE_INT_ARGB
import java.util.Locale

actual fun createTestFileOpener(): FileOpener = JavaFileOpener()
actual fun createTestDatabaseOpener(): DatabaseOpener = JavaDatabaseOpener()
actual suspend fun createTestDatabaseOpenerSuspend(): DatabaseOpener = JavaDatabaseOpener()

actual fun createTestCanvas(width: Int, height: Int): Canvas {
    return JavaCanvas(BufferedImage(2 * width, 2 * height, TYPE_INT_ARGB), 2.0)
}

actual fun createTestDateFormatter(): LocalDateFormatter {
    return JavaLocalDateFormatter(Locale.US)
}

actual suspend fun ensureFontsLoaded() {}
