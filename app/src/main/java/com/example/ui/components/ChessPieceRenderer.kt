package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.PieceType

/**
 * Dispatches to the selected custom chess piece style and user tint configuration.
 */
fun DrawScope.drawChessPiece(
    piece: Piece,
    s: Float,
    customization: PieceCustomization = PieceCustomization(),
    animPhase: Float = 0f
) {
    val tint = customization.tintFor(piece.color)
    when (customization.style) {
        PieceStyle.GOLDEN_MODERN -> drawGoldenModernPiece(piece, s, tint)
        PieceStyle.CLASSIC_INK -> drawClassicInkPiece(piece, s, tint)
        PieceStyle.ROYAL_NEO -> drawRoyalNeoPiece(piece, s, tint)
        PieceStyle.MINIMAL_FLAT -> drawMinimalFlatPiece(piece, s, tint)
        PieceStyle.WITTY_ALIEN -> drawWittyAlienPiece(piece, s, tint, animPhase)
        else -> drawExtendedChessPiece(piece, s, customization.style, tint)
    }
}

private fun isDarkFill(tint: PieceTint): Boolean {
    val lum = 0.299f * tint.fill.red + 0.587f * tint.fill.green + 0.114f * tint.fill.blue
    return lum < 0.42f
}

/**
 * Style 1: CLASSIC INK — inspired by crisp bold black-outlined white & solid silhouette black
 * tournament line-art (rounded 3-tier pawn, sturdy flanged rook, curving knight, mitred bishop
 * with + cutout, 5-point spiky queen crown, double-lobed king with cross).
 */
private fun DrawScope.drawClassicInkPiece(piece: Piece, s: Float, tint: PieceTint) {
    val isDark = isDarkFill(tint)
    val fillColor = tint.fill
    val strokeColor = if (isDark) tint.detail.copy(alpha = 0.0f) else tint.stroke
    val innerDetailColor = if (isDark) tint.detail else tint.stroke
    val outerRimColor = if (isDark) Color.White.copy(alpha = 0.28f) else tint.stroke
    val outline = Stroke(width = s * (if (isDark) 0.025f else 0.044f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val innerStroke = Stroke(width = s * 0.036f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Subtle grounding shadow so white/black pieces pop cleanly off every board tile
    drawOval(
        color = Color.Black.copy(alpha = if (isDark) 0.30f else 0.20f),
        topLeft = Offset(s * 0.18f, s * 0.81f),
        size = Size(s * 0.64f, s * 0.10f)
    )

    fun finishPath(path: Path) {
        drawPath(path, color = fillColor)
        if (isDark) {
            drawPath(path, color = outerRimColor, style = outline)
        } else {
            drawPath(path, color = strokeColor, style = outline)
        }
    }

    when (piece.type) {
        PieceType.PAWN -> {
            // Classic rounded 3-tier silhouette (from Image 2)
            val body = Path().apply {
                moveTo(s * 0.22f, s * 0.84f)
                quadraticTo(s * 0.19f, s * 0.62f, s * 0.39f, s * 0.56f)
                quadraticTo(s * 0.28f, s * 0.45f, s * 0.42f, s * 0.38f)
                quadraticTo(s * 0.33f, s * 0.20f, s * 0.50f, s * 0.20f)
                quadraticTo(s * 0.67f, s * 0.20f, s * 0.58f, s * 0.38f)
                quadraticTo(s * 0.72f, s * 0.45f, s * 0.61f, s * 0.56f)
                quadraticTo(s * 0.81f, s * 0.62f, s * 0.78f, s * 0.84f)
                close()
            }
            finishPath(body)
        }

        PieceType.ROOK -> {
            val body = Path().apply {
                moveTo(s * 0.19f, s * 0.84f)
                lineTo(s * 0.81f, s * 0.84f)
                lineTo(s * 0.81f, s * 0.74f)
                lineTo(s * 0.74f, s * 0.70f)
                lineTo(s * 0.71f, s * 0.60f)
                lineTo(s * 0.67f, s * 0.38f)
                lineTo(s * 0.76f, s * 0.30f)
                lineTo(s * 0.76f, s * 0.15f)
                lineTo(s * 0.62f, s * 0.15f)
                lineTo(s * 0.62f, s * 0.23f)
                lineTo(s * 0.55f, s * 0.23f)
                lineTo(s * 0.55f, s * 0.15f)
                lineTo(s * 0.45f, s * 0.15f)
                lineTo(s * 0.45f, s * 0.23f)
                lineTo(s * 0.38f, s * 0.23f)
                lineTo(s * 0.38f, s * 0.15f)
                lineTo(s * 0.24f, s * 0.15f)
                lineTo(s * 0.24f, s * 0.30f)
                lineTo(s * 0.33f, s * 0.38f)
                lineTo(s * 0.29f, s * 0.60f)
                lineTo(s * 0.26f, s * 0.70f)
                lineTo(s * 0.19f, s * 0.74f)
                close()
            }
            finishPath(body)
            // Crisp horizontal bands
            drawLine(innerDetailColor, Offset(s * 0.26f, s * 0.30f), Offset(s * 0.74f, s * 0.30f), strokeWidth = s * 0.032f)
            drawLine(innerDetailColor, Offset(s * 0.32f, s * 0.38f), Offset(s * 0.68f, s * 0.38f), strokeWidth = s * 0.032f)
            drawLine(innerDetailColor, Offset(s * 0.29f, s * 0.66f), Offset(s * 0.71f, s * 0.66f), strokeWidth = s * 0.032f)
            drawLine(innerDetailColor, Offset(s * 0.21f, s * 0.75f), Offset(s * 0.79f, s * 0.75f), strokeWidth = s * 0.032f)
        }

        PieceType.KNIGHT -> {
            val body = Path().apply {
                moveTo(s * 0.23f, s * 0.84f)
                lineTo(s * 0.79f, s * 0.84f)
                quadraticTo(s * 0.81f, s * 0.56f, s * 0.72f, s * 0.34f)
                quadraticTo(s * 0.64f, s * 0.16f, s * 0.44f, s * 0.17f)
                lineTo(s * 0.38f, s * 0.12f)
                lineTo(s * 0.36f, s * 0.21f)
                lineTo(s * 0.29f, s * 0.16f)
                lineTo(s * 0.29f, s * 0.27f)
                quadraticTo(s * 0.17f, s * 0.40f, s * 0.18f, s * 0.50f)
                quadraticTo(s * 0.22f, s * 0.58f, s * 0.31f, s * 0.54f)
                lineTo(s * 0.44f, s * 0.45f)
                quadraticTo(s * 0.48f, s * 0.58f, s * 0.26f, s * 0.73f)
                quadraticTo(s * 0.23f, s * 0.78f, s * 0.23f, s * 0.84f)
                close()
            }
            finishPath(body)
            // Eye + nostril + mane curve
            drawCircle(innerDetailColor, radius = s * 0.028f, center = Offset(s * 0.39f, s * 0.32f))
            drawCircle(innerDetailColor, radius = s * 0.020f, center = Offset(s * 0.25f, s * 0.48f))
            val mane = Path().apply {
                moveTo(s * 0.50f, s * 0.21f)
                quadraticTo(s * 0.69f, s * 0.36f, s * 0.70f, s * 0.78f)
            }
            drawPath(mane, color = innerDetailColor, style = Stroke(width = s * 0.026f, cap = StrokeCap.Round))
            drawLine(innerDetailColor, Offset(s * 0.25f, s * 0.77f), Offset(s * 0.77f, s * 0.77f), strokeWidth = s * 0.03f)
        }

        PieceType.BISHOP -> {
            // Sweeping ribbon base (distinctive Image 2 silhouette)
            val ribbons = Path().apply {
                moveTo(s * 0.15f, s * 0.80f)
                quadraticTo(s * 0.32f, s * 0.66f, s * 0.50f, s * 0.73f)
                quadraticTo(s * 0.68f, s * 0.66f, s * 0.85f, s * 0.80f)
                lineTo(s * 0.81f, s * 0.86f)
                quadraticTo(s * 0.65f, s * 0.74f, s * 0.50f, s * 0.80f)
                quadraticTo(s * 0.35f, s * 0.74f, s * 0.19f, s * 0.86f)
                close()
            }
            finishPath(ribbons)
            // Domed body
            val body = Path().apply {
                moveTo(s * 0.34f, s * 0.69f)
                quadraticTo(s * 0.29f, s * 0.56f, s * 0.34f, s * 0.49f)
                quadraticTo(s * 0.26f, s * 0.31f, s * 0.50f, s * 0.19f)
                quadraticTo(s * 0.74f, s * 0.31f, s * 0.66f, s * 0.49f)
                quadraticTo(s * 0.71f, s * 0.56f, s * 0.66f, s * 0.69f)
                close()
            }
            finishPath(body)
            // Top finial orb
            drawCircle(fillColor, radius = s * 0.056f, center = Offset(s * 0.50f, s * 0.145f))
            drawCircle(if (isDark) outerRimColor else strokeColor, radius = s * 0.056f, center = Offset(s * 0.50f, s * 0.145f), style = outline)
            // Crisp collar + cross cutout inside bishop mitre
            drawLine(innerDetailColor, Offset(s * 0.35f, s * 0.52f), Offset(s * 0.65f, s * 0.52f), strokeWidth = s * 0.032f)
            drawLine(innerDetailColor, Offset(s * 0.34f, s * 0.61f), Offset(s * 0.66f, s * 0.61f), strokeWidth = s * 0.032f)
            drawLine(innerDetailColor, Offset(s * 0.50f, s * 0.29f), Offset(s * 0.50f, s * 0.44f), strokeWidth = s * 0.038f, cap = StrokeCap.Round)
            drawLine(innerDetailColor, Offset(s * 0.42f, s * 0.365f), Offset(s * 0.58f, s * 0.365f), strokeWidth = s * 0.038f, cap = StrokeCap.Round)
        }

        PieceType.QUEEN -> {
            // 5-point spiky crown (from Image 2)
            val body = Path().apply {
                moveTo(s * 0.27f, s * 0.84f)
                lineTo(s * 0.73f, s * 0.84f)
                lineTo(s * 0.75f, s * 0.66f)
                lineTo(s * 0.84f, s * 0.30f)
                lineTo(s * 0.68f, s * 0.50f)
                lineTo(s * 0.66f, s * 0.22f)
                lineTo(s * 0.56f, s * 0.48f)
                lineTo(s * 0.50f, s * 0.19f)
                lineTo(s * 0.44f, s * 0.48f)
                lineTo(s * 0.34f, s * 0.22f)
                lineTo(s * 0.32f, s * 0.50f)
                lineTo(s * 0.16f, s * 0.30f)
                lineTo(s * 0.25f, s * 0.66f)
                close()
            }
            finishPath(body)
            val orbs = listOf(
                Offset(s * 0.15f, s * 0.27f),
                Offset(s * 0.33f, s * 0.20f),
                Offset(s * 0.50f, s * 0.17f),
                Offset(s * 0.67f, s * 0.20f),
                Offset(s * 0.85f, s * 0.27f)
            )
            orbs.forEach { o ->
                drawCircle(fillColor, radius = s * 0.044f, center = o)
                drawCircle(if (isDark) outerRimColor else strokeColor, radius = s * 0.044f, center = o, style = outline)
            }
            // Curved double base band
            drawArc(
                color = innerDetailColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(s * 0.25f, s * 0.62f),
                size = Size(s * 0.50f, s * 0.14f),
                style = innerStroke
            )
            drawArc(
                color = innerDetailColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(s * 0.27f, s * 0.72f),
                size = Size(s * 0.46f, s * 0.12f),
                style = innerStroke
            )
        }

        PieceType.KING -> {
            // Bold top cross
            val crossColor = if (isDark) tint.fill else tint.stroke
            val crossWidth = s * 0.075f
            drawLine(crossColor, Offset(s * 0.50f, s * 0.10f), Offset(s * 0.50f, s * 0.32f), strokeWidth = crossWidth, cap = StrokeCap.Square)
            drawLine(crossColor, Offset(s * 0.39f, s * 0.17f), Offset(s * 0.61f, s * 0.17f), strokeWidth = crossWidth, cap = StrokeCap.Square)
            if (isDark) {
                drawLine(outerRimColor, Offset(s * 0.50f, s * 0.10f), Offset(s * 0.50f, s * 0.32f), strokeWidth = s * 0.02f)
                drawLine(outerRimColor, Offset(s * 0.39f, s * 0.17f), Offset(s * 0.61f, s * 0.17f), strokeWidth = s * 0.02f)
            }

            // Double-lobed imperial crown body (from Image 2)
            val body = Path().apply {
                moveTo(s * 0.27f, s * 0.84f)
                lineTo(s * 0.73f, s * 0.84f)
                lineTo(s * 0.75f, s * 0.66f)
                cubicTo(s * 0.90f, s * 0.48f, s * 0.86f, s * 0.26f, s * 0.64f, s * 0.28f)
                quadraticTo(s * 0.55f, s * 0.29f, s * 0.50f, s * 0.39f)
                quadraticTo(s * 0.45f, s * 0.29f, s * 0.36f, s * 0.28f)
                cubicTo(s * 0.14f, s * 0.26f, s * 0.10f, s * 0.48f, s * 0.25f, s * 0.66f)
                close()
            }
            finishPath(body)
            // Center vertical divider + inner petal arches
            drawLine(innerDetailColor, Offset(s * 0.50f, s * 0.39f), Offset(s * 0.50f, s * 0.63f), strokeWidth = s * 0.032f)
            drawArc(
                color = innerDetailColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(s * 0.26f, s * 0.62f),
                size = Size(s * 0.48f, s * 0.13f),
                style = innerStroke
            )
            drawArc(
                color = innerDetailColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(s * 0.27f, s * 0.72f),
                size = Size(s * 0.46f, s * 0.12f),
                style = innerStroke
            )
        }
    }
}

/**
 * Style 2: GOLDEN MODERN — directly inspired by User Image 1 (clean layered 2D geometric
 * silhouettes with flat stepped plinth bases, warm shaded bands, sphere pawn, crisp crenellated
 * rook tower, and slender royal king with finial).
 */
private fun DrawScope.drawGoldenModernPiece(piece: Piece, s: Float, tint: PieceTint) {
    val light = tint.fill
    val mid = tint.shade
    val hi = tint.highlight
    val isDark = isDarkFill(tint)
    val rimStroke = if (isDark) Color.White.copy(alpha = 0.24f) else tint.stroke.copy(alpha = 0.32f)
    val strokeStyle = Stroke(width = s * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Clean flat grounding ellipse
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(s * 0.15f, s * 0.82f),
        size = Size(s * 0.70f, s * 0.09f)
    )

    // Helper: stepped flat plinth base shared across Golden Modern set (Image 1 signature!)
    fun drawSteppedBase(widthScale: Float = 1f) {
        val cx = s * 0.50f
        // Bottom wide plinth
        val bW = s * 0.72f * widthScale
        drawRoundRect(
            color = mid,
            topLeft = Offset(cx - bW / 2f, s * 0.78f),
            size = Size(bW, s * 0.085f),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
        )
        drawRoundRect(
            color = light,
            topLeft = Offset(cx - bW / 2f, s * 0.78f),
            size = Size(bW, s * 0.048f),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
        )
        // Upper step
        val uW = s * 0.56f * widthScale
        drawRoundRect(
            color = light,
            topLeft = Offset(cx - uW / 2f, s * 0.715f),
            size = Size(uW, s * 0.07f),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
        )
        drawLine(mid.copy(alpha = 0.85f), Offset(cx - uW / 2f, s * 0.778f), Offset(cx + uW / 2f, s * 0.778f), strokeWidth = s * 0.02f)
    }

    when (piece.type) {
        PieceType.PAWN -> {
            // Tapered column with left-highlight / right-shadow facet
            val stem = Path().apply {
                moveTo(s * 0.30f, s * 0.72f)
                quadraticTo(s * 0.30f, s * 0.62f, s * 0.40f, s * 0.59f)
                lineTo(s * 0.425f, s * 0.39f)
                lineTo(s * 0.575f, s * 0.39f)
                lineTo(s * 0.60f, s * 0.59f)
                quadraticTo(s * 0.70f, s * 0.62f, s * 0.70f, s * 0.72f)
                close()
            }
            drawPath(
                stem,
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.32f, endX = s * 0.68f)
            )
            // Collar bar
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.32f, endX = s * 0.68f),
                topLeft = Offset(s * 0.33f, s * 0.345f),
                size = Size(s * 0.34f, s * 0.055f),
                cornerRadius = CornerRadius(s * 0.025f, s * 0.025f)
            )
            // Sculpted sphere head
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(hi, light, mid),
                    center = Offset(s * 0.44f, s * 0.21f),
                    radius = s * 0.22f
                ),
                radius = s * 0.145f,
                center = Offset(s * 0.50f, s * 0.235f)
            )
            // Soft glossy dot on pawn sphere (like Image 1 lower-left!)
            drawCircle(Color.White.copy(alpha = 0.28f), radius = s * 0.035f, center = Offset(s * 0.44f, s * 0.19f))
            drawSteppedBase(0.92f)
        }

        PieceType.ROOK -> {
            // Sweeping tower column
            val tower = Path().apply {
                moveTo(s * 0.29f, s * 0.72f)
                lineTo(s * 0.34f, s * 0.63f)
                quadraticTo(s * 0.38f, s * 0.46f, s * 0.36f, s * 0.31f)
                lineTo(s * 0.64f, s * 0.31f)
                quadraticTo(s * 0.62f, s * 0.46f, s * 0.66f, s * 0.63f)
                lineTo(s * 0.71f, s * 0.72f)
                close()
            }
            drawPath(
                tower,
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.30f, endX = s * 0.70f)
            )
            // Flat-topped crenellated battlement crown (exact Image 1 shape!)
            val crown = Path().apply {
                moveTo(s * 0.28f, s * 0.31f)
                lineTo(s * 0.28f, s * 0.14f)
                lineTo(s * 0.39f, s * 0.14f)
                lineTo(s * 0.39f, s * 0.22f)
                lineTo(s * 0.455f, s * 0.22f)
                lineTo(s * 0.455f, s * 0.14f)
                lineTo(s * 0.545f, s * 0.14f)
                lineTo(s * 0.545f, s * 0.22f)
                lineTo(s * 0.61f, s * 0.22f)
                lineTo(s * 0.61f, s * 0.14f)
                lineTo(s * 0.72f, s * 0.14f)
                lineTo(s * 0.72f, s * 0.31f)
                close()
            }
            drawPath(
                crown,
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.28f, endX = s * 0.72f)
            )
            drawPath(crown, color = rimStroke, style = strokeStyle)
            // Crisp horizontal lip line
            drawLine(mid, Offset(s * 0.29f, s * 0.315f), Offset(s * 0.71f, s * 0.315f), strokeWidth = s * 0.028f)
            drawSteppedBase(0.98f)
        }

        PieceType.KNIGHT -> {
            val horse = Path().apply {
                moveTo(s * 0.27f, s * 0.72f)
                quadraticTo(s * 0.28f, s * 0.58f, s * 0.42f, s * 0.48f)
                lineTo(s * 0.29f, s * 0.54f)
                quadraticTo(s * 0.20f, s * 0.54f, s * 0.21f, s * 0.43f)
                quadraticTo(s * 0.23f, s * 0.31f, s * 0.36f, s * 0.22f)
                lineTo(s * 0.42f, s * 0.12f)
                lineTo(s * 0.50f, s * 0.20f)
                quadraticTo(s * 0.71f, s * 0.24f, s * 0.72f, s * 0.56f)
                lineTo(s * 0.71f, s * 0.72f)
                close()
            }
            drawPath(
                horse,
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.22f, endX = s * 0.74f)
            )
            drawPath(horse, color = rimStroke, style = strokeStyle)
            drawCircle(if (isDark) tint.detail else tint.stroke, radius = s * 0.026f, center = Offset(s * 0.39f, s * 0.31f))
            drawSteppedBase(0.96f)
        }

        PieceType.BISHOP -> {
            val stem = Path().apply {
                moveTo(s * 0.29f, s * 0.72f)
                quadraticTo(s * 0.36f, s * 0.62f, s * 0.40f, s * 0.50f)
                lineTo(s * 0.60f, s * 0.50f)
                quadraticTo(s * 0.64f, s * 0.62f, s * 0.71f, s * 0.72f)
                close()
            }
            drawPath(stem, brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.30f, endX = s * 0.70f))
            // Sculpted collar disc
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.31f, endX = s * 0.69f),
                topLeft = Offset(s * 0.31f, s * 0.46f),
                size = Size(s * 0.38f, s * 0.055f),
                cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
            )
            // Mitre head
            val head = Path().apply {
                moveTo(s * 0.36f, s * 0.46f)
                quadraticTo(s * 0.31f, s * 0.28f, s * 0.50f, s * 0.16f)
                quadraticTo(s * 0.69f, s * 0.28f, s * 0.64f, s * 0.46f)
                close()
            }
            drawPath(head, brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.34f, endX = s * 0.66f))
            drawPath(head, color = rimStroke, style = strokeStyle)
            drawCircle(hi, radius = s * 0.048f, center = Offset(s * 0.50f, s * 0.14f))
            // Clean slanted mitre cut
            drawLine(mid, Offset(s * 0.50f, s * 0.26f), Offset(s * 0.61f, s * 0.37f), strokeWidth = s * 0.038f, cap = StrokeCap.Round)
            drawSteppedBase(0.95f)
        }

        PieceType.QUEEN -> {
            // Sleek flared pedestal
            val body = Path().apply {
                moveTo(s * 0.26f, s * 0.72f)
                lineTo(s * 0.31f, s * 0.50f)
                lineTo(s * 0.20f, s * 0.27f)
                lineTo(s * 0.35f, s * 0.42f)
                lineTo(s * 0.39f, s * 0.20f)
                lineTo(s * 0.50f, s * 0.39f)
                lineTo(s * 0.61f, s * 0.20f)
                lineTo(s * 0.65f, s * 0.42f)
                lineTo(s * 0.80f, s * 0.27f)
                lineTo(s * 0.69f, s * 0.50f)
                lineTo(s * 0.74f, s * 0.72f)
                close()
            }
            drawPath(body, brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.22f, endX = s * 0.78f))
            drawPath(body, color = rimStroke, style = strokeStyle)
            listOf(
                Offset(s * 0.19f, s * 0.25f),
                Offset(s * 0.39f, s * 0.18f),
                Offset(s * 0.50f, s * 0.15f),
                Offset(s * 0.61f, s * 0.18f),
                Offset(s * 0.81f, s * 0.25f)
            ).forEach { c ->
                drawCircle(hi, radius = s * 0.042f, center = c)
            }
            drawRoundRect(
                color = mid,
                topLeft = Offset(s * 0.31f, s * 0.48f),
                size = Size(s * 0.38f, s * 0.04f),
                cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
            )
            drawSteppedBase(1.0f)
        }

        PieceType.KING -> {
            // Iconic slender flared King column + wide crossbar collar + sculpted crown finial (Image 1 top-right!)
            val column = Path().apply {
                moveTo(s * 0.31f, s * 0.72f)
                quadraticTo(s * 0.40f, s * 0.56f, s * 0.415f, s * 0.34f)
                lineTo(s * 0.585f, s * 0.34f)
                quadraticTo(s * 0.60f, s * 0.56f, s * 0.69f, s * 0.72f)
                close()
            }
            drawPath(column, brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.32f, endX = s * 0.68f))
            // Wide crisp horizontal collar bar (signature of Image 1 top-right!)
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.29f, endX = s * 0.71f),
                topLeft = Offset(s * 0.29f, s * 0.295f),
                size = Size(s * 0.42f, s * 0.055f),
                cornerRadius = CornerRadius(s * 0.025f, s * 0.025f)
            )
            // Sculpted cup crown head
            val cup = Path().apply {
                moveTo(s * 0.43f, s * 0.295f)
                quadraticTo(s * 0.37f, s * 0.20f, s * 0.41f, s * 0.145f)
                lineTo(s * 0.59f, s * 0.145f)
                quadraticTo(s * 0.63f, s * 0.20f, s * 0.57f, s * 0.295f)
                close()
            }
            drawPath(cup, brush = Brush.horizontalGradient(listOf(hi, light, mid), startX = s * 0.39f, endX = s * 0.61f))
            drawPath(cup, color = rimStroke, style = strokeStyle)
            // Finial peg at very top (Image 1 bottom-right detail!)
            drawRoundRect(
                color = if (isDark) tint.detail else tint.stroke,
                topLeft = Offset(s * 0.47f, s * 0.08f),
                size = Size(s * 0.06f, s * 0.07f),
                cornerRadius = CornerRadius(s * 0.015f, s * 0.015f)
            )
            drawSteppedBase(1.0f)
        }
    }
}

/**
 * Style 3: ROYAL NEO — refined smooth gradient tournament set with clean crisp edge contrast.
 */
private fun DrawScope.drawRoyalNeoPiece(piece: Piece, s: Float, tint: PieceTint) {
    val isDark = isDarkFill(tint)
    val brush = Brush.verticalGradient(
        colors = listOf(tint.highlight, tint.fill, tint.shade),
        startY = s * 0.10f,
        endY = s * 0.88f
    )
    val strokeColor = if (isDark) Color.White.copy(alpha = 0.32f) else tint.stroke
    val accentLine = if (isDark) tint.detail.copy(alpha = 0.68f) else tint.stroke.copy(alpha = 0.62f)
    val outline = Stroke(width = s * 0.032f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(s * 0.20f, s * 0.80f),
        size = Size(s * 0.60f, s * 0.11f)
    )

    val path = Path()
    when (piece.type) {
        PieceType.PAWN -> {
            path.moveTo(s * 0.26f, s * 0.84f)
            path.lineTo(s * 0.74f, s * 0.84f)
            path.quadraticTo(s * 0.73f, s * 0.70f, s * 0.60f, s * 0.64f)
            path.quadraticTo(s * 0.56f, s * 0.51f, s * 0.55f, s * 0.44f)
            path.lineTo(s * 0.45f, s * 0.44f)
            path.quadraticTo(s * 0.44f, s * 0.51f, s * 0.40f, s * 0.64f)
            path.quadraticTo(s * 0.27f, s * 0.70f, s * 0.26f, s * 0.84f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            drawRoundRect(brush, Offset(s * 0.36f, s * 0.40f), Size(s * 0.28f, s * 0.06f), CornerRadius(s * 0.03f, s * 0.03f))
            drawRoundRect(strokeColor, Offset(s * 0.36f, s * 0.40f), Size(s * 0.28f, s * 0.06f), CornerRadius(s * 0.03f, s * 0.03f), style = outline)
            drawCircle(brush, s * 0.145f, Offset(s * 0.50f, s * 0.28f))
            drawCircle(strokeColor, s * 0.145f, Offset(s * 0.50f, s * 0.28f), style = outline)
        }
        PieceType.ROOK -> {
            path.moveTo(s * 0.23f, s * 0.84f)
            path.lineTo(s * 0.77f, s * 0.84f)
            path.lineTo(s * 0.72f, s * 0.72f)
            path.lineTo(s * 0.65f, s * 0.67f)
            path.lineTo(s * 0.63f, s * 0.37f)
            path.lineTo(s * 0.73f, s * 0.29f)
            path.lineTo(s * 0.73f, s * 0.16f)
            path.lineTo(s * 0.61f, s * 0.16f)
            path.lineTo(s * 0.61f, s * 0.24f)
            path.lineTo(s * 0.54f, s * 0.24f)
            path.lineTo(s * 0.54f, s * 0.16f)
            path.lineTo(s * 0.46f, s * 0.16f)
            path.lineTo(s * 0.46f, s * 0.24f)
            path.lineTo(s * 0.39f, s * 0.24f)
            path.lineTo(s * 0.39f, s * 0.16f)
            path.lineTo(s * 0.27f, s * 0.16f)
            path.lineTo(s * 0.27f, s * 0.29f)
            path.lineTo(s * 0.37f, s * 0.37f)
            path.lineTo(s * 0.35f, s * 0.67f)
            path.lineTo(s * 0.28f, s * 0.72f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            drawLine(accentLine, Offset(s * 0.37f, s * 0.37f), Offset(s * 0.63f, s * 0.37f), strokeWidth = s * 0.028f)
            drawLine(accentLine, Offset(s * 0.34f, s * 0.68f), Offset(s * 0.66f, s * 0.68f), strokeWidth = s * 0.028f)
        }
        PieceType.KNIGHT -> {
            path.moveTo(s * 0.25f, s * 0.84f)
            path.lineTo(s * 0.76f, s * 0.84f)
            path.quadraticTo(s * 0.78f, s * 0.62f, s * 0.69f, s * 0.38f)
            quadraticToHelper(path, s * 0.65f, s * 0.19f, s * 0.48f, s * 0.16f)
            path.lineTo(s * 0.41f, s * 0.11f)
            path.lineTo(s * 0.38f, s * 0.21f)
            path.lineTo(s * 0.31f, s * 0.17f)
            path.lineTo(s * 0.31f, s * 0.28f)
            path.quadraticTo(s * 0.19f, s * 0.39f, s * 0.21f, s * 0.49f)
            path.quadraticTo(s * 0.25f, s * 0.56f, s * 0.33f, s * 0.52f)
            path.lineTo(s * 0.44f, s * 0.46f)
            path.quadraticTo(s * 0.45f, s * 0.58f, s * 0.27f, s * 0.72f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            drawCircle(accentLine, s * 0.028f, Offset(s * 0.39f, s * 0.32f))
        }
        PieceType.BISHOP -> {
            path.moveTo(s * 0.25f, s * 0.84f)
            path.lineTo(s * 0.75f, s * 0.84f)
            path.quadraticTo(s * 0.72f, s * 0.69f, s * 0.59f, s * 0.64f)
            path.quadraticTo(s * 0.64f, s * 0.46f, s * 0.66f, s * 0.39f)
            path.quadraticTo(s * 0.64f, s * 0.24f, s * 0.50f, s * 0.18f)
            path.quadraticTo(s * 0.36f, s * 0.24f, s * 0.34f, s * 0.39f)
            path.quadraticTo(s * 0.36f, s * 0.46f, s * 0.41f, s * 0.64f)
            path.quadraticTo(s * 0.28f, s * 0.69f, s * 0.25f, s * 0.84f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            drawCircle(brush, s * 0.052f, Offset(s * 0.50f, s * 0.14f))
            drawCircle(strokeColor, s * 0.052f, Offset(s * 0.50f, s * 0.14f), style = outline)
            drawLine(accentLine, Offset(s * 0.50f, s * 0.28f), Offset(s * 0.59f, s * 0.38f), strokeWidth = s * 0.036f, cap = StrokeCap.Round)
        }
        PieceType.QUEEN -> {
            path.moveTo(s * 0.24f, s * 0.84f)
            path.lineTo(s * 0.76f, s * 0.84f)
            path.lineTo(s * 0.73f, s * 0.68f)
            path.lineTo(s * 0.83f, s * 0.28f)
            path.lineTo(s * 0.65f, s * 0.47f)
            path.lineTo(s * 0.61f, s * 0.21f)
            path.lineTo(s * 0.50f, s * 0.43f)
            path.lineTo(s * 0.39f, s * 0.21f)
            path.lineTo(s * 0.35f, s * 0.47f)
            path.lineTo(s * 0.17f, s * 0.28f)
            path.lineTo(s * 0.27f, s * 0.68f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            listOf(
                Offset(s * 0.16f, s * 0.26f),
                Offset(s * 0.38f, s * 0.19f),
                Offset(s * 0.50f, s * 0.15f),
                Offset(s * 0.62f, s * 0.19f),
                Offset(s * 0.84f, s * 0.26f)
            ).forEach { o ->
                drawCircle(brush, s * 0.043f, o)
                drawCircle(strokeColor, s * 0.043f, o, style = outline)
            }
            drawLine(accentLine, Offset(s * 0.27f, s * 0.71f), Offset(s * 0.73f, s * 0.71f), strokeWidth = s * 0.03f)
        }
        PieceType.KING -> {
            drawLine(strokeColor, Offset(s * 0.50f, s * 0.09f), Offset(s * 0.50f, s * 0.28f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
            drawLine(strokeColor, Offset(s * 0.40f, s * 0.16f), Offset(s * 0.60f, s * 0.16f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
            path.moveTo(s * 0.25f, s * 0.84f)
            path.lineTo(s * 0.75f, s * 0.84f)
            path.lineTo(s * 0.73f, s * 0.68f)
            path.quadraticTo(s * 0.86f, s * 0.43f, s * 0.71f, s * 0.30f)
            path.quadraticTo(s * 0.58f, s * 0.24f, s * 0.50f, s * 0.36f)
            path.quadraticTo(s * 0.42f, s * 0.24f, s * 0.29f, s * 0.30f)
            path.quadraticTo(s * 0.14f, s * 0.43f, s * 0.27f, s * 0.68f)
            path.close()
            drawPath(path, brush = brush)
            drawPath(path, color = strokeColor, style = outline)
            drawLine(accentLine, Offset(s * 0.50f, s * 0.37f), Offset(s * 0.50f, s * 0.70f), strokeWidth = s * 0.026f)
            drawLine(accentLine, Offset(s * 0.28f, s * 0.71f), Offset(s * 0.72f, s * 0.71f), strokeWidth = s * 0.03f)
        }
    }
}

/**
 * Style 4: MINIMAL FLAT — ultra-clean geometric AMOLED silhouettes for maximum clarity.
 */
private fun DrawScope.drawMinimalFlatPiece(piece: Piece, s: Float, tint: PieceTint) {
    val isDark = isDarkFill(tint)
    val fill = tint.fill
    val rim = if (isDark) Color.White.copy(alpha = 0.26f) else tint.stroke
    val accent = if (isDark) tint.detail.copy(alpha = 0.85f) else tint.stroke
    val stroke = Stroke(width = s * 0.028f, join = StrokeJoin.Round, cap = StrokeCap.Round)

    drawOval(
        color = Color.Black.copy(alpha = 0.22f),
        topLeft = Offset(s * 0.20f, s * 0.82f),
        size = Size(s * 0.60f, s * 0.08f)
    )

    fun shapeFill(path: Path) {
        drawPath(path, color = fill)
        drawPath(path, color = rim, style = stroke)
    }

    when (piece.type) {
        PieceType.PAWN -> {
            drawRoundRect(fill, Offset(s * 0.27f, s * 0.76f), Size(s * 0.46f, s * 0.09f), CornerRadius(s * 0.04f, s * 0.04f))
            drawRoundRect(rim, Offset(s * 0.27f, s * 0.76f), Size(s * 0.46f, s * 0.09f), CornerRadius(s * 0.04f, s * 0.04f), style = stroke)
            val trap = Path().apply {
                moveTo(s * 0.34f, s * 0.76f)
                lineTo(s * 0.44f, s * 0.45f)
                lineTo(s * 0.56f, s * 0.45f)
                lineTo(s * 0.66f, s * 0.76f)
                close()
            }
            shapeFill(trap)
            drawRoundRect(accent, Offset(s * 0.36f, s * 0.41f), Size(s * 0.28f, s * 0.045f), CornerRadius(s * 0.02f, s * 0.02f))
            drawCircle(fill, s * 0.14f, Offset(s * 0.50f, s * 0.28f))
            drawCircle(rim, s * 0.14f, Offset(s * 0.50f, s * 0.28f), style = stroke)
        }
        PieceType.ROOK -> {
            val rook = Path().apply {
                moveTo(s * 0.25f, s * 0.85f)
                lineTo(s * 0.75f, s * 0.85f)
                lineTo(s * 0.75f, s * 0.75f)
                lineTo(s * 0.65f, s * 0.70f)
                lineTo(s * 0.65f, s * 0.33f)
                lineTo(s * 0.74f, s * 0.33f)
                lineTo(s * 0.74f, s * 0.17f)
                lineTo(s * 0.61f, s * 0.17f)
                lineTo(s * 0.61f, s * 0.25f)
                lineTo(s * 0.54f, s * 0.25f)
                lineTo(s * 0.54f, s * 0.17f)
                lineTo(s * 0.46f, s * 0.17f)
                lineTo(s * 0.46f, s * 0.25f)
                lineTo(s * 0.39f, s * 0.25f)
                lineTo(s * 0.39f, s * 0.17f)
                lineTo(s * 0.26f, s * 0.17f)
                lineTo(s * 0.26f, s * 0.33f)
                lineTo(s * 0.35f, s * 0.33f)
                lineTo(s * 0.35f, s * 0.70f)
                lineTo(s * 0.25f, s * 0.75f)
                close()
            }
            shapeFill(rook)
            drawRoundRect(accent, Offset(s * 0.33f, s * 0.71f), Size(s * 0.34f, s * 0.04f), CornerRadius(s * 0.02f, s * 0.02f))
        }
        PieceType.KNIGHT -> {
            val knight = Path().apply {
                moveTo(s * 0.26f, s * 0.85f)
                lineTo(s * 0.74f, s * 0.85f)
                lineTo(s * 0.74f, s * 0.32f)
                lineTo(s * 0.48f, s * 0.16f)
                lineTo(s * 0.38f, s * 0.22f)
                lineTo(s * 0.20f, s * 0.46f)
                lineTo(s * 0.32f, s * 0.53f)
                lineTo(s * 0.46f, s * 0.43f)
                lineTo(s * 0.26f, s * 0.74f)
                close()
            }
            shapeFill(knight)
            drawCircle(accent, s * 0.032f, Offset(s * 0.40f, s * 0.32f))
        }
        PieceType.BISHOP -> {
            val bishop = Path().apply {
                moveTo(s * 0.27f, s * 0.85f)
                lineTo(s * 0.73f, s * 0.85f)
                lineTo(s * 0.62f, s * 0.62f)
                lineTo(s * 0.68f, s * 0.39f)
                lineTo(s * 0.50f, s * 0.18f)
                lineTo(s * 0.32f, s * 0.39f)
                lineTo(s * 0.38f, s * 0.62f)
                close()
            }
            shapeFill(bishop)
            drawCircle(fill, s * 0.046f, Offset(s * 0.50f, s * 0.14f))
            drawCircle(rim, s * 0.046f, Offset(s * 0.50f, s * 0.14f), style = stroke)
            drawLine(accent, Offset(s * 0.46f, s * 0.31f), Offset(s * 0.57f, s * 0.42f), strokeWidth = s * 0.038f, cap = StrokeCap.Round)
        }
        PieceType.QUEEN -> {
            val queen = Path().apply {
                moveTo(s * 0.25f, s * 0.85f)
                lineTo(s * 0.75f, s * 0.85f)
                lineTo(s * 0.82f, s * 0.28f)
                lineTo(s * 0.65f, s * 0.47f)
                lineTo(s * 0.61f, s * 0.20f)
                lineTo(s * 0.50f, s * 0.43f)
                lineTo(s * 0.39f, s * 0.20f)
                lineTo(s * 0.35f, s * 0.47f)
                lineTo(s * 0.18f, s * 0.28f)
                close()
            }
            shapeFill(queen)
            listOf(
                Offset(s * 0.17f, s * 0.25f),
                Offset(s * 0.38f, s * 0.18f),
                Offset(s * 0.50f, s * 0.15f),
                Offset(s * 0.62f, s * 0.18f),
                Offset(s * 0.83f, s * 0.25f)
            ).forEach { o ->
                drawCircle(fill, s * 0.036f, o)
                drawCircle(rim, s * 0.036f, o, style = stroke)
            }
            drawRoundRect(accent, Offset(s * 0.29f, s * 0.71f), Size(s * 0.42f, s * 0.05f), CornerRadius(s * 0.02f, s * 0.02f))
        }
        PieceType.KING -> {
            drawLine(rim, Offset(s * 0.50f, s * 0.10f), Offset(s * 0.50f, s * 0.30f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
            drawLine(rim, Offset(s * 0.38f, s * 0.18f), Offset(s * 0.62f, s * 0.18f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
            val king = Path().apply {
                moveTo(s * 0.26f, s * 0.85f)
                lineTo(s * 0.74f, s * 0.85f)
                lineTo(s * 0.78f, s * 0.36f)
                lineTo(s * 0.58f, s * 0.30f)
                lineTo(s * 0.50f, s * 0.41f)
                lineTo(s * 0.42f, s * 0.30f)
                lineTo(s * 0.22f, s * 0.36f)
                close()
            }
            shapeFill(king)
            drawRoundRect(accent, Offset(s * 0.30f, s * 0.71f), Size(s * 0.40f, s * 0.05f), CornerRadius(s * 0.02f, s * 0.02f))
        }
    }
}

private fun quadraticToHelper(path: Path, x1: Float, y1: Float, x2: Float, y2: Float) {
    path.quadraticTo(x1, y1, x2, y2)
}
