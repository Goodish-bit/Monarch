package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassTokens

@Composable
fun LiquidAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassTokens.current
    val transition = rememberInfiniteTransition(label = "aurora")
    val driftX by transition.animateFloat(
        initialValue = -0.08f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX"
    )
    val driftY by transition.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftY"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.canvasBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Emerald orb top-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.auroraEmerald, Color.Transparent),
                    center = Offset(w * (0.20f + driftX), h * (0.14f + driftY)),
                    radius = w * 0.72f
                ),
                center = Offset(w * (0.20f + driftX), h * (0.14f + driftY)),
                radius = w * 0.72f
            )
            // Gold orb mid-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.auroraGold, Color.Transparent),
                    center = Offset(w * (0.86f - driftX), h * (0.42f - driftY)),
                    radius = w * 0.65f
                ),
                center = Offset(w * (0.86f - driftX), h * (0.42f - driftY)),
                radius = w * 0.65f
            )
            // Sapphire orb bottom-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.auroraSapphire, Color.Transparent),
                    center = Offset(w * (0.25f - driftY), h * (0.88f + driftX)),
                    radius = w * 0.68f
                ),
                center = Offset(w * (0.25f - driftY), h * (0.88f + driftX)),
                radius = w * 0.68f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassTokens.current
    val fillBrush = Brush.linearGradient(
        colors = listOf(glass.panelTop, glass.panelBottom)
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(glass.borderTop, glass.borderBottom)
    )
    val baseModifier = modifier
        .clip(shape)
        .background(fillBrush)
        .border(borderWidth, borderBrush, shape)
    val clickableModifier = if (onClick != null) {
        baseModifier.clickable(onClick = onClick)
    } else {
        baseModifier
    }

    Box(
        modifier = clickableModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassPillButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val glass = LocalGlassTokens.current
    val bgBrush = if (selected) {
        Brush.linearGradient(listOf(accentColor.copy(alpha = 0.30f), accentColor.copy(alpha = 0.14f)))
    } else {
        Brush.linearGradient(listOf(glass.panelTop, glass.panelBottom))
    }
    val borderColor = if (selected) accentColor.copy(alpha = 0.65f) else glass.borderTop

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(bgBrush)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun GlassBadge(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.42f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1
        )
    }
}
