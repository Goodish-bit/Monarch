package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.CheckmateEffect
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay

private fun iconForEffect(effect: CheckmateEffect): ImageVector = when (effect) {
    CheckmateEffect.SLOW_TIME -> Icons.Outlined.SlowMotionVideo
    CheckmateEffect.SHATTER -> Icons.Outlined.Bolt
    CheckmateEffect.UFO_ABDUCTION -> Icons.Outlined.RocketLaunch
    CheckmateEffect.SLICE -> Icons.Outlined.ContentCut
    CheckmateEffect.BURN -> Icons.Outlined.LocalFireDepartment
}

@Composable
fun CheckmateEffectCustomizerContent(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    selectedEffect: CheckmateEffect,
    onSelectEffect: (CheckmateEffect) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    var replayKey by remember { mutableIntStateOf(0) }
    val previewProgress = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "previewPulse")
    val matePulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "previewMatePulse"
    )

    // Plays the selected effect immediately and loops gently so the user can see it live
    LaunchedEffect(selectedEffect, replayKey) {
        while (true) {
            previewProgress.snapTo(0f)
            previewProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = selectedEffect.durationMs, easing = LinearEasing)
            )
            delay(650L)
        }
    }

    val shake = checkmateShakeOffset(selectedEffect, previewProgress.value)
    val previewShape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live mini-board stage (tap anywhere to replay instantly)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(previewShape)
                .background(Color(0xFF09090B))
                .border(1.5.dp, selectedEffect.accentColor.copy(alpha = 0.55f), previewShape)
                .clickable { replayKey++ }
                .testTag("checkmate_preview_stage")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = shake.x * 0.65f
                        translationY = shake.y * 0.65f
                    }
            ) {
                val cellSize = minOf(size.height / 2.2f, size.width / 3.8f)
                val center = Offset(size.width * 0.5f, size.height * 0.58f)
                val topLeft = Offset(center.x - cellSize * 0.5f, center.y - cellSize * 0.5f)
                val demoKing = Piece(PieceType.KING, PieceColor.BLACK)

                // Draw crisp 5x3 checkered patch centered around the king
                for (row in -2..1) {
                    for (col in -3..3) {
                        val isLight = ((row + col) and 1) == 0
                        val sx = topLeft.x + col * cellSize
                        val sy = topLeft.y + row * cellSize
                        if (sx + cellSize < 0f || sx > size.width || sy + cellSize < 0f || sy > size.height) continue
                        drawRect(
                            color = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare,
                            topLeft = Offset(sx, sy),
                            size = Size(cellSize, cellSize)
                        )
                    }
                }

                // Draw animated king
                drawMatedKingWithEffect(
                    piece = demoKing,
                    topLeft = topLeft,
                    cellSize = cellSize,
                    effect = selectedEffect,
                    mp = previewProgress.value,
                    customization = pieceCustomization
                )

                // Draw full effect overlay
                drawCheckmateOverlay(
                    effect = selectedEffect,
                    center = center,
                    topLeft = topLeft,
                    cellSize = cellSize,
                    matedKingPiece = demoKing,
                    mp = previewProgress.value,
                    matePulse = matePulse,
                    pieceCustomization = pieceCustomization,
                    vignetteRadiusCells = 2.6f
                )
            }

            // Minimalist top-left label pill & top-right replay hint
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.68f))
                        .border(1.dp, selectedEffect.accentColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = selectedEffect.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = selectedEffect.accentColor
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Replay,
                            contentDescription = "Tap to replay preview",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Tap to replay",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Description caption
        Text(
            text = selectedEffect.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.subtleText
        )

        // Horizontal selector chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CheckmateEffect.entries) { effect ->
                val isSelected = effect == selectedEffect
                val chipShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(chipShape)
                        .background(
                            if (isSelected) effect.accentColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) effect.accentColor else tokens.borderTop,
                            shape = chipShape
                        )
                        .clickable {
                            onSelectEffect(effect)
                            replayKey++
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("checkmate_effect_${effect.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = iconForEffect(effect),
                        contentDescription = null,
                        tint = if (isSelected) effect.accentColor else tokens.subtleText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = effect.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isSelected) effect.accentColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = effect.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckmateEffectCustomizerCard(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    selectedEffect: CheckmateEffect,
    onSelectEffect: (CheckmateEffect) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    tint = selectedEffect.accentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Checkmate Effects", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Pick how the king falls on mate",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassTokens.current.subtleText
                    )
                }
            }
            CheckmateEffectCustomizerContent(
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedEffect = selectedEffect,
                onSelectEffect = onSelectEffect
            )
        }
    }
}
