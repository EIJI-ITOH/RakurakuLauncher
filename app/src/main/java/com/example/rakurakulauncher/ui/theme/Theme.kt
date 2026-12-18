package com.example.rakurakulauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 全アプリ共通のデザインシステム
 * - 背景: 白
 * - 文字色: 黒
 * - ボタン色: 濃い青と濃い緑を基本に高コントラスト
 * - 文字サイズ: 最小 24sp、見出し 32sp以上
 */
object RakurakuColors {
    val BackgroundWhite = Color(0xFFFFFFFF)
    val TextBlack = Color(0xFF111111)
    val SubTextDark = Color(0xFF333333)
    val DeepBlue = Color(0xFF0D47A1)
    val DeepGreen = Color(0xFF1B5E20)
    val AlertRed = Color(0xFFB71C1C)
    val SurfaceCard = Color(0xFFF4F7FB)
    val BorderGray = Color(0xFFB0BEC5)
    val SubtleGearGray = Color(0xFFCFD8DC)
}

private val RakurakuColorScheme = lightColorScheme(
    primary = RakurakuColors.DeepBlue,
    onPrimary = Color.White,
    secondary = RakurakuColors.DeepGreen,
    onSecondary = Color.White,
    error = RakurakuColors.AlertRed,
    onError = Color.White,
    background = RakurakuColors.BackgroundWhite,
    onBackground = RakurakuColors.TextBlack,
    surface = RakurakuColors.BackgroundWhite,
    onSurface = RakurakuColors.TextBlack
)

private val RakurakuTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack,
        lineHeight = 44.sp
    ),
    headlineMedium = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack,
        lineHeight = 40.sp
    ),
    titleLarge = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack,
        lineHeight = 34.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Normal,
        color = RakurakuColors.TextBlack,
        lineHeight = 32.sp
    ),
    labelLarge = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        lineHeight = 30.sp
    )
)

@Composable
fun RakurakuLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RakurakuColorScheme,
        typography = RakurakuTypography,
        content = content
    )
}
