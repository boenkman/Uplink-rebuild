package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * Procedural retro cyberpunk audio synthesizer using AudioTrack.
 * Generates dynamic 80s/90s hacking terminal audio cues without external assets.
 */
object SoundSynth {
    var isMuted: Boolean = false
    private val scope = CoroutineScope(Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun playKeyClick() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 1200.0, durationMs = 15, volume = 0.15f, waveType = 0)
        }
    }

    fun playBeep(freq: Double = 880.0, durationMs: Int = 50) {
        if (isMuted) return
        scope.launch {
            generateTone(freq = freq, durationMs = durationMs, volume = 0.25f, waveType = 1)
        }
    }

    fun playAccessGranted() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 523.25, durationMs = 40, volume = 0.3f, waveType = 0) // C5
            generateTone(freq = 659.25, durationMs = 40, volume = 0.35f, waveType = 0) // E5
            generateTone(freq = 783.99, durationMs = 40, volume = 0.35f, waveType = 0) // G5
            generateTone(freq = 1046.50, durationMs = 120, volume = 0.4f, waveType = 0) // C6
        }
    }

    fun playAccessDenied() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 220.0, durationMs = 100, volume = 0.4f, waveType = 1)
            generateTone(freq = 160.0, durationMs = 180, volume = 0.45f, waveType = 1)
        }
    }

    fun playConnect() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 440.0, durationMs = 50, volume = 0.2f, waveType = 1)
            generateTone(freq = 880.0, durationMs = 70, volume = 0.25f, waveType = 1)
            generateTone(freq = 1760.0, durationMs = 100, volume = 0.3f, waveType = 0)
        }
    }

    fun playAlarm() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 1200.0, durationMs = 80, volume = 0.35f, waveType = 1)
            generateTone(freq = 800.0, durationMs = 80, volume = 0.35f, waveType = 1)
        }
    }

    fun playCrackTick() {
        if (isMuted) return
        scope.launch {
            val randFreq = 600.0 + (Math.random() * 800.0)
            generateTone(freq = randFreq, durationMs = 12, volume = 0.12f, waveType = 1)
        }
    }

    fun playHackTick() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 750.0, durationMs = 25, volume = 0.2f, waveType = 1)
        }
    }

    fun playCreditTransfer() {
        if (isMuted) return
        scope.launch {
            generateTone(freq = 987.77, durationMs = 40, volume = 0.25f, waveType = 0)
            generateTone(freq = 1318.51, durationMs = 80, volume = 0.3f, waveType = 0)
        }
    }

    private fun generateTone(freq: Double, durationMs: Int, volume: Float, waveType: Int) {
        try {
            val numSamples = (durationMs * SAMPLE_RATE) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val time = i.toDouble() / SAMPLE_RATE
                val wave = when (waveType) {
                    1 -> {
                        // Square wave with envelope
                        val s = sin(2.0 * Math.PI * freq * time)
                        if (s >= 0) 0.8 else -0.8
                    }
                    else -> {
                        // Sine wave
                        sin(2.0 * Math.PI * freq * time)
                    }
                }
                // Apply attack and decay envelope
                val envelope = when {
                    i < numSamples * 0.1 -> i.toDouble() / (numSamples * 0.1)
                    i > numSamples * 0.7 -> (numSamples - i).toDouble() / (numSamples * 0.3)
                    else -> 1.0
                }
                val sample = (wave * envelope * volume * Short.MAX_VALUE).toInt()
                buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val audioFormat = AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(audioAttributes)
                .setAudioFormat(audioFormat)
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            try {
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 20)
            } finally {
                track.stop()
                track.release()
            }
        } catch (_: Exception) {
            // Ignore audio generation failures gracefully
        }
    }
}
