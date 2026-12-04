package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand Swatches (Matched to Mezo HTML & Identity Sheet)
val BrandLilac = Color(0xFFC798FE)
val BrandYellow = Color(0xFFF7FF6C)
val BrandCharcoal = Color(0xFF1A1A1A)

// Light Surface Tokens
val LightBg = Color(0xFFF1F1F1)
val LightCard = Color(0xFFFFFFFF)
val LightInk = Color(0xFF1A1A1A)
val LightMute = Color(0xFF6B6B76)
val LightLilacSoft = Color(0xFFF1E6FF)
val LightYellowSoft = Color(0xFFFCFFC9)

// Dark Surface Tokens
val DarkBg = Color(0xFF1A1A1A)
val DarkCard = Color(0xFF262629)
val DarkInk = Color(0xFFF1F1F1)
val DarkMute = Color(0xFFA9A9B3)
val DarkLilacSoft = Color(0xFF3B2D52)
val DarkYellowSoft = Color(0xFF3A3D1C)

// Semantic & Medal Colors
val EmeraldSuccess = Color(0xFF16A34A)
val CrimsonError = Color(0xFFEF4444)
val BronzeMedal = Color(0xFFD97706)
val SilverMedal = Color(0xFF94A3B8)
val GoldMedal = Color(0xFFF59E0B)

@Immutable
data class MezoPalette(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val lilac: Color,
    val lilacSoft: Color,
    val yellow: Color,
    val yellowSoft: Color,
    val isDark: Boolean,
)

val LightMezoPalette = MezoPalette(
    bg = LightBg,
    card = LightCard,
    ink = LightInk,
    mute = LightMute,
    lilac = BrandLilac,
    lilacSoft = LightLilacSoft,
    yellow = BrandYellow,
    yellowSoft = LightYellowSoft,
    isDark = false,
)

val DarkMezoPalette = MezoPalette(
    bg = DarkBg,
    card = DarkCard,
    ink = DarkInk,
    mute = DarkMute,
    lilac = BrandLilac,
    lilacSoft = DarkLilacSoft,
    yellow = BrandYellow,
    yellowSoft = DarkYellowSoft,
    isDark = true,
)

val LocalMezoColors = staticCompositionLocalOf { LightMezoPalette }
