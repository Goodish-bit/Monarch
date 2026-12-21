package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.chess.AmbientLoop
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural ambient audio loop generator (no bundled MP3s required).
 */
class AmbientAudioManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null
    @Volatile private var currentLoop: AmbientLoop = AmbientLoop.OFF
    @Volatile private var soundEnabled: Boolean = true

    fun setLoop(loop: AmbientLoop, enabled: Boolean) {
        if (currentLoop == loop && soundEnabled == enabled && (playJob?.isActive == true || loop == AmbientLoop.OFF || !enabled)) {
            return
        }
        currentLoop = loop
        soundEnabled = enabled
        playJob?.cancel()
        playJob = null

        if (!enabled || loop == AmbientLoop.OFF) return

        playJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val sampleRate = 22050
                val chunkMs = 2000
                val samples = (sampleRate * chunkMs) / 1000
                val pcm = buildLoopBuffer(loop, sampleRate, samples)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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
                track.setLoopPoints(0, pcm.size, -1)
                track.play()

                while (isActive && currentLoop == loop && soundEnabled) {
                    kotlinx.coroutines.delay(400L)
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun buildLoopBuffer(loop: AmbientLoop, sr: Int, n: Int): ShortArray {
        val pcm = ShortArray(n)
        val rng = Random(42)
        var lp = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val sample = when (loop) {
                AmbientLoop.RAIN -> {
                    val white = rng.nextDouble() * 2.0 - 1.0
                    lp = lp * 0.90 + white * 0.10
                    lp * 0.24
                }
                AmbientLoop.CLOCK_TICK -> {
                    val beat = t % 1.0
                    val clickEnv = exp(-beat * 55.0)
                    val tone = if (i / sr % 2 == 0) 780.0 else 620.0
                    sin(2.0 * PI * tone * beat) * clickEnv * 0.14
                }
                AmbientLoop.SYNTH_PULSE -> {
                    val lfo = 0.65 + 0.35 * sin(2.0 * PI * 0.5 * t)
                    (sin(2.0 * PI * 110.0 * t) * 0.09 + sin(2.0 * PI * 165.0 * t) * 0.06) * lfo
                }
                AmbientLoop.SOFT_LOFI -> {
                    val bar = (t % 2.0) / 2.0
                    val env = 0.5 + 0.5 * sin(PI * bar)
                    val root = if (bar < 0.5) 220.0 else 196.0
                    val fifth = root * 1.5
                    val seventh = root * 1.875
                    val warmth = sin(2.0 * PI * root * t) * 0.06 +
                        sin(2.0 * PI * fifth * t) * 0.045 +
                        sin(2.0 * PI * seventh * t) * 0.03
                    warmth * env
                }
                AmbientLoop.OFF -> 0.0
            }
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return pcm
    }

    fun release() {
        playJob?.cancel()
        playJob = null
        scope.cancel()
    }
}
