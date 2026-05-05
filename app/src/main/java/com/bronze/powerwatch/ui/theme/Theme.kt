package com.bronze.powerwatch.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppTheme {
    // ── Colors ────────────────────────────────────────────────────────────────
    val NavyDark     = Color(0xFF050E1F)
    val NavyMid      = Color(0xFF0A1E3D)
    val RoyalBlue    = Color(0xFF1251A3)
    val BrandBlue    = Color(0xFF1565C0)
    val CyanAccent   = Color(0xFF00B0D8)
    val GoldAccent   = Color(0xFFFFB300)
    val SuccessGreen = Color(0xFF00E676)
    val ErrorRed     = Color(0xFFFF5252)
    val SurfaceGlass = Color(0x1AFFFFFF)
    val IconDim      = Color(0xFF7FA8C9)
    val LabelDim     = Color(0xFF8BB5CF)
    val SubText      = Color(0xFFB0C4DE)
    val White        = Color.White

    // ── Gradients ─────────────────────────────────────────────────────────────
    val BgGradient        = Brush.verticalGradient(listOf(NavyDark, NavyMid, RoyalBlue))
    val TopBarGradient    = Brush.horizontalGradient(listOf(NavyDark, BrandBlue))
    val BottomBarGradient = Brush.horizontalGradient(listOf(NavyDark, NavyMid))
    val GoldGradient      = Brush.horizontalGradient(listOf(GoldAccent, Color(0xFFFFF176)))
    val CardGradient      = Brush.linearGradient(listOf(BrandBlue, CyanAccent))
    val ButtonGradient    = Brush.horizontalGradient(listOf(CyanAccent, BrandBlue))
    val BalanceGradient   = Brush.linearGradient(listOf(Color(0xFF003A52), CyanAccent, BrandBlue))
}