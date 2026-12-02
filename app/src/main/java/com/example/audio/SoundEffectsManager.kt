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

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun playStartupJingle() {
        if (!isEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            for ((idx, freq) in notes.withIndex()) {
                playTone(freqHz = freq, durationMs = if (idx == 3) 210 else 85, volume = 0.42)
                Thread.sleep(55)
            }
        }
    }

    fun playTap() {
        if (!isEnabled) return
        scope.launch {
            playTone(freqHz = 780.0, durationMs = 28, volume = 0.28)
        }
    }

    fun playDiceRoll() {
        if (!isEnabled) return
        scope.launch {
            playTone(freqHz = 360.0, durationMs = 45, volume = 0.25)
            Thread.sleep(38)
            playTone(freqHz = 480.0, durationMs = 45, volume = 0.25)
        }
    }

    fun playStep() {
        if (!isEnabled) return
        scope.launch {
            playTone(freqHz = 620.0, durationMs = 42, volume = 0.22)
        }
    }

    fun playCapture() {
        if (!isEnabled) return
        scope.launch {
            playTone(freqHz = 240.0, durationMs = 95, volume = 0.45)
            Thread.sleep(30)
            playTone(freqHz = 160.0, durationMs = 130, volume = 0.45)
        }
    }

    fun playLadderClimb() {
        if (!isEnabled) return
        scope.launch {
            val notes = listOf(440.0, 523.25, 659.25, 783.99)
            for (freq in notes) {
                playTone(freqHz = freq, durationMs = 55, volume = 0.30)
                Thread.sleep(38)
            }
        }
    }

    fun playSnakeSlide() {
        if (!isEnabled) return
        scope.launch {
            val notes = listOf(587.33, 466.16, 369.99, 277.18)
            for (freq in notes) {
                playTone(freqHz = freq, durationMs = 65, volume = 0.34)
                Thread.sleep(42)
            }
        }
    }

    fun playHomeReached() {
        if (!isEnabled) return
        scope.launch {
            playTone(freqHz = 523.25, durationMs = 80, volume = 0.35)
            Thread.sleep(45)
            playTone(freqHz = 659.25, durationMs = 80, volume = 0.35)
            Thread.sleep(45)
            playTone(freqHz = 783.99, durationMs = 140, volume = 0.40)
        }
    }

    fun playVictory() {
        if (!isEnabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.50)
            for ((index, freq) in notes.withIndex()) {
                playTone(freqHz = freq, durationMs = if (index == 3) 260 else 100, volume = 0.4)
                Thread.sleep(70)
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val numSamples = (sampleRate * durationMs) / 1000
        if (numSamples <= 0) return

        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-4.5 * i.toDouble() / numSamples)
            val wave = sin(2.0 * PI * freqHz * t)
            samples[i] = (wave * envelope * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val minBufSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(numSamples * 2)

        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(minBufSize)
                .build()

            track.write(samples, 0, numSamples)
            track.play()
            Thread.sleep(durationMs.toLong() + 25L)
            track.stop()
            track.release()
        }
    }
}
