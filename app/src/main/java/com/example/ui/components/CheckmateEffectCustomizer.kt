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
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Adjust
import androidx.compose.material.icons.outlined.Speed
import com.example.chess.BoardFrameStyle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.PromotionEffect
import com.example.chess.SoundPack
import com.example.chess.UnlockStats
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay

private fun iconForEffect(effect: CheckmateEffect): ImageVector = when (effect) {
    CheckmateEffect.SLOW_TIME -> Icons.Outlined.SlowMotionVideo
    CheckmateEffect.SHATTER -> Icons.Outlined.Bolt
    CheckmateEffect.UFO_ABDUCTION -> Icons.Outlined.RocketLaunch
    CheckmateEffect.SLICE -> Icons.Outlined.ContentCut
    CheckmateEffect.BURN -> Icons.Outlined.LocalFireDepartment
    CheckmateEffect.LIGHTNING -> Icons.Outlined.ElectricBolt
    CheckmateEffect.ICE_FREEZE -> Icons.Outlined.AcUnit
    CheckmateEffect.BLACK_HOLE -> Icons.Outlined.Public
    CheckmateEffect.METEOR_SMASH -> Icons.Outlined.AutoAwesome
    CheckmateEffect.GLITCH_DELETE -> Icons.Outlined.BugReport
    CheckmateEffect.PORTAL_DROP -> Icons.Outlined.BlurOn
    CheckmateEffect.CROWN_CRUSH -> Icons.Outlined.EmojiEvents
    CheckmateEffect.TSUNAMI_WAVE -> Icons.Outlined.Water
    CheckmateEffect.TORNADO_SPIN -> Icons.Outlined.Air
    CheckmateEffect.ORBITAL_BEAM -> Icons.Outlined.Adjust
    CheckmateEffect.KNIGHT_STAMPEDE -> Icons.Outlined.Speed
}

@Composable
fun CheckmateEffectCustomizerContent(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    selectedEffect: CheckmateEffect,
    captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    promotionEffect: PromotionEffect = PromotionEffect.ASCENSION_HALO,
    soundPack: SoundPack = SoundPack.WOOD,
    atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    boardTexture: BoardTexture = BoardTexture.NONE,
    visualSettings: BoardVisualSettings = BoardVisualSettings(),
    unlockStats: UnlockStats = UnlockStats(),
    onSelectEffect: (CheckmateEffect) -> Unit,
    onSelectCaptureEffect: (CaptureEffect) -> Unit = {},
    onSelectPromotionEffect: (PromotionEffect) -> Unit = {},
    onSelectSoundPack: (SoundPack) -> Unit = {},
    onSelectAtmosphere: (BoardAtmosphere) -> Unit = {},
    onSelectBoardTexture: (BoardTexture) -> Unit = {},
    onUpdateVisualSettings: ((BoardVisualSettings) -> BoardVisualSettings) -> Unit = {},
    showExtendedControls: Boolean = false,
    moveTrailsEnabled: Boolean = true,
    pieceGlowAuras: Boolean = true,
    onToggleMoveTrails: (Boolean) -> Unit = {},
    onTogglePieceGlows: (Boolean) -> Unit = {},
    onPreviewSound: (CheckmateEffect) -> Unit = {},
    onPreviewPromotionSound: (PromotionEffect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    var previewingEffect by remember(selectedEffect) { mutableStateOf(selectedEffect) }
    var replayKey by remember { mutableIntStateOf(0) }
    var captureReplayKey by remember { mutableIntStateOf(0) }
    var promotionReplayKey by remember { mutableIntStateOf(0) }
    val previewProgress = remember { Animatable(0f) }
    val captureProgress = remember { Animatable(1f) }
    val promotionProgress = remember { Animatable(1f) }

    val isPreviewUnlocked = previewingEffect.isUnlocked(unlockStats)

    val pulseTransition = rememberInfiniteTransition(label = "previewPulse")
    val matePulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "previewMatePulse"
    )

    LaunchedEffect(previewingEffect, replayKey) {
        while (true) {
            previewProgress.snapTo(0f)
            previewProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = previewingEffect.durationMs, easing = LinearEasing)
            )
            delay(650L)
        }
    }

    LaunchedEffect(captureEffect, captureReplayKey) {
        if (captureReplayKey > 0) {
            captureProgress.snapTo(0f)
            captureProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(promotionEffect, promotionReplayKey) {
        if (promotionReplayKey > 0) {
            promotionProgress.snapTo(0f)
            promotionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 860, easing = FastOutSlowInEasing)
            )
        }
    }

    val shake = checkmateShakeOffset(previewingEffect, previewProgress.value)
    val previewShape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live mini-board stage (tap anywhere to replay + hear sound)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(previewShape)
                .background(Color(0xFF09090B))
                .border(1.5.dp, previewingEffect.accentColor.copy(alpha = 0.55f), previewShape)
                .clickable {
                    replayKey++
                    onPreviewSound(previewingEffect)
                }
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

                if (promotionProgress.value < 0.99f) {
                    translate(left = topLeft.x, top = topLeft.y) {
                        drawChessPiece(Piece(PieceType.QUEEN, PieceColor.WHITE), cellSize, pieceCustomization)
                    }
                    drawPromotionEffect(
                        effect = promotionEffect,
                        center = center,
                        cellSize = cellSize,
                        progress = promotionProgress.value
                    )
                } else if (captureProgress.value < 0.99f) {
                    drawCaptureEffect(
                        effect = captureEffect,
                        center = center,
                        cellSize = cellSize,
                        progress = captureProgress.value,
                        accentFallback = boardTheme.accent
                    )
                } else {
                    drawMatedKingWithEffect(
                        piece = demoKing,
                        topLeft = topLeft,
                        cellSize = cellSize,
                        effect = previewingEffect,
                        mp = previewProgress.value,
                        customization = pieceCustomization
                    )
                    drawCheckmateOverlay(
                        effect = previewingEffect,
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
            }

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
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.dp, previewingEffect.accentColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (!isPreviewUnlocked) {
                            Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = previewingEffect.accentColor, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = previewingEffect.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = previewingEffect.accentColor
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.66f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Outlined.VolumeUp, contentDescription = "Sound", tint = Color.White, modifier = Modifier.size(13.dp))
                        Icon(Icons.Outlined.Replay, contentDescription = "Replay", tint = Color.White, modifier = Modifier.size(13.dp))
                        Text(text = "Tap", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }

        // Caption / unlock status
        if (isPreviewUnlocked) {
            Text(
                text = previewingEffect.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.subtleText
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = previewingEffect.accentColor, modifier = Modifier.size(14.dp))
                Text(
                    text = "Previewing · Unlock: ${previewingEffect.unlockLabel}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = previewingEffect.accentColor
                )
            }
        }

        // 8 Finisher selector chips (locked ones are still live-previewable!)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CheckmateEffect.entries) { effect ->
                val unlocked = effect.isUnlocked(unlockStats)
                val isSelected = effect == selectedEffect
                val isPreviewing = effect == previewingEffect
                val chipShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(chipShape)
                        .background(
                            when {
                                isSelected -> effect.accentColor.copy(alpha = 0.18f)
                                isPreviewing -> effect.accentColor.copy(alpha = 0.08f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .border(
                            width = if (isSelected || isPreviewing) 1.5.dp else 1.dp,
                            color = if (isSelected || isPreviewing) effect.accentColor else tokens.borderTop,
                            shape = chipShape
                        )
                        .clickable {
                            previewingEffect = effect
                            replayKey++
                            onPreviewSound(effect)
                            if (unlocked) onSelectEffect(effect)
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("checkmate_effect_${effect.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = iconForEffect(effect),
                        contentDescription = null,
                        tint = if (isSelected || isPreviewing) effect.accentColor else tokens.subtleText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = effect.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isSelected || isPreviewing) effect.accentColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    when {
                        !unlocked -> Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Locked",
                            tint = tokens.subtleText,
                            modifier = Modifier.size(14.dp)
                        )
                        isSelected -> Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = "Selected",
                            tint = effect.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Capture FX selector row
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "CAPTURE FX",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tokens.subtleText
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CaptureEffect.entries) { fx ->
                val active = fx == captureEffect
                val chipShape = RoundedCornerShape(10.dp)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(chipShape)
                        .background(
                            if (active) fx.accentColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) fx.accentColor else tokens.borderTop,
                            shape = chipShape
                        )
                        .clickable {
                            onSelectCaptureEffect(fx)
                            captureReplayKey++
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("capture_effect_${fx.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = fx.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (active) fx.accentColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    if (active) {
                        Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = fx.accentColor, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Promotion FX selector row (5 effects)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "PROMOTION FX",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tokens.subtleText
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PromotionEffect.entries) { fx ->
                val active = fx == promotionEffect
                val chipShape = RoundedCornerShape(10.dp)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(chipShape)
                        .background(
                            if (active) fx.accentColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) fx.accentColor else tokens.borderTop,
                            shape = chipShape
                        )
                        .clickable {
                            onSelectPromotionEffect(fx)
                            promotionReplayKey++
                            onPreviewPromotionSound(fx)
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("promotion_effect_${fx.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = fx.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (active) fx.accentColor else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    if (active) {
                        Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = fx.accentColor, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        if (showExtendedControls) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "SOUND PACK",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SoundPack.entries) { pack ->
                    val active = pack == soundPack
                    FilterChip(
                        selected = active,
                        onClick = { onSelectSoundPack(pack) },
                        label = { Text(pack.displayName) }
                    )
                }
            }

            Text(
                text = "ATMOSPHERE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BoardAtmosphere.entries) { atm ->
                    FilterChip(
                        selected = atm == atmosphere,
                        onClick = { onSelectAtmosphere(atm) },
                        label = { Text(atm.displayName) }
                    )
                }
            }

            Text(
                text = "BOARD TEXTURE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BoardTexture.entries) { tex ->
                    FilterChip(
                        selected = tex == boardTexture,
                        onClick = { onSelectBoardTexture(tex) },
                        label = { Text(tex.displayName) }
                    )
                }
            }

            Text(
                text = "BOARD FEEL & VISUALS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = visualSettings.showCoordinates,
                        onClick = { onUpdateVisualSettings { it.copy(showCoordinates = !it.showCoordinates) } },
                        label = { Text("Coords") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.showLegalDots,
                        onClick = { onUpdateVisualSettings { it.copy(showLegalDots = !it.showLegalDots) } },
                        label = { Text("Legal Dots") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.showLastMove,
                        onClick = { onUpdateVisualSettings { it.copy(showLastMove = !it.showLastMove) } },
                        label = { Text("Last Move") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.dragToMove,
                        onClick = { onUpdateVisualSettings { it.copy(dragToMove = !it.dragToMove) } },
                        label = { Text("Drag Move") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.threatVision,
                        onClick = { onUpdateVisualSettings { it.copy(threatVision = !it.threatVision) } },
                        label = { Text("Threat Vision") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.blindfoldMode,
                        onClick = { onUpdateVisualSettings { it.copy(blindfoldMode = !it.blindfoldMode) } },
                        label = { Text("Blindfold") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.voiceCallouts,
                        onClick = { onUpdateVisualSettings { it.copy(voiceCallouts = !it.voiceCallouts) } },
                        label = { Text("Voice Callouts") }
                    )
                }
                item {
                    FilterChip(
                        selected = moveTrailsEnabled,
                        onClick = { onToggleMoveTrails(!moveTrailsEnabled) },
                        label = { Text("Move Trails") }
                    )
                }
                item {
                    FilterChip(
                        selected = pieceGlowAuras,
                        onClick = { onTogglePieceGlows(!pieceGlowAuras) },
                        label = { Text("Piece Glows") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.autoQueen,
                        onClick = { onUpdateVisualSettings { it.copy(autoQueen = !it.autoQueen) } },
                        label = { Text("Auto-Queen") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.confirmMove,
                        onClick = { onUpdateVisualSettings { it.copy(confirmMove = !it.confirmMove) } },
                        label = { Text("Confirm Move") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.showAttackHeatmap,
                        onClick = { onUpdateVisualSettings { it.copy(showAttackHeatmap = !it.showAttackHeatmap) } },
                        label = { Text("Attack Heatmap") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.autoFlipPassPlay,
                        onClick = { onUpdateVisualSettings { it.copy(autoFlipPassPlay = !it.autoFlipPassPlay) } },
                        label = { Text("Auto-Flip P&P") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.showMaterialDiffOnly,
                        onClick = { onUpdateVisualSettings { it.copy(showMaterialDiffOnly = !it.showMaterialDiffOnly) } },
                        label = { Text("Net Material") }
                    )
                }
            }

            Text(
                text = "BOARD FRAME & MOTION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BoardFrameStyle.entries) { frame ->
                    FilterChip(
                        selected = visualSettings.boardFrameStyle == frame,
                        onClick = { onUpdateVisualSettings { it.copy(boardFrameStyle = frame) } },
                        label = { Text(frame.displayName) }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.boardCornerRadiusDp == 16,
                        onClick = {
                            val next = when (visualSettings.boardCornerRadiusDp) {
                                0 -> 10
                                10 -> 16
                                else -> 0
                            }
                            onUpdateVisualSettings { it.copy(boardCornerRadiusDp = next) }
                        },
                        label = { Text("Radius ${visualSettings.boardCornerRadiusDp}dp") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.pieceScalePct != 100,
                        onClick = {
                            val next = when (visualSettings.pieceScalePct) {
                                85 -> 100
                                100 -> 108
                                else -> 85
                            }
                            onUpdateVisualSettings { it.copy(pieceScalePct = next) }
                        },
                        label = { Text("Pieces ${visualSettings.pieceScalePct}%") }
                    )
                }
                item {
                    FilterChip(
                        selected = visualSettings.animSpeedPct != 100,
                        onClick = {
                            val next = when (visualSettings.animSpeedPct) {
                                65 -> 100
                                100 -> 140
                                else -> 65
                            }
                            onUpdateVisualSettings { it.copy(animSpeedPct = next) }
                        },
                        label = {
                            Text(
                                when {
                                    visualSettings.animSpeedPct < 90 -> "Speed Fast"
                                    visualSettings.animSpeedPct > 110 -> "Speed Smooth"
                                    else -> "Speed Normal"
                                }
                            )
                        }
                    )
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
    captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    promotionEffect: PromotionEffect = PromotionEffect.ASCENSION_HALO,
    soundPack: SoundPack = SoundPack.WOOD,
    atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    boardTexture: BoardTexture = BoardTexture.NONE,
    visualSettings: BoardVisualSettings = BoardVisualSettings(),
    unlockStats: UnlockStats = UnlockStats(),
    onSelectEffect: (CheckmateEffect) -> Unit,
    onSelectCaptureEffect: (CaptureEffect) -> Unit = {},
    onSelectPromotionEffect: (PromotionEffect) -> Unit = {},
    onSelectSoundPack: (SoundPack) -> Unit = {},
    onSelectAtmosphere: (BoardAtmosphere) -> Unit = {},
    onSelectBoardTexture: (BoardTexture) -> Unit = {},
    onUpdateVisualSettings: ((BoardVisualSettings) -> BoardVisualSettings) -> Unit = {},
    moveTrailsEnabled: Boolean = true,
    pieceGlowAuras: Boolean = true,
    onToggleMoveTrails: (Boolean) -> Unit = {},
    onTogglePieceGlows: (Boolean) -> Unit = {},
    onPreviewSound: (CheckmateEffect) -> Unit = {},
    onPreviewPromotionSound: (PromotionEffect) -> Unit = {},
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
                    Text("Board FX & Sound Studio", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "16 finishers · 5 promotion FX · 10 sound packs",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalGlassTokens.current.subtleText
                    )
                }
            }
            CheckmateEffectCustomizerContent(
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedEffect = selectedEffect,
                captureEffect = captureEffect,
                promotionEffect = promotionEffect,
                soundPack = soundPack,
                atmosphere = atmosphere,
                boardTexture = boardTexture,
                visualSettings = visualSettings,
                unlockStats = unlockStats,
                onSelectEffect = onSelectEffect,
                onSelectCaptureEffect = onSelectCaptureEffect,
                onSelectPromotionEffect = onSelectPromotionEffect,
                onSelectSoundPack = onSelectSoundPack,
                onSelectAtmosphere = onSelectAtmosphere,
                onSelectBoardTexture = onSelectBoardTexture,
                onUpdateVisualSettings = onUpdateVisualSettings,
                showExtendedControls = true,
                moveTrailsEnabled = moveTrailsEnabled,
                pieceGlowAuras = pieceGlowAuras,
                onToggleMoveTrails = onToggleMoveTrails,
                onTogglePieceGlows = onTogglePieceGlows,
                onPreviewSound = onPreviewSound,
                onPreviewPromotionSound = onPreviewPromotionSound
            )
        }
    }
}
