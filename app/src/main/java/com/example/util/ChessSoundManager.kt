package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ChessSoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile var enabled: Boolean = true

    fun playMove() {
        if (!enabled) return
        playToneSequence(listOf(Tone(240.0, 55, 0.35, 190.0)))
    }

    fun playCapture() {
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(320.0, 45, 0.42, 120.0),
                Tone(680.0, 35, 0.18, 420.0)
            )
        )
    }

    fun playCastle() {
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(260.0, 45, 0.32, 200.0),
                Tone(0.0, 45, 0.0, 0.0),
                Tone(300.0, 50, 0.32, 220.0)
            )
        )
    }

    fun playCheck() {
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(740.0, 85, 0.25, 740.0),
                Tone(987.0, 120, 0.22, 960.0)
            )
        )
    }

    fun playVictory() {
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
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(349.23, 140, 0.24, 329.63),
                Tone(261.63, 240, 0.22, 220.0)
            )
        )
    }

    fun playPuzzleSolved() {
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(587.33, 90, 0.24, 587.33),
                Tone(880.0, 180, 0.26, 880.0)
            )
        )
    }

    fun playPuzzleWrong() {
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(210.0, 110, 0.25, 175.0)
            )
        )
    }

    private data class Tone(val freqStart: Double, val durationMs: Int, val amplitude: Double, val freqEnd: Double)

    private fun playToneSequence(tones: List<Tone>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = tones.sumOf { (it.durationMs * sampleRate) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (t in tones) {
                    val count = (t.durationMs * sampleRate) / 1000
                    var phase = 0.0
                    for (i in 0 until count) {
                        val frac = i.toDouble() / count.coerceAtLeast(1)
                        val freq = t.freqStart + (t.freqEnd - t.freqStart) * frac
                        val env = exp(-5.0 * frac) * (1.0 - exp(-60.0 * frac))
                        val sample = if (t.freqStart <= 0.0) 0.0 else sin(phase) * env * t.amplitude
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
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.release()
            } catch (_: Throwable) {
                // Ignore audio hardware failures on headless devices
            }
        }
    }
}
