package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors

@Composable
fun MeshGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalMezoColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
        content = content,
    )
}

@Composable
fun MezoCapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = BrandLilac,
    contentColor: Color = BrandCharcoal,
    elevationDp: androidx.compose.ui.unit.Dp = 0.dp,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevationDp,
            pressedElevation = 0.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.35f),
            disabledContentColor = contentColor.copy(alpha = 0.55f),
        ),
        contentPadding = contentPadding,
        modifier = modifier.height(52.dp),
        content = content,
    )
}

@Composable
fun BlackCapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = BrandLilac,
    contentColor: Color = BrandCharcoal,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = MezoCapsuleButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    containerColor = containerColor,
    contentColor = contentColor,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun WhiteCapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalMezoColors.current
    MezoCapsuleButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = palette.card,
        contentColor = palette.ink,
        elevationDp = if (palette.isDark) 0.dp else 4.dp,
        contentPadding = contentPadding,
        content = content,
    )
}

@Composable
fun YellowCapsuleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = MezoCapsuleButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    containerColor = BrandYellow,
    contentColor = BrandCharcoal,
    contentPadding = contentPadding,
    content = content,
)
