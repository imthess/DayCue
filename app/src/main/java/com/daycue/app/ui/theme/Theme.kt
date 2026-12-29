package com.daycue.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HabitColors = listOf(
    0xFF6EE7B7, 0xFF7CC4FA, 0xFFB7A4F5, 0xFFF3A0C4, 0xFFFF9E8A, 0xFFFFC978, 0xFFF4E57A, 0xFF7ADCE0,
).map { Color(it) }

@Composable
fun DayCueTheme(light: Boolean, content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = if (light) lightColorScheme(primary = Color(0xFF087F5B)) else darkColorScheme(
        primary = HabitColors[0], onPrimary = Color(0xFF04261A),
        background = Color.Black, surface = Color.Black,
        surfaceVariant = Color(0xFF15191E), onSurfaceVariant = Color(0xFF9AA4B0),
    ),
    content = content,
)
