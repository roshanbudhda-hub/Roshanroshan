package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes an upbeat, warm polyphonic marimba & bass Ludo theme loop
 * using PCM AudioTrack so it starts immediately on app open with zero external asset risk.
 */
class BackgroundMusicManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    @Volatile
    private var isEnabled: Boolean = true

    @Volatile
    private var isForeground: Boolean = false

    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        syncPlayback()
    }

    fun onForeground() {
        isForeground = true
        syncPlayback()
    }

    fun onBackground() {
        isForeground = false
        syncPlayback()
    }

    fun release() {
        isForeground = false
        playJob?.cancel()
        playJob = null
    }

    private fun syncPlayback() {
        if (isEnabled && isForeground) {
            if (playJob?.isActive != true) {
                startLoop()
            }
        } else {
            playJob?.cancel()
            playJob = null
        }
    }

    private fun startLoop() {
        playJob?.cancel()
        playJob = scope.launch {
            val loopPcm = buildThemeLoopPcm()
            val sampleRate = 22050
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(8192)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBuffer)
                    .build()

                track.play()
                val chunkSize = 2048
                var offset = 0
                while (isActive && isEnabled && isForeground) {
                    val toWrite = minOf(chunkSize, loopPcm.size - offset)
                    val written = track.write(loopPcm, offset, toWrite)
                    if (written < 0) break
                    offset += written
                    if (offset >= loopPcm.size) {
                        offset = 0
                    }
                }
            } catch (_: Throwable) {
                // Ignore audio hardware interruptions gracefully
            } finally {
                runCatching {
                    track?.pause()
                    track?.flush()
                    track?.stop()
                    track?.release()
                }
            }
        }
    }

    /**
     * Generates an 8-second (16-step x 4 bars at 120 BPM) bright, festive tabletop melody
     * in C Major / A Minor / F Major / G Major with warm marimba plucks + soft bass.
     */
    private fun buildThemeLoopPcm(): ShortArray {
        val sampleRate = 22050
        val stepSeconds = 0.25 // 8th-note at 120 BPM
        val totalSteps = 32
        val totalSamples = (sampleRate * stepSeconds * totalSteps).toInt()
        val mix = DoubleArray(totalSamples)

        // Bright playful Ludo melody notes (Hz)
        val c5 = 523.25
        val d5 = 587.33
        val e5 = 659.25
        val f5 = 698.46
        val g5 = 783.99
        val a5 = 880.00
        val c6 = 1046.50

        // Bass roots (Hz)
        val c3 = 130.81
        val a2 = 110.00
        val f2 = 87.31
        val g2 = 98.00

        // 32-step cheerful melody (0.0 = rest)
        val melody = doubleArrayOf(
            // Bar 1 (C)
            c5, e5, g5, e5, a5, g5, e5, c5,
            // Bar 2 (Am)
            a5, e5, c5, e5, g5, e5, d5, 0.0,
            // Bar 3 (F)
            f5, a5, c6, a5, g5, f5, e5, d5,
            // Bar 4 (G -> C turnaround)
            g5, d5, e5, f5, g5, a5, g5, e5
        )

        // Chord pad frequencies per 8-step bar
        val bassRoots = doubleArrayOf(c3, a2, f2, g2)
        val chordMids = doubleArrayOf(261.63, 220.00, 174.61, 196.00)
        val chordTops = doubleArrayOf(329.63, 261.63, 220.00, 246.94)

        val stepSamples = (sampleRate * stepSeconds).toInt()

        for (step in 0 until totalSteps) {
            val startIdx = step * stepSamples
            val bar = step / 8

            // Plucked marimba melody note
            val melFreq = melody[step]
            if (melFreq > 0.0) {
                val noteLen = (stepSamples * 1.45).toInt()
                for (i in 0 until noteLen) {
                    val idx = startIdx + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / sampleRate
                    val attack = (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                    val env = attack * exp(-7.2 * t)
                    // Fundamental + warm 2nd harmonic
                    val tone = 0.78 * sin(2.0 * PI * melFreq * t) +
                        0.22 * sin(2.0 * PI * melFreq * 2.0 * t) * exp(-10.0 * t)
                    mix[idx] += tone * env * 0.38
                }
            }

            // Gentle bass pulse on beats 0, 2, 4, 6 of each bar
            if (step % 2 == 0) {
                val bassFreq = bassRoots[bar]
                val bassLen = (stepSamples * 1.7).toInt()
                for (i in 0 until bassLen) {
                    val idx = startIdx + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / sampleRate
                    val attack = (i.toDouble() / (sampleRate * 0.015)).coerceAtMost(1.0)
                    val env = attack * exp(-4.5 * t)
                    val bassTone = sin(2.0 * PI * bassFreq * t)
                    mix[idx] += bassTone * env * 0.24
                }
            }

            // Soft rhythmic chord shimmer on off-beats
            if (step % 4 == 2) {
                val mid = chordMids[bar]
                val top = chordTops[bar]
                val chordLen = (stepSamples * 1.3).toInt()
                for (i in 0 until chordLen) {
                    val idx = startIdx + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / sampleRate
                    val attack = (i.toDouble() / (sampleRate * 0.012)).coerceAtMost(1.0)
                    val env = attack * exp(-6.0 * t)
                    val pad = 0.5 * sin(2.0 * PI * mid * t) + 0.5 * sin(2.0 * PI * top * t)
                    mix[idx] += pad * env * 0.14
                }
            }
        }

        // Convert to 16-bit PCM with gentle soft limiting & seamless loop fade at boundaries
        val pcm = ShortArray(totalSamples)
        val fadeSamples = 256
        for (i in 0 until totalSamples) {
            var sample = mix[i].coerceIn(-0.92, 0.92)
            if (i < fadeSamples) {
                sample *= i.toDouble() / fadeSamples
            } else if (i >= totalSamples - fadeSamples) {
                sample *= (totalSamples - 1 - i).toDouble() / fadeSamples
            }
            pcm[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return pcm
    }
}
