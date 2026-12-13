package com.tt.friction.ui.theme

import androidx.compose.ui.graphics.Color

// 品牌色：取自参考图的柔和绿与蓝。
val Green = Color(0xFF5FAE43)
val GreenDark = Color(0xFF3F8A2A)
val GreenLight = Color(0xFF8FCE6E)
val GreenContainer = Color(0xFFE6F3DB)
val Blue = Color(0xFF5B9EEB)
val Lavender = Color(0xFFB08CE0)
val Amber = Color(0xFFF0B357)
val Slate = Color(0xFF9AA59A)

val Ink = Color(0xFF1E2620)
val InkSoft = Color(0xFF7D8A7D)
val Paper = Color(0xFFF3F5F1)
val Track = Color(0xFFE8ECE6)
val Danger = Color(0xFFE0604F)

// 各类别的主色与浅色底。
val CategoryColors = mapOf(
    "工作" to (Blue to Color(0xFFE2EDF9)),
    "沟通" to (Lavender to Color(0xFFF1E8FA)),
    "家务" to (Amber to Color(0xFFFFF2DE)),
    "数据处理" to (Green to GreenContainer),
    "其他" to (Slate to Color(0xFFF1F2EF)),
)

fun categoryColor(category: String): Color = CategoryColors[category]?.first ?: Slate

fun categoryContainer(category: String): Color = CategoryColors[category]?.second ?: Color(0xFFF1F2EF)
