package com.example.audio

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

class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var enabled: Boolean = true

    fun playPickup() {
        if (!enabled) return
        playTone(startFreq = 420.0, endFreq = 660.0, durationMs = 55, volume = 0.22f)
    }

    fun playPlace() {
        if (!enabled) return
        playTone(startFreq = 260.0, endFreq = 160.0, durationMs = 75, volume = 0.30f)
    }

    fun playInvalid() {
        if (!enabled) return
        playTone(startFreq = 180.0, endFreq = 110.0, durationMs = 90, volume = 0.18f)
    }

    fun playLineClear(combo: Int) {
        if (!enabled) return
        val base = 440.0 * (1.0 + (combo.coerceAtMost(6) - 1) * 0.12)
        scope.launch {
            playChimeNote(base, 110, 0.28f)
            playChimeNote(base * 1.25, 130, 0.28f)
            playChimeNote(base * 1.5, 180, 0.30f)
        }
    }

    fun playMegaBlast() {
        if (!enabled) return
        scope.launch {
            playChimeNote(523.25, 90, 0.32f)
            playChimeNote(659.25, 90, 0.32f)
            playChimeNote(783.99, 120, 0.34f)
            playChimeNote(1046.50, 240, 0.36f)
        }
    }

    fun playGameOver() {
        if (!enabled) return
        scope.launch {
            playChimeNote(392.0, 140, 0.26f)
            playChimeNote(329.63, 160, 0.24f)
            playChimeNote(261.63, 280, 0.24f)
        }
    }

    private fun playTone(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
        scope.launch {
            playChimeSweep(startFreq, endFreq, durationMs, volume)
        }
    }

    private fun playChimeNote(freq: Double, durationMs: Int, volume: Float) {
        playChimeSweep(freq, freq * 1.015, durationMs, volume)
    }

    private fun playChimeSweep(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = startFreq + (endFreq - startFreq) * t
                val envelope = exp(-4.5 * t) * (1.0 - exp(-40.0 * t))
                phase += 2.0 * PI * freq / sampleRate
                val sample = (sin(phase) + 0.25 * sin(2.0 * phase)) * envelope * volume
                samples[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/test environments
        }
    }
}
