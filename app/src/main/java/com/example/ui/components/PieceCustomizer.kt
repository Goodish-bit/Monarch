package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PiecePreset
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import com.example.chess.PieceType
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.PI

private val PREVIEW_TYPES = listOf(
    PieceType.KING,
    PieceType.QUEEN,
    PieceType.ROOK,
    PieceType.BISHOP,
    PieceType.KNIGHT,
    PieceType.PAWN
)

@Composable
fun PieceCustomizerContent(
    boardTheme: BoardTheme,
    customization: PieceCustomization,
    onSelectPreset: (PiecePreset) -> Unit,
    onSelectStyle: (PieceStyle) -> Unit,
    onSelectLightTint: (PieceTint) -> Unit,
    onSelectDarkTint: (PieceTint) -> Unit,
    showBoardThemes: Boolean = false,
    onSelectBoardTheme: (BoardTheme) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val alienTransition = rememberInfiniteTransition(label = "alienPreviewLife")
    val alienPhase by alienTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "alienPreviewPhase"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live 6x2 board preview of both sides
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, tokens.borderTop, RoundedCornerShape(12.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val cols = 6
                val cellW = size.width / cols
                val cellH = size.height / 2f
                val pieceSize = minOf(cellW, cellH)

                for (row in 0..1) {
                    val color = if (row == 0) PieceColor.BLACK else PieceColor.WHITE
                    for (col in 0 until cols) {
                        val isLight = (row + col) % 2 == 0
                        drawRect(
                            color = if (isLight) boardTheme.lightSquare else boardTheme.darkSquare,
                            topLeft = Offset(col * cellW, row * cellH),
                            size = Size(cellW, cellH)
                        )
                        val left = col * cellW + (cellW - pieceSize) / 2f
                        val top = row * cellH + (cellH - pieceSize) / 2f
                        translate(left = left, top = top) {
                            drawChessPiece(
                                piece = Piece(PREVIEW_TYPES[col], color),
                                s = pieceSize,
                                customization = customization,
                                animPhase = if (customization.style == PieceStyle.WITTY_ALIEN) alienPhase else 0f
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Presets
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "QUICK SETS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PiecePreset.entries) { preset ->
                    val selected = customization.style == preset.style &&
                        customization.lightTint == preset.lightTint &&
                        customization.darkTint == preset.darkTint
                    val presetShape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(presetShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.borderTop,
                                shape = presetShape
                            )
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("piece_preset_${preset.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Canvas(modifier = Modifier.size(28.dp)) {
                            drawChessPiece(
                                piece = Piece(PieceType.KING, PieceColor.WHITE),
                                s = size.minDimension,
                                customization = PieceCustomization(preset.style, preset.lightTint, preset.darkTint),
                                animPhase = if (preset.style == PieceStyle.WITTY_ALIEN) alienPhase else 0f
                            )
                        }
                        Text(
                            text = preset.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Piece Style Selector (live rendered Rook + Knight + King!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "PIECE STYLE",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PieceStyle.entries) { style ->
                    val selected = customization.style == style
                    val previewCustom = customization.copy(style = style)
                    val cardShape = RoundedCornerShape(14.dp)
                    Column(
                        modifier = Modifier
                            .width(136.dp)
                            .clip(cardShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.borderTop,
                                shape = cardShape
                            )
                            .clickable { onSelectStyle(style) }
                            .padding(10.dp)
                            .testTag("piece_style_${style.name.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(boardTheme.darkSquare.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .padding(horizontal = 4.dp)
                            ) {
                                val cell = size.width / 3f
                                val ps = minOf(cell, size.height)
                                val types = listOf(PieceType.PAWN, PieceType.ROOK, PieceType.KING)
                                types.forEachIndexed { idx, t ->
                                    translate(left = idx * cell + (cell - ps) / 2f, top = (size.height - ps) / 2f) {
                                        drawChessPiece(
                                            piece = Piece(t, PieceColor.WHITE),
                                            s = ps,
                                            customization = previewCustom,
                                            animPhase = if (style == PieceStyle.WITTY_ALIEN) alienPhase else 0f
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = style.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Independent Color Swatches for Light & Dark Pieces
        TintSwatchRow(
            label = "WHITE PIECES COLOR",
            selected = customization.lightTint,
            onSelect = onSelectLightTint,
            tagPrefix = "light_tint"
        )
        TintSwatchRow(
            label = "BLACK PIECES COLOR",
            selected = customization.darkTint,
            onSelect = onSelectDarkTint,
            tagPrefix = "dark_tint"
        )

        // 5. Optional Board Theme selector (for in-game bottom sheet)
        if (showBoardThemes) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "BOARD THEME",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = tokens.subtleText
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BoardTheme.entries) { theme ->
                        val selected = theme == boardTheme
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else tokens.borderTop,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectBoardTheme(theme) }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                val h = size.width / 2f
                                drawRect(theme.lightSquare, Offset(0f, 0f), Size(h, h))
                                drawRect(theme.darkSquare, Offset(h, 0f), Size(h, h))
                                drawRect(theme.darkSquare, Offset(0f, h), Size(h, h))
                                drawRect(theme.lightSquare, Offset(h, h), Size(h, h))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = theme.displayName.split(" ").first(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.subtleText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TintSwatchRow(
    label: String,
    selected: PieceTint,
    onSelect: (PieceTint) -> Unit,
    tagPrefix: String
) {
    val tokens = LocalGlassTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.subtleText
            )
            Text(
                text = selected.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PieceTint.entries) { tint ->
                val isSelected = tint == selected
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else tokens.borderTop,
                            shape = CircleShape
                        )
                        .clickable { onSelect(tint) }
                        .testTag("${tagPrefix}_${tint.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(tint.fill)
                            .border(
                                width = 1.dp,
                                color = if (tint == PieceTint.SLATE_INK || tint == PieceTint.CARBON) Color.White.copy(alpha = 0.35f)
                                else Color.Black.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun PieceCustomizerCard(
    boardTheme: BoardTheme,
    customization: PieceCustomization,
    onSelectPreset: (PiecePreset) -> Unit,
    onSelectStyle: (PieceStyle) -> Unit,
    onSelectLightTint: (PieceTint) -> Unit,
    onSelectDarkTint: (PieceTint) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chess Pieces", style = MaterialTheme.typography.titleLarge)
            }
            PieceCustomizerContent(
                boardTheme = boardTheme,
                customization = customization,
                onSelectPreset = onSelectPreset,
                onSelectStyle = onSelectStyle,
                onSelectLightTint = onSelectLightTint,
                onSelectDarkTint = onSelectDarkTint
            )
        }
    }
}
