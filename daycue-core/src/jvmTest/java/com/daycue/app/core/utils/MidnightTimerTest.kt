package com.daycue.app.core.utils

import dev.mokkery.mock
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import com.daycue.platform.time.DateUtils
import com.daycue.platform.time.unixTime
import com.daycue.app.core.BaseUnitTest
import com.daycue.app.core.io.StandardLogging
import com.daycue.app.core.preferences.Preferences
import org.junit.After
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.test.assertEquals

class MidnightTimerTest : BaseUnitTest() {

    @After
    fun tearDown() {
        DateUtils.setFixedLocalTime(null)
        DateUtils.setFixedTimeZone(null)
    }

    @Test
    fun testMidnightTimer_notifyListener_atMidnight() = runBlocking {
        // Given
        val executor = Executors.newSingleThreadScheduledExecutor()
        val dispatcher = executor.asCoroutineDispatcher()

        withContext(dispatcher) {
            DateUtils.setFixedTimeZone(TimeZone.getTimeZone("GMT"))
            DateUtils.setFixedLocalTime(
                unixTime(
                    2017,
                    Calendar.JANUARY,
                    1,
                    23,
                    59,
                    DateUtils.MINUTE_LENGTH - 1
                )
            )

            val suspendedListener = suspendCoroutine<Boolean> { continuation ->
                MidnightTimer(StandardLogging(), mock<Preferences>()).apply {
                    addListener { continuation.resume(true) }
                    // When
                    onResume(1, executor)
                }
            }

            // Then
            assertEquals(true, suspendedListener)
        }
    }
}
