package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.chess.CheckmateEffect
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CheckmateCutsceneOverlay(
    visible: Boolean,
    effect: CheckmateEffect,
    winnerTitle: String,
    finishingSan: String,
    matedColor: PieceColor,
    pieceCustomization: PieceCustomization,
    playTrigger: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(240)),
        modifier = modifier
    ) {
        val progress = remember { Animatable(0f) }

        LaunchedEffect(playTrigger, effect, visible) {
            if (visible) {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = effect.durationMs, easing = LinearEasing)
                )
            }
        }

        val p = progress.value
        val barScale = if (p < 0.14f) (p / 0.14f) else if (p > 0.88f) ((1f - p) / 0.12f).coerceIn(0f, 1f) else 1f
        val shake = checkmateShakeOffset(effect, p)
        val matedKing = Piece(PieceType.KING, matedColor)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.84f))
                .clickable { onDismiss() }
                .testTag("checkmate_cutscene_overlay")
        ) {
            // Fullscreen bespoke theatrical canvas per finisher
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = shake.x * 1.4f
                        translationY = shake.y * 1.4f
                    }
            ) {
                drawCutsceneStage(
                    effect = effect,
                    progress = p,
                    matedKing = matedKing,
                    pieceCustomization = pieceCustomization
                )
            }

            // Top letterbox bar + skip action
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp * barScale.coerceAtLeast(0.75f))
                    .background(Color.Black)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = effect.displayName.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Black),
                        color = effect.accentColor
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF18181B),
                        modifier = Modifier
                            .size(width = 96.dp, height = 48.dp)
                            .border(1.dp, Color(0xFF3F3F46), CircleShape)
                            .clickable { onDismiss() }
                            .testTag("cutscene_skip_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Skip cutscene", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Skip", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }

            // Bottom letterbox bar + title & move SAN
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (finishingSan.isNotBlank()) "CHECKMATE · $finishingSan" else "CHECKMATE",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                        color = effect.accentColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = winnerTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = effect.subtitle + " · Tap anywhere to continue",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCutsceneStage(
    effect: CheckmateEffect,
    progress: Float,
    matedKing: Piece,
    pieceCustomization: PieceCustomization
) {
    val cx = size.width / 2f
    val cy = size.height * 0.48f
    val arenaSize = minOf(size.width, size.height) * 0.34f
    val center = Offset(cx, cy)
    val topLeft = Offset(cx - arenaSize / 2f, cy - arenaSize / 2f)

    // Wide theatrical radial backdrop wash
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                effect.accentColor.copy(alpha = 0.26f),
                effect.accentColor.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = center,
            radius = size.maxDimension * 0.58f
        ),
        size = size
    )

    // Fullscreen bespoke motif choreography unique per checkmate effect
    when (effect) {
        CheckmateEffect.SLOW_TIME -> {
            // Giant outer horology gears & frozen time shock rings
            val ringR = size.minDimension * 0.40f
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.22f), radius = ringR, center = center, style = Stroke(2f))
            drawCircle(Color.White.copy(alpha = 0.14f), radius = ringR * 0.85f, center = center, style = Stroke(1.5f))
            for (i in 0 until 24) {
                val a = (2.0 * PI * i / 24.0 + progress * 0.4f).toFloat()
                drawLine(
                    color = Color(0xFF7DD3FC).copy(alpha = 0.35f),
                    start = Offset(cx + cos(a) * ringR * 0.92f, cy + sin(a) * ringR * 0.92f),
                    end = Offset(cx + cos(a) * ringR * 1.02f, cy + sin(a) * ringR * 1.02f),
                    strokeWidth = if (i % 2 == 0) 4f else 2f
                )
            }
        }
        CheckmateEffect.SHATTER -> {
            // Fullscreen crystalline fault lines radiating from the king
            val t = (progress * 1.4f).coerceIn(0f, 1f)
            for (i in 0 until 10) {
                val a = (2.0 * PI * i / 10.0 + 0.15).toFloat()
                val len = size.maxDimension * 0.55f * t
                val mid = Offset(cx + cos(a + 0.08f) * len * 0.45f, cy + sin(a + 0.08f) * len * 0.45f)
                val end = Offset(cx + cos(a) * len, cy + sin(a) * len)
                val p = Path().apply { moveTo(cx, cy); lineTo(mid.x, mid.y); lineTo(end.x, end.y) }
                drawPath(p, Color(0xFFFBBF24).copy(alpha = 0.45f * (1f - progress * 0.5f)), style = Stroke(3.5f))
            }
        }
        CheckmateEffect.UFO_ABDUCTION -> {
            // Starfield & vertical emerald tractor beam column across whole screen
            for (i in 0 until 28) {
                val sx = ((i * 197) % 100) / 100f * size.width
                val sy = ((i * 313) % 100) / 100f * size.height * 0.85f
                drawCircle(Color(0xFFA7F3D0).copy(alpha = 0.45f), radius = 2.4f, center = Offset(sx, sy))
            }
        }
        CheckmateEffect.SLICE -> {
            // Screen-wide diagonal katana flash cut
            val slashT = (progress / 0.30f).coerceIn(0f, 1f)
            val fade = (1f - (progress - 0.30f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)
            val start = Offset(0f, size.height * 0.72f)
            val end = Offset(size.width * slashT, size.height * (0.72f - 0.44f * slashT))
            drawLine(Color(0xFFF43F5E).copy(alpha = 0.55f * fade), start, end, strokeWidth = 28f * fade, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.95f * fade), start, end, strokeWidth = 7f * fade, cap = StrokeCap.Round)
        }
        CheckmateEffect.BURN -> {
            // Heat haze columns & soaring embers across stage
            for (i in 0 until 24) {
                val x = (i / 23f) * size.width
                val rise = ((progress * 1.4f + i * 0.13f) % 1f)
                val y = size.height * (0.9f - rise * 0.85f)
                drawCircle(Color(0xFFFB923C).copy(alpha = 0.55f * (1f - rise)), radius = 4.5f, center = Offset(x, y))
            }
        }
        CheckmateEffect.LIGHTNING -> {
            // Multiple sky-to-stage fork bolts
            if (progress in 0.10f..0.46f) {
                val a = sin(((progress - 0.10f) / 0.36f) * PI).toFloat()
                drawRect(Color(0xFFDBEAFE).copy(alpha = 0.25f * a), size = size)
            }
        }
        CheckmateEffect.ICE_FREEZE -> {
            // Frosted corner vignette crystals
            val e = (progress * 1.5f).coerceIn(0f, 1f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFF67E8F9).copy(alpha = 0.28f * e)),
                    center = center,
                    radius = size.minDimension * 0.65f
                ),
                size = size
            )
        }
        CheckmateEffect.BLACK_HOLE -> {
            // Gravitational lens warped rings
            for (i in 1..4) {
                rotate(degrees = progress * (180f + i * 60f), pivot = center) {
                    drawOval(
                        color = Color(0xFFA78BFA).copy(alpha = 0.22f),
                        topLeft = Offset(cx - arenaSize * (0.7f + i * 0.35f), cy - arenaSize * (0.35f + i * 0.15f)),
                        size = Size(arenaSize * (1.4f + i * 0.7f), arenaSize * (0.7f + i * 0.3f)),
                        style = Stroke(2.5f)
                    )
                }
            }
        }
        CheckmateEffect.METEOR_SMASH -> {
            // Diagonal plasma atmosphere streak
            if (progress < 0.45f) {
                val t = progress / 0.45f
                val head = Offset(cx - arenaSize * 2.2f * (1f - t), cy - arenaSize * 2.6f * (1f - t))
                drawLine(Color(0xFFF97316).copy(alpha = 0.65f), Offset(0f, 0f), head, strokeWidth = 18f, cap = StrokeCap.Round)
            }
        }
        CheckmateEffect.GLITCH_DELETE -> {
            // Horizontal RGB scanline distortion bars across whole screen
            for (i in 0 until 18) {
                val barY = ((i * 73 + (progress * 500).toInt()) % 100) / 100f * size.height
                val barColor = if (i % 2 == 0) Color(0xFF22D3EE) else Color(0xFFF43F5E)
                drawRect(barColor.copy(alpha = 0.18f), topLeft = Offset(0f, barY), size = Size(size.width, 4f))
            }
        }
        CheckmateEffect.PORTAL_DROP -> {
            // Dual arcane concentric magic circle runes
            rotate(degrees = progress * 140f, pivot = center) {
                drawCircle(Color(0xFFC084FC).copy(alpha = 0.32f), radius = arenaSize * 1.15f, center = center, style = Stroke(3f))
            }
            rotate(degrees = -progress * 200f, pivot = center) {
                drawRect(
                    color = Color(0xFFC084FC).copy(alpha = 0.25f),
                    topLeft = Offset(cx - arenaSize * 0.8f, cy - arenaSize * 0.8f),
                    size = Size(arenaSize * 1.6f, arenaSize * 1.6f),
                    style = Stroke(2.5f)
                )
            }
        }
        CheckmateEffect.CROWN_CRUSH -> {
            // Imperial vertical golden beams framing the king
            val fade = sin(progress * PI).toFloat().coerceIn(0f, 1f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFFDE047).copy(alpha = 0.24f * fade), Color.Transparent)),
                topLeft = Offset(cx - arenaSize * 0.65f, 0f),
                size = Size(arenaSize * 1.3f, size.height)
            )
        }
        CheckmateEffect.TSUNAMI_WAVE -> {
            // Rising ocean crest spanning full screen width
            val waveY = size.height * (0.85f - 0.32f * sin(progress * PI).toFloat())
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0EA5E9).copy(alpha = 0.32f), Color(0xFF0284C7).copy(alpha = 0.50f))),
                topLeft = Offset(0f, waveY),
                size = Size(size.width, size.height - waveY)
            )
        }
        CheckmateEffect.TORNADO_SPIN -> {
            // Funnel wind arcs circling center
            for (i in 0 until 8) {
                val r = arenaSize * (0.4f + i * 0.16f)
                rotate(degrees = progress * 600f + i * 35f, pivot = center) {
                    drawArc(
                        color = Color(0xFFCBD5E1).copy(alpha = 0.28f),
                        startAngle = 0f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r * 0.5f),
                        size = Size(r * 2f, r),
                        style = Stroke(3f, cap = StrokeCap.Round)
                    )
                }
            }
        }
        CheckmateEffect.ORBITAL_BEAM -> {
            // Orbital targeting reticle & vertical laser pillar
            drawCircle(Color(0xFFEC4899).copy(alpha = 0.35f), radius = arenaSize * 1.25f, center = center, style = Stroke(2.5f))
            drawLine(Color(0xFFEC4899).copy(alpha = 0.35f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 2f)
            drawLine(Color(0xFFEC4899).copy(alpha = 0.35f), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 2f)
        }
        CheckmateEffect.KNIGHT_STAMPEDE -> {
            // Dust cloud ribbons & horizontal cavalry speed streaks
            for (i in 0 until 12) {
                val y = cy - arenaSize * 0.9f + i * arenaSize * 0.16f
                val x = ((progress * 2.2f + i * 0.11f) % 1f) * size.width
                drawLine(Color(0xFFF59E0B).copy(alpha = 0.40f), Offset(x - 110f, y), Offset(x, y), strokeWidth = 4f, cap = StrokeCap.Round)
            }
        }
    }

    // Grounded arena pedestal under the mated king
    drawRoundRect(
        color = Color(0xFF141418),
        topLeft = topLeft,
        size = Size(arenaSize, arenaSize),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = effect.accentColor.copy(alpha = 0.65f),
        topLeft = topLeft,
        size = Size(arenaSize, arenaSize),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
        style = Stroke(width = 3f)
    )

    // Render full checkmate overlay + transformed mated king at magnified scale!
    drawMatedKingWithEffect(
        piece = matedKing,
        topLeft = topLeft,
        cellSize = arenaSize,
        effect = effect,
        mp = progress,
        customization = pieceCustomization
    )
    drawCheckmateOverlay(
        effect = effect,
        center = center,
        topLeft = topLeft,
        cellSize = arenaSize,
        matedKingPiece = matedKing,
        mp = progress,
        matePulse = 1.0f + 0.06f * sin(progress * 18f),
        pieceCustomization = pieceCustomization,
        vignetteRadiusCells = 2.6f
    )
}
