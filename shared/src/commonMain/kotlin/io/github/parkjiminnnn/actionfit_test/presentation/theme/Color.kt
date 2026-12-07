package io.github.parkjiminnnn.actionfit_test.presentation.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val AppColorScheme =
    lightColorScheme(
        primary = Color(0xFF3F51B5),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDDE1FF),
        onPrimaryContainer = Color(0xFF001257),
        secondary = Color(0xFF5B5D72),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE0E0F9),
        onSecondaryContainer = Color(0xFF181A2C),
        background = Color(0xFFFBF8FF),
        surface = Color(0xFFFBF8FF),
        surfaceContainer = Color(0xFFEFEDF4),
        error = Color(0xFFBA1A1A),
    )

/** 칩·배지 한 개의 배경색과 글자색. */
data class TagColors(
    val container: Color,
    val content: Color,
)

/** 할 일 상태와 우선순위를 구분하는 색. */
object TaskPalette {
    val todo = TagColors(Color(0xFFE4E2EA), Color(0xFF46464F))
    val doing = TagColors(Color(0xFFD6E3FF), Color(0xFF004494))
    val done = TagColors(Color(0xFFC9EFCB), Color(0xFF1B5E20))
    val priorityLow = TagColors(Color(0xFFECEAF1), Color(0xFF5F5E66))
    val priorityMedium = TagColors(Color(0xFFFFE0B2), Color(0xFF8A4B00))
    val priorityHigh = TagColors(Color(0xFFFFDAD6), Color(0xFF93000A))
}
