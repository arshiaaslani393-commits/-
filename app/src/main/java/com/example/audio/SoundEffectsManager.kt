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

enum class SoundEffect {
    CARD_FLIP,
    CORRECT,
    WRONG,
    UNO_SHOUT,
    WIN
}

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isMuted: Boolean = false

    fun play(effect: SoundEffect) {
        if (isMuted) return
        scope.launch {
            runCatching {
                when (effect) {
                    SoundEffect.CARD_FLIP -> playSweep(startHz = 340.0, endHz = 620.0, durationMs = 75, volume = 0.25)
                    SoundEffect.CORRECT -> playNotes(listOf(523.25 to 90, 659.25 to 90, 783.99 to 160), volume = 0.30)
                    SoundEffect.WRONG -> playNotes(listOf(220.0 to 130, 175.0 to 210), volume = 0.32, sawLike = true)
                    SoundEffect.UNO_SHOUT -> playNotes(listOf(587.33 to 80, 880.0 to 160), volume = 0.34)
                    SoundEffect.WIN -> playNotes(
                        listOf(523.25 to 100, 659.25 to 100, 783.99 to 100, 1046.50 to 260),
                        volume = 0.35
                    )
                }
            }
        }
    }

    private fun playSweep(startHz: Double, endHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val totalSamples = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(totalSamples)
        var phase = 0.0
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / totalSamples
            val freq = startHz + (endHz - startHz) * t
            val envelope = sin(PI * t) * exp(-2.2 * t)
            phase += 2.0 * PI * freq / sampleRate
            buffer[i] = (sin(phase) * envelope * volume * Short.MAX_VALUE).toInt().toShort()
        }
        writePcm(buffer, sampleRate)
    }

    private fun playNotes(notes: List<Pair<Double, Int>>, volume: Double, sawLike: Boolean = false) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        val buffer = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, durationMs) in notes) {
            val noteSamples = (sampleRate * durationMs) / 1000
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / noteSamples
                val attack = (i / (sampleRate * 0.01)).coerceAtMost(1.0)
                val decay = exp(-3.5 * t)
                val angle = 2.0 * PI * freq * i / sampleRate
                val wave = if (sawLike) {
                    (sin(angle) + 0.45 * sin(2.0 * angle) + 0.25 * sin(3.0 * angle)) / 1.5
                } else {
                    (sin(angle) + 0.2 * sin(2.0 * angle)) / 1.15
                }
                buffer[cursor++] = (wave * attack * decay * volume * Short.MAX_VALUE).toInt().toShort()
            }
        }
        writePcm(buffer, sampleRate)
    }

    private fun writePcm(samples: ShortArray, sampleRate: Int) {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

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
            .setBufferSizeInBytes(minBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val durationMs = (samples.size * 1000L) / sampleRate
        Thread.sleep(durationMs + 40L)
        track.stop()
        track.release()
    }
}
