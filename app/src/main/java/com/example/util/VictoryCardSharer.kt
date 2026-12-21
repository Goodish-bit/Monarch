package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.chess.BoardTheme
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.chess.PieceType
import java.io.File
import java.io.FileOutputStream

object VictoryCardSharer {
    fun shareVictoryCard(
        context: Context,
        board: ChessBoard,
        boardTheme: BoardTheme,
        finisher: CheckmateEffect,
        title: String,
        subtitle: String,
        moveCount: Int
    ) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Pure AMOLED background
        canvas.drawColor(android.graphics.Color.BLACK)

        val accent = finisher.accentColor.toArgb()

        // Outer glowing card border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = accent
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 44f, 44f, borderPaint)

        // Brand & headline
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 30f
            letterSpacing = 0.22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.LTGRAY
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("MONARCH CHESS", width / 2f, 128f, brandPaint)
        canvas.drawText(title, width / 2f, 212f, titlePaint)
        canvas.drawText(subtitle, width / 2f, 266f, subPaint)

        // Draw mini final board
        val boardSize = 800f
        val boardLeft = (width - boardSize) / 2f
        val boardTop = 315f
        val cell = boardSize / 8f

        val sqPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val piecePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = cell * 0.72f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT
        }

        for (r in 0..7) {
            for (c in 0..7) {
                val isLight = (r + c) % 2 == 0
                sqPaint.color = if (isLight) boardTheme.lightSquare.toArgb() else boardTheme.darkSquare.toArgb()
                canvas.drawRect(
                    boardLeft + c * cell,
                    boardTop + r * cell,
                    boardLeft + (c + 1) * cell,
                    boardTop + (r + 1) * cell,
                    sqPaint
                )
                val piece = board.get(r, c)
                if (piece != null) {
                    val symbol = when (piece.type) {
                        PieceType.KING -> if (piece.color == PieceColor.WHITE) "♔" else "♚"
                        PieceType.QUEEN -> if (piece.color == PieceColor.WHITE) "♕" else "♛"
                        PieceType.ROOK -> if (piece.color == PieceColor.WHITE) "♖" else "♜"
                        PieceType.BISHOP -> if (piece.color == PieceColor.WHITE) "♗" else "♝"
                        PieceType.KNIGHT -> if (piece.color == PieceColor.WHITE) "♘" else "♞"
                        PieceType.PAWN -> if (piece.color == PieceColor.WHITE) "♙" else "♟"
                    }
                    piecePaint.color = if (piece.color == PieceColor.WHITE) {
                        android.graphics.Color.WHITE
                    } else {
                        android.graphics.Color.rgb(18, 18, 22)
                    }
                    val cx = boardLeft + (c + 0.5f) * cell
                    val cy = boardTop + (r + 0.74f) * cell
                    canvas.drawText(symbol, cx, cy, piecePaint)
                }
            }
        }

        canvas.drawRect(
            boardLeft,
            boardTop,
            boardLeft + boardSize,
            boardTop + boardSize,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = accent
            }
        )

        // Bottom badge strip
        val pillRect = RectF(160f, 1165f, width - 160f, 1255f)
        canvas.drawRoundRect(pillRect, 45f, 45f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(20, 20, 26)
        })
        canvas.drawRoundRect(pillRect, 45f, 45f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = accent
        })
        canvas.drawText(
            "FINISHER: ${finisher.displayName.uppercase()}  ·  $moveCount MOVES",
            width / 2f,
            1221f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 28f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
        )

        val dir = File(context.cacheDir, "victory_cards").apply { mkdirs() }
        val file = File(dir, "monarch_victory.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title — $subtitle (Finisher: ${finisher.displayName})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Victory Card"))
    }
}
