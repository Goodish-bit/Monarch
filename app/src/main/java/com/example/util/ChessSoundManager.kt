package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.chess.CheckmateEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ChessSoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile var enabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile private var appContext: Context? = null

    fun attachContext(context: Context) {
        appContext = context.applicationContext
    }

    fun playMove() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 12), intArrayOf(0, 90))
        if (!enabled) return
        // Soft woody chess-piece clack
        playToneSequence(
            listOf(
                Tone(195.0, 28, 0.36, 125.0, noiseMix = 0.28),
                Tone(420.0, 18, 0.14, 280.0, noiseMix = 0.12)
            )
        )
    }

    fun playCapture() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 26), intArrayOf(0, 190))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(280.0, 38, 0.44, 110.0, noiseMix = 0.42),
                Tone(620.0, 32, 0.20, 340.0, noiseMix = 0.18)
            )
        )
    }

    fun playCastle() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 14, 48, 16), intArrayOf(0, 110, 0, 130))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(215.0, 34, 0.32, 140.0, noiseMix = 0.22),
                Tone(0.0, 46, 0.0, 0.0),
                Tone(255.0, 38, 0.34, 165.0, noiseMix = 0.22)
            )
        )
    }

    fun playCheck() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 22, 40, 28), intArrayOf(0, 170, 0, 210))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(740.0, 80, 0.26, 740.0),
                Tone(987.0, 120, 0.24, 960.0)
            )
        )
    }

    fun playCheckmateEffect(effect: CheckmateEffect) {
        if (hapticsEnabled) {
            when (effect) {
                CheckmateEffect.SLOW_TIME -> vibrate(
                    longArrayOf(0, 55, 80, 75, 140, 120),
                    intArrayOf(0, 180, 0, 130, 0, 90)
                )
                CheckmateEffect.SHATTER -> vibrate(
                    longArrayOf(0, 45, 25, 30, 22, 22, 20, 16),
                    intArrayOf(0, 255, 0, 200, 0, 150, 0, 110)
                )
                CheckmateEffect.UFO_ABDUCTION -> vibrate(
                    longArrayOf(0, 60, 40, 90, 40, 120, 30, 50),
                    intArrayOf(0, 110, 0, 150, 0, 200, 0, 255)
                )
                CheckmateEffect.SLICE -> vibrate(
                    longArrayOf(0, 35, 70, 95),
                    intArrayOf(0, 255, 0, 160)
                )
                CheckmateEffect.BURN -> vibrate(
                    longArrayOf(0, 40, 20, 55, 25, 70, 30, 80),
                    intArrayOf(0, 160, 0, 200, 0, 230, 0, 140)
                )
                CheckmateEffect.LIGHTNING -> vibrate(
                    longArrayOf(0, 70, 30, 35, 25, 110),
                    intArrayOf(0, 255, 0, 210, 0, 180)
                )
                CheckmateEffect.ICE_FREEZE -> vibrate(
                    longArrayOf(0, 24, 30, 24, 30, 60),
                    intArrayOf(0, 130, 0, 160, 0, 210)
                )
                CheckmateEffect.BLACK_HOLE -> vibrate(
                    longArrayOf(0, 160, 35, 110, 25, 80),
                    intArrayOf(0, 120, 0, 190, 0, 255)
                )
            }
        }
        if (!enabled) return
        val tones = when (effect) {
            CheckmateEffect.SLOW_TIME -> listOf(
                Tone(170.0, 480, 0.48, 48.0),
                Tone(92.0, 520, 0.36, 36.0),
                Tone(520.0, 140, 0.14, 180.0)
            )
            CheckmateEffect.SHATTER -> listOf(
                Tone(1600.0, 70, 0.35, 920.0, noiseMix = 0.78),
                Tone(1240.0, 85, 0.28, 640.0, noiseMix = 0.65),
                Tone(2150.0, 130, 0.22, 1380.0, noiseMix = 0.35),
                Tone(180.0, 180, 0.26, 75.0, noiseMix = 0.40)
            )
            CheckmateEffect.UFO_ABDUCTION -> listOf(
                Tone(240.0, 200, 0.28, 520.0, fmRate = 18.0, fmDepth = 38.0),
                Tone(520.0, 220, 0.30, 880.0, fmRate = 22.0, fmDepth = 45.0),
                Tone(880.0, 160, 0.24, 1520.0, fmRate = 28.0, fmDepth = 28.0)
            )
            CheckmateEffect.SLICE -> listOf(
                Tone(2400.0, 110, 0.42, 420.0, noiseMix = 0.72),
                Tone(1100.0, 190, 0.24, 340.0, noiseMix = 0.18)
            )
            CheckmateEffect.BURN -> listOf(
                Tone(145.0, 220, 0.40, 95.0, noiseMix = 0.85),
                Tone(260.0, 260, 0.34, 110.0, noiseMix = 0.88),
                Tone(120.0, 240, 0.26, 65.0, noiseMix = 0.72)
            )
            CheckmateEffect.LIGHTNING -> listOf(
                Tone(1900.0, 95, 0.50, 220.0, noiseMix = 0.92),
                Tone(115.0, 320, 0.45, 42.0, noiseMix = 0.65),
                Tone(72.0, 280, 0.32, 34.0, noiseMix = 0.50)
            )
            CheckmateEffect.ICE_FREEZE -> listOf(
                Tone(1046.5, 95, 0.26, 1060.0),
                Tone(1318.5, 110, 0.28, 1340.0),
                Tone(1568.0, 130, 0.26, 1580.0),
                Tone(2093.0, 240, 0.22, 2060.0, noiseMix = 0.12)
            )
            CheckmateEffect.BLACK_HOLE -> listOf(
                Tone(210.0, 280, 0.38, 82.0, fmRate = 9.0, fmDepth = 22.0),
                Tone(110.0, 320, 0.46, 36.0, fmRate = 14.0, fmDepth = 18.0),
                Tone(48.0, 260, 0.40, 28.0)
            )
        }
        playToneSequence(tones)
    }

    fun playVictory() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 28, 45, 40), intArrayOf(0, 160, 0, 220))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(523.25, 110, 0.25, 523.25),
                Tone(659.25, 110, 0.26, 659.25),
                Tone(783.99, 220, 0.30, 783.99)
            )
        )
    }

    fun playDefeat() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 50, 60, 90), intArrayOf(0, 180, 0, 120))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(349.23, 140, 0.24, 329.63),
                Tone(261.63, 240, 0.22, 220.0)
            )
        )
    }

    fun playPuzzleSolved() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 18, 35, 28), intArrayOf(0, 130, 0, 200))
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(587.33, 90, 0.24, 587.33),
                Tone(880.0, 180, 0.26, 880.0)
            )
        )
    }

    fun playPuzzleWrong() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 45, 30, 45), intArrayOf(0, 200, 0, 170))
        if (!enabled) return
        playToneSequence(listOf(Tone(210.0, 110, 0.25, 175.0)))
    }

    private fun vibrate(timings: LongArray, amplitudes: IntArray) {
        val ctx = appContext ?: return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Throwable) {
            // Ignore haptic failures on devices without vibrator hardware
        }
    }

    private data class Tone(
        val freqStart: Double,
        val durationMs: Int,
        val amplitude: Double,
        val freqEnd: Double,
        val noiseMix: Double = 0.0,
        val fmRate: Double = 0.0,
        val fmDepth: Double = 0.0
    )

    private fun playToneSequence(tones: List<Tone>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = tones.sumOf { (it.durationMs * sampleRate) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                val rng = Random(System.nanoTime())
                var offset = 0
                for (t in tones) {
                    val count = (t.durationMs * sampleRate) / 1000
                    var phase = 0.0
                    for (i in 0 until count) {
                        val frac = i.toDouble() / count.coerceAtLeast(1)
                        val baseFreq = t.freqStart + (t.freqEnd - t.freqStart) * frac
                        val fmOffset = if (t.fmRate > 0.0) sin(2.0 * PI * t.fmRate * frac * (t.durationMs / 1000.0)) * t.fmDepth else 0.0
                        val freq = (baseFreq + fmOffset).coerceAtLeast(24.0)
                        val env = exp(-3.8 * frac) * (1.0 - exp(-65.0 * frac))
                        val sample = if (t.freqStart <= 0.0) 0.0 else {
                            val sine = sin(phase)
                            val noise = (rng.nextDouble() * 2.0 - 1.0)
                            ((sine * (1.0 - t.noiseMix)) + (noise * t.noiseMix)) * env * t.amplitude
                        }
                        phase += 2.0 * PI * freq / sampleRate
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 140L
                kotlinx.coroutines.delay(sleepMs)
                track.release()
            } catch (_: Throwable) {
                // Ignore audio hardware failures on headless devices
            }
        }
    }
}
