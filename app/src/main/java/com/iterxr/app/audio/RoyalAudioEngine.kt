package com.iterxr.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.iterxr.app.data.LightingMood
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-asset procedural harmonic audio synthesizer for IterXR spatial feedback.
 * Generates soft harp chimes, crystalline 3D beacon tones, and mood cues off the main thread.
 */
object RoyalAudioEngine {
    private const val SAMPLE_RATE = 24_000
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun playRoyalPassChime() {
        if (!isEnabled) return
        // Warm royal major-9 harp arpeggio (D4 -> F#4 -> A4 -> E5)
        playArpeggio(
            frequenciesHz = doubleArrayOf(293.66, 369.99, 440.00, 659.25),
            stepMs = 95,
            noteDecaySec = 0.42,
            volume = 0.24,
        )
    }

    fun playBeaconSelectPing() {
        if (!isEnabled) return
        // Crisp glass crystalline double ping (A5 -> E6)
        playArpeggio(
            frequenciesHz = doubleArrayOf(880.0, 1318.51),
            stepMs = 55,
            noteDecaySec = 0.22,
            volume = 0.16,
        )
    }

    fun playMoodShiftCue(mood: LightingMood) {
        if (!isEnabled) return
        when (mood) {
            LightingMood.MORNING -> playArpeggio(
                frequenciesHz = doubleArrayOf(523.25, 659.25, 783.99),
                stepMs = 70,
                noteDecaySec = 0.28,
                volume = 0.15,
            )
            LightingMood.GOLDEN_SUNSET -> playArpeggio(
                frequenciesHz = doubleArrayOf(349.23, 440.00, 523.25),
                stepMs = 85,
                noteDecaySec = 0.34,
                volume = 0.16,
            )
            LightingMood.TORCHLIT_NIGHT -> playArpeggio(
                frequenciesHz = doubleArrayOf(220.00, 261.63, 329.63),
                stepMs = 100,
                noteDecaySec = 0.40,
                volume = 0.18,
            )
        }
    }

    private fun playArpeggio(
        frequenciesHz: DoubleArray,
        stepMs: Int,
        noteDecaySec: Double,
        volume: Double,
    ) {
        scope.launch {
            try {
                val totalDurationSec = ((frequenciesHz.size - 1) * stepMs) / 1000.0 + noteDecaySec + 0.08
                val sampleCount = (totalDurationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
                val pcm = ShortArray(sampleCount)

                for (noteIndex in frequenciesHz.indices) {
                    val startSample = (noteIndex * stepMs * SAMPLE_RATE) / 1000
                    val freq = frequenciesHz[noteIndex]
                    val noteSamples = (noteDecaySec * SAMPLE_RATE).toInt()
                    for (i in 0 until noteSamples) {
                        val idx = startSample + i
                        if (idx >= sampleCount) break
                        val t = i.toDouble() / SAMPLE_RATE
                        // Smooth 8ms attack + exponential harmonic decay (harp/bell timbre)
                        val attack = (t / 0.008).coerceAtMost(1.0)
                        val env = attack * exp(-t * (4.8 / noteDecaySec))
                        val fundamental = sin(2.0 * PI * freq * t)
                        val overtone = 0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-t * 6.0)
                        val mixed = (fundamental + overtone) * env * volume
                        val existing = pcm[idx].toDouble() / Short.MAX_VALUE
                        val clamped = (existing + mixed).coerceIn(-0.95, 0.95)
                        pcm[idx] = (clamped * Short.MAX_VALUE).toInt().toShort()
                    }
                }

                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(pcm.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(minBuffer)
                    .build()

                try {
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    val sleepMs = (totalDurationSec * 1000).toLong() + 60L
                    Thread.sleep(sleepMs)
                } finally {
                    track.stop()
                    track.release()
                }
            } catch (_: Throwable) {
                // Non-fatal on headless/muted audio backends
            }
        }
    }
}
