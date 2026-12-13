package com.tt.friction.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Track,
    onSurfaceVariant = InkSoft,
    outlineVariant = Track,
)

private val DarkColorScheme = darkColorScheme(
    primary = GreenLight,
    onPrimary = Color(0xFF17300F),
    background = Color(0xFF121612),
    onBackground = Color(0xFFE4E9E2),
    surface = Color(0xFF1C211B),
    onSurface = Color(0xFFE4E9E2),
    surfaceVariant = Color(0xFF2A312A),
    onSurfaceVariant = Color(0xFFA3AFA3),
    outlineVariant = Color(0xFF343B34),
)

@Composable
fun FrictionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // 不使用动态取色，保持 Friction 的绿色品牌感。
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
