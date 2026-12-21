package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.chess.CheckmateEffect
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure-Kotlin animated GIF89a exporter for sharing animated checkmate replays via FileProvider.
 */
object AnimatedGifExporter {
    private const val WIDTH = 240
    private const val HEIGHT = 240

    fun shareCheckmateGif(
        context: Context,
        title: String,
        subtitle: String,
        effect: CheckmateEffect,
        moveCount: Int
    ) {
        try {
            val dir = File(context.cacheDir, "victory_cards").apply { mkdirs() }
            val outFile = File(dir, "monarch_checkmate.gif")
            val accentArgb = effect.accentColor.toArgb()

            val frames = (0 until 10).map { frameIdx ->
                val t = frameIdx / 9f
                renderFrame(title, subtitle, effect.displayName.uppercase(), moveCount, accentArgb, t)
            }

            FileOutputStream(outFile).use { fos ->
                fos.write(encodeGif89a(frames, delayCs = 14))
            }
            frames.forEach { it.recycle() }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/gif"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$title — ${effect.displayName} finish on Monarch Chess")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Replay GIF"))
        } catch (_: Throwable) {
        }
    }

    private fun renderFrame(
        title: String,
        subtitle: String,
        effectName: String,
        moveCount: Int,
        accentArgb: Int,
        t: Float
    ): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.BLACK)

        val cx = WIDTH / 2f
        val cy = HEIGHT * 0.43f

        // Expanding pulse rings
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accentArgb
        }
        for (i in 0..2) {
            val p = ((t + i * 0.33f) % 1f)
            ringPaint.alpha = ((1f - p) * 220).toInt().coerceIn(0, 255)
            c.drawCircle(cx, cy, 24f + p * 76f, ringPaint)
        }

        // Orbiting sparks
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        for (i in 0 until 8) {
            val a = (t * 2.0 * PI + i * PI / 4.0)
            val r = 46f + 16f * sin(t * PI * 2).toFloat()
            c.drawCircle(cx + cos(a).toFloat() * r, cy + sin(a).toFloat() * r, 3.5f, dotPaint)
        }

        // Crown emblem in center
        val kingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("♚", cx, cy + 19f, kingPaint)

        // Header & finisher label
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textAlign = Paint.Align.CENTER
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        c.drawText(effectName, cx, 26f, labelPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(title.take(18), cx, HEIGHT - 46f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            textAlign = Paint.Align.CENTER
            textSize = 12f
        }
        c.drawText("${subtitle.take(26)} · $moveCount plies", cx, HEIGHT - 22f, subPaint)
        return bmp
    }

    /**
     * Minimal GIF89a encoder with a fixed 64-color (4×4×4) uniform palette and uncompressed LZW blocks.
     */
    private fun encodeGif89a(frames: List<Bitmap>, delayCs: Int): ByteArray {
        val out = ByteArrayOutputStream()
        // Header + Logical Screen Descriptor (64-color global palette = 2^(5+1))
        out.write("GIF89a".toByteArray(Charsets.US_ASCII))
        writeShortLE(out, WIDTH)
        writeShortLE(out, HEIGHT)
        out.write(0xF5) // GCT flag=1, color res=7, sort=0, GCT size=5 (64 colors)
        out.write(0x00) // bg index
        out.write(0x00) // pixel aspect

        // Global Color Table: 4x4x4 RGB cube (64 colors)
        for (i in 0 until 64) {
            val r = ((i shr 4) and 3) * 85
            val g = ((i shr 2) and 3) * 85
            val b = (i and 3) * 85
            out.write(r)
            out.write(g)
            out.write(b)
        }

        // Netscape 2.0 loop extension (infinite loop)
        out.write(byteArrayOf(0x21, 0xFF.toByte(), 0x0B))
        out.write("NETSCAPE2.0".toByteArray(Charsets.US_ASCII))
        out.write(byteArrayOf(0x03, 0x01, 0x00, 0x00, 0x00))

        val pixels = IntArray(WIDTH * HEIGHT)
        for (bmp in frames) {
            // Graphics Control Extension
            out.write(byteArrayOf(0x21, 0xF9.toByte(), 0x04, 0x04))
            writeShortLE(out, delayCs)
            out.write(byteArrayOf(0x00, 0x00))

            // Image Descriptor
            out.write(0x2C)
            writeShortLE(out, 0)
            writeShortLE(out, 0)
            writeShortLE(out, WIDTH)
            writeShortLE(out, HEIGHT)
            out.write(0x00) // no LCT

            bmp.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
            val indices = ByteArray(pixels.size) { idx ->
                val c = pixels[idx]
                val r = (((c shr 16) and 0xFF) + 42) / 85
                val g = (((c shr 8) and 0xFF) + 42) / 85
                val b = ((c and 0xFF) + 42) / 85
                (((r.coerceIn(0, 3)) shl 4) or ((g.coerceIn(0, 3)) shl 2) or (b.coerceIn(0, 3))).toByte()
            }
            writeUncompressedLzw(out, indices, minCodeSize = 6)
        }

        out.write(0x3B) // Trailer
        return out.toByteArray()
    }

    private fun writeUncompressedLzw(out: ByteArrayOutputStream, data: ByteArray, minCodeSize: Int) {
        out.write(minCodeSize)
        val clearCode = 1 shl minCodeSize
        val eoiCode = clearCode + 1
        val codeBits = minCodeSize + 1 // 7 bits for 64-color palette

        var bitBuf = 0
        var bitCount = 0
        val sub = ByteArrayOutputStream()

        fun pushCode(code: Int) {
            bitBuf = bitBuf or (code shl bitCount)
            bitCount += codeBits
            while (bitCount >= 8) {
                sub.write(bitBuf and 0xFF)
                bitBuf = bitBuf shr 8
                bitCount -= 8
            }
        }

        // Flush clear code periodically so decoder tables never overflow
        pushCode(clearCode)
        for (i in data.indices) {
            if (i > 0 && i % 60 == 0) pushCode(clearCode)
            pushCode(data[i].toInt() and 0x3F)
        }
        pushCode(eoiCode)
        if (bitCount > 0) sub.write(bitBuf and 0xFF)

        val bytes = sub.toByteArray()
        var pos = 0
        while (pos < bytes.size) {
            val len = minOf(255, bytes.size - pos)
            out.write(len)
            out.write(bytes, pos, len)
            pos += len
        }
        out.write(0x00) // block terminator
    }

    private fun writeShortLE(out: ByteArrayOutputStream, v: Int) {
        out.write(v and 0xFF)
        out.write((v shr 8) and 0xFF)
    }
}
