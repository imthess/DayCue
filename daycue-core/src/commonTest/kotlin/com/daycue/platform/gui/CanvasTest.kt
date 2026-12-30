package com.daycue.platform.gui

import kotlinx.coroutines.test.runTest
import com.daycue.platform.io.createTestCanvas
import com.daycue.platform.io.ensureFontsLoaded
import kotlin.test.Test

class CanvasTest {
    @Test
    fun testDrawTestImage() = runTest {
        ensureFontsLoaded()
        val canvas = createTestCanvas(500, 400)
        canvas.drawTestImage()
        assertRenders("views/CanvasTest.png", canvas)
    }
}
