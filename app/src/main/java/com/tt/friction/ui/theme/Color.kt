package com.tt.friction.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 品牌色：取自参考图的柔和绿与蓝。
val Green = Color(0xFF5FAE43)
val GreenDark = Color(0xFF3F8A2A)
val GreenLight = Color(0xFF8FCE6E)
val GreenContainer = Color(0xFFE6F3DB)
val GreenContainerDark = Color(0xFF24351E)
val OnGreenContainerDark = Color(0xFFE4E9E2)
val Blue = Color(0xFF5B9EEB)
val Lavender = Color(0xFFB08CE0)
val Amber = Color(0xFFF0B357)
val Slate = Color(0xFF9AA59A)

val Ink = Color(0xFF1E2620)
val InkSoft = Color(0xFF7D8A7D)
val Paper = Color(0xFFF3F5F1)
val Track = Color(0xFFE8ECE6)
val Danger = Color(0xFFE0604F)

/** 某个类别的主色，以及它在浅色、深色主题下的底色。 */
data class CategoryPalette(val color: Color, val container: Color, val darkContainer: Color)

private val FallbackContainer = Color(0xFFF1F2EF)
private val FallbackDarkContainer = Color(0xFF262B26)

// 各类别的主色与浅色底。
val CategoryColors = mapOf(
    "工作" to CategoryPalette(Blue, Color(0xFFE2EDF9), Color(0xFF1E2F45)),
    "沟通" to CategoryPalette(Lavender, Color(0xFFF1E8FA), Color(0xFF2E2540)),
    "家务" to CategoryPalette(Amber, Color(0xFFFFF2DE), Color(0xFF3A2E1C)),
    "数据处理" to CategoryPalette(Green, GreenContainer, GreenContainerDark),
    "其他" to CategoryPalette(Slate, FallbackContainer, FallbackDarkContainer),
)

fun categoryColor(category: String): Color = CategoryColors[category]?.color ?: Slate

@Composable
fun categoryContainer(category: String): Color {
    val palette = CategoryColors[category]
    return if (isSystemInDarkTheme()) palette?.darkContainer ?: FallbackDarkContainer
    else palette?.container ?: FallbackContainer
}

/** 绿色强调卡片的底色，深色主题下换成深绿，避免整块发亮。 */
@Composable
fun greenContainer(): Color = if (isSystemInDarkTheme()) GreenContainerDark else GreenContainer

/** 绿色强调卡片上的标题文字色。 */
@Composable
fun onGreenContainer(): Color = if (isSystemInDarkTheme()) OnGreenContainerDark else Ink
