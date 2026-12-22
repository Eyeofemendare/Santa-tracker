package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val TAG = "SoundEffects"
private const val SAMPLE_RATE = 22050

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isEnabled: Boolean = true

    /** Soft festive jingle chime (E5 - G5 - C6) */
    fun playJingleChime() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(659.25, 110, 0.25),
                ToneNote(783.99, 110, 0.25),
                ToneNote(1046.50, 220, 0.30)
            ),
            harmonic = true
        )
    }

    /** Crisp bell pop for opening Advent doors or catching gifts */
    fun playGiftCatch() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(880.0, 65, 0.24),
                ToneNote(1318.5, 110, 0.22)
            ),
            harmonic = true
        )
    }

    /** Sparkling high chime for golden stars or letter seal */
    fun playSparkle() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(1046.5, 65, 0.22),
                ToneNote(1318.5, 65, 0.22),
                ToneNote(1568.0, 80, 0.24),
                ToneNote(2093.0, 180, 0.20)
            ),
            harmonic = true
        )
    }

    /** Short merry sleigh bell ring */
    fun playSleighBells() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(1396.9, 60, 0.20),
                ToneNote(1760.0, 60, 0.18),
                ToneNote(1396.9, 60, 0.20),
                ToneNote(1760.0, 90, 0.22)
            ),
            harmonic = true
        )
    }

    /** Cheerful victory fanfare (C5 - E5 - G5 - C6) */
    fun playVictory() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(523.25, 100, 0.26),
                ToneNote(659.25, 100, 0.26),
                ToneNote(783.99, 100, 0.26),
                ToneNote(1046.50, 320, 0.30)
            ),
            harmonic = true
        )
    }

    /** Gentle low thump for snowball hit or wrong answer */
    fun playSoftOops() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(260.0, 90, 0.22),
                ToneNote(185.0, 150, 0.20)
            ),
            harmonic = false
        )
    }

    /** Camera shutter festive snap */
    fun playShutter() {
        if (!isEnabled) return
        playSequence(
            listOf(
                ToneNote(1174.66, 45, 0.20),
                ToneNote(1567.98, 95, 0.24)
            ),
            harmonic = true
        )
    }

    /** Soft UI tap chime */
    fun playTap() {
        if (!isEnabled) return
        playSequence(listOf(ToneNote(740.0, 45, 0.14)), harmonic = true)
    }

    private data class ToneNote(
        val frequencyHz: Double,
        val durationMs: Int,
        val amplitude: Double
    )

    private fun playSequence(notes: List<ToneNote>, harmonic: Boolean) {
        scope.launch {
            try {
                val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (SAMPLE_RATE * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (i / (SAMPLE_RATE * 0.006)).coerceAtMost(1.0)
                        val decay = exp(-progress * 3.8)
                        val fundamental = sin(2.0 * PI * note.frequencyHz * t)
                        val overtone = if (harmonic) {
                            0.32 * sin(2.0 * PI * note.frequencyHz * 2.0 * t) +
                                0.12 * sin(2.0 * PI * note.frequencyHz * 3.0 * t)
                        } else {
                            0.0
                        }
                        val sample = (fundamental + overtone) * note.amplitude * attack * decay
                        buffer[offset + i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val waitMs = notes.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(waitMs)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.w(TAG, "Sound effect playback skipped", e)
            }
        }
    }
}
