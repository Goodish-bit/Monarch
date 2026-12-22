package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.example.chess.CheckmateEffect
import com.example.chess.PromotionEffect
import com.example.chess.SoundPack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ChessSoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile var enabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile var voiceCalloutsEnabled: Boolean = false
    @Volatile var soundPack: SoundPack = SoundPack.WOOD
    @Volatile private var appContext: Context? = null
    @Volatile private var tts: TextToSpeech? = null
    @Volatile private var ttsReady: Boolean = false

    fun attachContext(context: Context) {
        val app = context.applicationContext
        appContext = app
        if (tts == null) {
            try {
                tts = TextToSpeech(app) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.US
                        tts?.setSpeechRate(1.06f)
                        ttsReady = true
                    }
                }
            } catch (_: Throwable) {
                ttsReady = false
            }
        }
    }

    fun speakCallout(phrase: String) {
        if (!voiceCalloutsEnabled || !enabled || !ttsReady) return
        try {
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "monarch_callout")
        } catch (_: Throwable) {
        }
    }

    fun playMove() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 12), intArrayOf(0, 90))
        if (!enabled) return
        val tones = when (soundPack) {
            SoundPack.WOOD -> listOf(
                Tone(195.0, 28, 0.36, 125.0, noiseMix = 0.28),
                Tone(420.0, 18, 0.14, 280.0, noiseMix = 0.12)
            )
            SoundPack.MARBLE -> listOf(
                Tone(140.0, 36, 0.42, 88.0, noiseMix = 0.16),
                Tone(880.0, 22, 0.15, 620.0, noiseMix = 0.08)
            )
            SoundPack.ARCADE -> listOf(
                Tone(520.0, 30, 0.22, 680.0),
                Tone(680.0, 20, 0.16, 480.0)
            )
            SoundPack.SCI_FI -> listOf(
                Tone(320.0, 45, 0.24, 540.0, fmRate = 18.0, fmDepth = 20.0)
            )
            SoundPack.COSMIC_ALIEN -> listOf(
                Tone(390.0, 36, 0.24, 690.0, fmRate = 28.0, fmDepth = 55.0),
                Tone(690.0, 28, 0.18, 420.0, fmRate = 22.0, fmDepth = 35.0)
            )
            SoundPack.CRYSTAL_CHIME -> listOf(
                Tone(1318.5, 42, 0.22, 1340.0),
                Tone(1760.0, 56, 0.16, 1740.0)
            )
            SoundPack.MECHANICAL_SWITCH -> listOf(
                Tone(980.0, 14, 0.32, 420.0, noiseMix = 0.55),
                Tone(240.0, 22, 0.28, 120.0, noiseMix = 0.35)
            )
            SoundPack.BAMBOO_ZEN -> listOf(
                Tone(310.0, 34, 0.34, 240.0, noiseMix = 0.12),
                Tone(620.0, 20, 0.15, 580.0)
            )
            SoundPack.ORCHESTRAL_BRASS -> listOf(
                Tone(220.0, 44, 0.34, 196.0, noiseMix = 0.08),
                Tone(440.0, 32, 0.16, 440.0)
            )
            SoundPack.LOFI_VINYL -> listOf(
                Tone(165.0, 42, 0.30, 108.0, noiseMix = 0.22)
            )
        }
        playToneSequence(tones)
    }

    fun playCapture() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 26), intArrayOf(0, 190))
        if (!enabled) return
        val tones = when (soundPack) {
            SoundPack.WOOD -> listOf(
                Tone(280.0, 38, 0.44, 110.0, noiseMix = 0.42),
                Tone(620.0, 32, 0.20, 340.0, noiseMix = 0.18)
            )
            SoundPack.MARBLE -> listOf(
                Tone(180.0, 48, 0.48, 72.0, noiseMix = 0.30),
                Tone(1120.0, 34, 0.22, 740.0, noiseMix = 0.12)
            )
            SoundPack.ARCADE -> listOf(
                Tone(720.0, 36, 0.28, 220.0, noiseMix = 0.30),
                Tone(190.0, 45, 0.24, 110.0)
            )
            SoundPack.SCI_FI -> listOf(
                Tone(860.0, 52, 0.26, 260.0, fmRate = 30.0, fmDepth = 48.0),
                Tone(220.0, 48, 0.22, 120.0, noiseMix = 0.28)
            )
            SoundPack.COSMIC_ALIEN -> listOf(
                Tone(920.0, 44, 0.28, 240.0, fmRate = 36.0, fmDepth = 90.0),
                Tone(320.0, 54, 0.26, 780.0, fmRate = 24.0, fmDepth = 55.0)
            )
            SoundPack.CRYSTAL_CHIME -> listOf(
                Tone(1568.0, 45, 0.28, 1975.0),
                Tone(2093.0, 75, 0.22, 1568.0, noiseMix = 0.12)
            )
            SoundPack.MECHANICAL_SWITCH -> listOf(
                Tone(1240.0, 18, 0.38, 380.0, noiseMix = 0.65),
                Tone(180.0, 34, 0.34, 90.0, noiseMix = 0.40)
            )
            SoundPack.BAMBOO_ZEN -> listOf(
                Tone(440.0, 36, 0.40, 220.0, noiseMix = 0.22),
                Tone(880.0, 28, 0.18, 660.0)
            )
            SoundPack.ORCHESTRAL_BRASS -> listOf(
                Tone(146.8, 60, 0.45, 92.0, noiseMix = 0.35),
                Tone(587.3, 45, 0.22, 440.0)
            )
            SoundPack.LOFI_VINYL -> listOf(
                Tone(210.0, 52, 0.36, 95.0, noiseMix = 0.34),
                Tone(392.0, 30, 0.16, 293.0)
            )
        }
        playToneSequence(tones)
    }

    fun playCastle() {
        if (hapticsEnabled) vibrate(longArrayOf(0, 14, 48, 16), intArrayOf(0, 110, 0, 130))
        if (voiceCalloutsEnabled) speakCallout("Castle")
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
        if (voiceCalloutsEnabled) speakCallout("Check")
        if (!enabled) return
        playToneSequence(
            listOf(
                Tone(740.0, 80, 0.26, 740.0),
                Tone(987.0, 120, 0.24, 960.0)
            )
        )
    }

    fun playPromotion(effect: PromotionEffect = PromotionEffect.ASCENSION_HALO) {
        if (hapticsEnabled) vibrate(longArrayOf(0, 18, 30, 26), intArrayOf(0, 150, 0, 210))
        if (voiceCalloutsEnabled) speakCallout("Promotion")
        if (!enabled) return
        val tones = when (effect) {
            PromotionEffect.ASCENSION_HALO -> listOf(
                Tone(523.25, 65, 0.24, 587.33),
                Tone(659.25, 75, 0.26, 783.99),
                Tone(1046.5, 160, 0.30, 1046.5)
            )
            PromotionEffect.STARBURST_NOVA -> listOf(
                Tone(783.99, 55, 0.24, 1174.66),
                Tone(1174.66, 65, 0.26, 1567.98),
                Tone(2093.0, 150, 0.24, 1760.0)
            )
            PromotionEffect.ROYAL_CROWNING -> listOf(
                Tone(392.0, 70, 0.28, 392.0),
                Tone(523.25, 75, 0.28, 523.25),
                Tone(659.25, 75, 0.28, 659.25),
                Tone(783.99, 180, 0.32, 783.99)
            )
            PromotionEffect.PHOENIX_RISE -> listOf(
                Tone(260.0, 80, 0.28, 520.0, noiseMix = 0.24),
                Tone(520.0, 90, 0.30, 880.0, noiseMix = 0.16),
                Tone(880.0, 150, 0.28, 1318.5)
            )
            PromotionEffect.CRYSTAL_BLOOM -> listOf(
                Tone(1046.5, 60, 0.22, 1318.5),
                Tone(1318.5, 65, 0.24, 1567.98),
                Tone(1975.53, 170, 0.24, 2093.0)
            )
        }
        playToneSequence(tones)
    }

    fun playLowTimePulse() {
        if (!enabled) return
        playToneSequence(listOf(Tone(660.0, 24, 0.16, 440.0)))
    }

    fun playClockTick() {
        if (!enabled) return
        playToneSequence(listOf(Tone(440.0, 18, 0.14, 340.0, noiseMix = 0.15)))
    }

    fun playCheckmateEffect(effect: CheckmateEffect, speak: Boolean = false) {
        if (speak && voiceCalloutsEnabled) speakCallout("Checkmate")
        if (hapticsEnabled) {
            when (effect) {
                CheckmateEffect.SLOW_TIME -> vibrate(longArrayOf(0, 55, 80, 75, 140, 120), intArrayOf(0, 180, 0, 130, 0, 90))
                CheckmateEffect.SHATTER -> vibrate(longArrayOf(0, 45, 25, 30, 22, 22, 20, 16), intArrayOf(0, 255, 0, 200, 0, 150, 0, 110))
                CheckmateEffect.UFO_ABDUCTION -> vibrate(longArrayOf(0, 60, 40, 90, 40, 120, 30, 50), intArrayOf(0, 110, 0, 150, 0, 200, 0, 255))
                CheckmateEffect.SLICE -> vibrate(longArrayOf(0, 35, 70, 95), intArrayOf(0, 255, 0, 160))
                CheckmateEffect.BURN -> vibrate(longArrayOf(0, 40, 20, 55, 25, 70, 30, 80), intArrayOf(0, 160, 0, 200, 0, 230, 0, 140))
                CheckmateEffect.LIGHTNING -> vibrate(longArrayOf(0, 70, 30, 35, 25, 110), intArrayOf(0, 255, 0, 210, 0, 180))
                CheckmateEffect.ICE_FREEZE -> vibrate(longArrayOf(0, 24, 30, 24, 30, 60), intArrayOf(0, 130, 0, 160, 0, 210))
                CheckmateEffect.BLACK_HOLE -> vibrate(longArrayOf(0, 160, 35, 110, 25, 80), intArrayOf(0, 120, 0, 190, 0, 255))
                CheckmateEffect.METEOR_SMASH -> vibrate(longArrayOf(0, 90, 25, 160), intArrayOf(0, 220, 0, 255))
                CheckmateEffect.GLITCH_DELETE -> vibrate(longArrayOf(0, 18, 22, 18, 18, 30, 20, 45), intArrayOf(0, 200, 0, 140, 0, 220, 0, 160))
                CheckmateEffect.PORTAL_DROP -> vibrate(longArrayOf(0, 45, 35, 85, 30, 110), intArrayOf(0, 130, 0, 185, 0, 220))
                CheckmateEffect.CROWN_CRUSH -> vibrate(longArrayOf(0, 120, 40, 65), intArrayOf(0, 255, 0, 175))
                CheckmateEffect.TSUNAMI_WAVE -> vibrate(longArrayOf(0, 160, 35, 110), intArrayOf(0, 170, 0, 220))
                CheckmateEffect.TORNADO_SPIN -> vibrate(longArrayOf(0, 40, 25, 50, 25, 60, 25, 80), intArrayOf(0, 140, 0, 170, 0, 200, 0, 230))
                CheckmateEffect.ORBITAL_BEAM -> vibrate(longArrayOf(0, 90, 20, 190), intArrayOf(0, 210, 0, 255))
                CheckmateEffect.KNIGHT_STAMPEDE -> vibrate(longArrayOf(0, 32, 32, 32, 32, 42, 32, 70), intArrayOf(0, 190, 0, 200, 0, 220, 0, 255))
            }
        }
        if (!enabled) return
        val tones = when (effect) {
            CheckmateEffect.SLOW_TIME -> listOf(
                Tone(260.0, 360, 0.44, 65.0),
                Tone(110.0, 480, 0.42, 38.0),
                Tone(784.0, 160, 0.22, 523.25),
                Tone(1046.5, 240, 0.20, 1046.5)
            )
            CheckmateEffect.SHATTER -> listOf(
                Tone(1800.0, 80, 0.38, 920.0, noiseMix = 0.80),
                Tone(1340.0, 95, 0.32, 640.0, noiseMix = 0.68),
                Tone(2250.0, 150, 0.24, 1380.0, noiseMix = 0.38),
                Tone(160.0, 220, 0.32, 62.0, noiseMix = 0.42)
            )
            CheckmateEffect.UFO_ABDUCTION -> listOf(
                Tone(240.0, 220, 0.30, 560.0, fmRate = 20.0, fmDepth = 48.0),
                Tone(560.0, 240, 0.34, 960.0, fmRate = 24.0, fmDepth = 55.0),
                Tone(960.0, 200, 0.26, 1620.0, fmRate = 30.0, fmDepth = 36.0)
            )
            CheckmateEffect.SLICE -> listOf(
                Tone(2600.0, 120, 0.46, 380.0, noiseMix = 0.76),
                Tone(1220.0, 220, 0.28, 290.0, noiseMix = 0.22),
                Tone(140.0, 140, 0.30, 72.0)
            )
            CheckmateEffect.BURN -> listOf(
                Tone(145.0, 240, 0.42, 95.0, noiseMix = 0.85),
                Tone(280.0, 280, 0.36, 110.0, noiseMix = 0.90),
                Tone(115.0, 260, 0.30, 58.0, noiseMix = 0.75)
            )
            CheckmateEffect.LIGHTNING -> listOf(
                Tone(2100.0, 100, 0.52, 210.0, noiseMix = 0.92),
                Tone(120.0, 340, 0.48, 42.0, noiseMix = 0.68),
                Tone(72.0, 300, 0.36, 34.0, noiseMix = 0.52)
            )
            CheckmateEffect.ICE_FREEZE -> listOf(
                Tone(1046.5, 95, 0.28, 1060.0),
                Tone(1318.5, 110, 0.30, 1340.0),
                Tone(1568.0, 130, 0.28, 1580.0),
                Tone(2093.0, 260, 0.25, 2060.0, noiseMix = 0.14)
            )
            CheckmateEffect.BLACK_HOLE -> listOf(
                Tone(220.0, 300, 0.40, 82.0, fmRate = 9.0, fmDepth = 26.0),
                Tone(110.0, 340, 0.48, 36.0, fmRate = 14.0, fmDepth = 20.0),
                Tone(48.0, 280, 0.44, 28.0)
            )
            CheckmateEffect.METEOR_SMASH -> listOf(
                Tone(960.0, 180, 0.38, 180.0, noiseMix = 0.48),
                Tone(120.0, 340, 0.52, 38.0, noiseMix = 0.82),
                Tone(65.0, 280, 0.40, 30.0, noiseMix = 0.55)
            )
            CheckmateEffect.GLITCH_DELETE -> listOf(
                Tone(1380.0, 44, 0.32, 320.0, noiseMix = 0.58),
                Tone(410.0, 44, 0.30, 1740.0, noiseMix = 0.62),
                Tone(1040.0, 52, 0.28, 180.0, noiseMix = 0.72),
                Tone(220.0, 140, 0.26, 75.0, noiseMix = 0.85)
            )
            CheckmateEffect.PORTAL_DROP -> listOf(
                Tone(680.0, 200, 0.28, 260.0, fmRate = 16.0, fmDepth = 45.0),
                Tone(280.0, 240, 0.34, 92.0, fmRate = 18.0, fmDepth = 28.0),
                Tone(140.0, 200, 0.26, 48.0)
            )
            CheckmateEffect.CROWN_CRUSH -> listOf(
                Tone(440.0, 120, 0.30, 220.0),
                Tone(110.0, 220, 0.48, 52.0, noiseMix = 0.45),
                Tone(880.0, 240, 0.28, 880.0),
                Tone(1318.5, 300, 0.25, 1318.5)
            )
            CheckmateEffect.TSUNAMI_WAVE -> listOf(
                Tone(240.0, 280, 0.38, 95.0, noiseMix = 0.88),
                Tone(180.0, 340, 0.44, 68.0, noiseMix = 0.92),
                Tone(92.0, 260, 0.32, 48.0, noiseMix = 0.72)
            )
            CheckmateEffect.TORNADO_SPIN -> listOf(
                Tone(190.0, 240, 0.30, 540.0, noiseMix = 0.70, fmRate = 12.0, fmDepth = 48.0),
                Tone(540.0, 280, 0.34, 820.0, noiseMix = 0.65, fmRate = 18.0, fmDepth = 65.0),
                Tone(820.0, 200, 0.24, 240.0, noiseMix = 0.55)
            )
            CheckmateEffect.ORBITAL_BEAM -> listOf(
                Tone(1240.0, 130, 0.32, 1540.0),
                Tone(1720.0, 300, 0.48, 180.0, noiseMix = 0.70, fmRate = 34.0, fmDepth = 100.0),
                Tone(82.0, 320, 0.44, 34.0, noiseMix = 0.48)
            )
            CheckmateEffect.KNIGHT_STAMPEDE -> listOf(
                Tone(165.0, 75, 0.40, 105.0, noiseMix = 0.48),
                Tone(175.0, 75, 0.42, 110.0, noiseMix = 0.48),
                Tone(195.0, 85, 0.46, 115.0, noiseMix = 0.52),
                Tone(220.0, 160, 0.50, 78.0, noiseMix = 0.64)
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
        playToneSequence(listOf(Tone(587.33, 90, 0.24, 587.33), Tone(880.0, 180, 0.26, 880.0)))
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
                kotlinx.coroutines.delay(tones.sumOf { it.durationMs }.toLong() + 140L)
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
    }
}
