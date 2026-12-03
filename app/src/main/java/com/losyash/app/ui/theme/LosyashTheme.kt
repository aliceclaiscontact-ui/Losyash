package com.losyash.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

 data class LosyashColors(
    val background: Color,
    val card: Color,
    val secondaryCard: Color,
    val text: Color,
    val secondaryText: Color,
    val separator: Color,
    val blue: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val purple: Color,
    val pink: Color,
    val teal: Color,
    val isDark: Boolean
)

@Composable
fun LosyashTheme(dark: Boolean, content: @Composable (LosyashColors) -> Unit) {
    val palette = if (dark) {
        LosyashColors(
            background = Color(0xFF000000),
            card = Color(0xFF1C1C1E),
            secondaryCard = Color(0xFF2C2C2E),
            text = Color(0xFFFFFFFF),
            secondaryText = Color(0xFF98989F),
            separator = Color(0xFF38383A),
            blue = Color(0xFF0A84FF),
            green = Color(0xFF30D158),
            red = Color(0xFFFF453A),
            orange = Color(0xFFFF9F0A),
            purple = Color(0xFFBF5AF2),
            pink = Color(0xFFFF375F),
            teal = Color(0xFF40C8E0),
            isDark = true
        )
    } else {
        LosyashColors(
            background = Color(0xFFF2F2F7),
            card = Color(0xFFFFFFFF),
            secondaryCard = Color(0xFFF2F2F7),
            text = Color(0xFF000000),
            secondaryText = Color(0xFF8A8A8E),
            separator = Color(0xFFE5E5EA),
            blue = Color(0xFF007AFF),
            green = Color(0xFF34C759),
            red = Color(0xFFFF3B30),
            orange = Color(0xFFFF9500),
            purple = Color(0xFFAF52DE),
            pink = Color(0xFFFF2D55),
            teal = Color(0xFF30B0C7),
            isDark = false
        )
    }

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = palette.blue,
                background = palette.background,
                surface = palette.card,
                onSurface = palette.text,
                onBackground = palette.text,
                error = palette.red
            )
        } else {
            lightColorScheme(
                primary = palette.blue,
                background = palette.background,
                surface = palette.card,
                onSurface = palette.text,
                onBackground = palette.text,
                error = palette.red
            )
        }
    ) {
        content(palette)
    }
}
