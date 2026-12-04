package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val MezoLightColorScheme = lightColorScheme(
    primary = BrandLilac,
    onPrimary = BrandCharcoal,
    primaryContainer = LightLilacSoft,
    onPrimaryContainer = LightInk,
    secondary = BrandYellow,
    onSecondary = BrandCharcoal,
    secondaryContainer = LightYellowSoft,
    onSecondaryContainer = LightInk,
    background = LightBg,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightLilacSoft,
    onSurfaceVariant = LightMute,
    outline = BrandLilac,
    error = CrimsonError,
    onError = LightCard,
)

private val MezoDarkColorScheme = darkColorScheme(
    primary = BrandLilac,
    onPrimary = BrandCharcoal,
    primaryContainer = DarkLilacSoft,
    onPrimaryContainer = DarkInk,
    secondary = BrandYellow,
    onSecondary = BrandCharcoal,
    secondaryContainer = DarkYellowSoft,
    onSecondaryContainer = DarkInk,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkLilacSoft,
    onSurfaceVariant = DarkMute,
    outline = BrandLilac,
    error = CrimsonError,
    onError = DarkBg,
)

val FarqShapes = Shapes(
    small = RoundedCornerShape(22.dp),
    medium = RoundedCornerShape(30.dp),
    large = RoundedCornerShape(34.dp),
    extraLarge = RoundedCornerShape(38.dp),
)

@Composable
fun FarqTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkMezoPalette else LightMezoPalette
    val colorScheme = if (darkTheme) MezoDarkColorScheme else MezoLightColorScheme

    CompositionLocalProvider(LocalMezoColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FarqTypography,
            shapes = FarqShapes,
            content = content,
        )
    }
}
