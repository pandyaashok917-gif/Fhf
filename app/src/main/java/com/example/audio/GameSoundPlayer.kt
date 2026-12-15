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

class GameSoundPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playMoveX() = playToneSequence(listOf(ToneNote(587.33, 60, 0.22)))

    fun playMoveO() = playToneSequence(listOf(ToneNote(440.0, 60, 0.22)))

    fun playHint() = playToneSequence(
        listOf(
            ToneNote(659.25, 50, 0.18),
            ToneNote(880.0, 80, 0.20)
        )
    )

    fun playUndo() = playToneSequence(
        listOf(
            ToneNote(493.88, 50, 0.16),
            ToneNote(392.0, 65, 0.16)
        )
    )

    fun playWin() = playToneSequence(
        listOf(
            ToneNote(523.25, 80, 0.24),
            ToneNote(659.25, 80, 0.24),
            ToneNote(783.99, 90, 0.26),
            ToneNote(1046.50, 180, 0.28)
        )
    )

    fun playTournamentWin() = playToneSequence(
        listOf(
            ToneNote(523.25, 75, 0.24),
            ToneNote(659.25, 75, 0.24),
            ToneNote(783.99, 75, 0.25),
            ToneNote(1046.50, 110, 0.28),
            ToneNote(1318.51, 220, 0.30)
        )
    )

    fun playCoinReward() = playToneSequence(
        listOf(
            ToneNote(987.77, 65, 0.24),
            ToneNote(1318.51, 140, 0.25)
        )
    )

    fun playDrawOrLose() = playToneSequence(
        listOf(
            ToneNote(392.0, 90, 0.18),
            ToneNote(329.63, 140, 0.18)
        )
    )

    fun playBombBlast() = playToneSequence(
        listOf(
            ToneNote(196.0, 70, 0.30),
            ToneNote(130.81, 130, 0.28)
        )
    )

    fun playShieldLock() = playToneSequence(
        listOf(
            ToneNote(440.0, 50, 0.22),
            ToneNote(659.25, 90, 0.24)
        )
    )

    fun playDoubleBoost() = playToneSequence(
        listOf(
            ToneNote(587.33, 55, 0.22),
            ToneNote(783.99, 55, 0.24),
            ToneNote(1046.50, 90, 0.26)
        )
    )

    fun playMysteryBonus() = playToneSequence(
        listOf(
            ToneNote(783.99, 55, 0.22),
            ToneNote(987.77, 55, 0.24),
            ToneNote(1318.51, 110, 0.26)
        )
    )

    fun playPuzzleSolved() = playToneSequence(
        listOf(
            ToneNote(523.25, 65, 0.24),
            ToneNote(659.25, 65, 0.24),
            ToneNote(1046.50, 150, 0.28)
        )
    )

    fun playCaptureSmash() = playToneSequence(
        listOf(
            ToneNote(329.63, 45, 0.28),
            ToneNote(523.25, 85, 0.26)
        )
    )

    fun playBossVictory() = playToneSequence(
        listOf(
            ToneNote(523.25, 70, 0.26),
            ToneNote(659.25, 70, 0.26),
            ToneNote(783.99, 70, 0.28),
            ToneNote(1046.50, 90, 0.30),
            ToneNote(1318.51, 90, 0.30),
            ToneNote(1567.98, 220, 0.32)
        )
    )

    fun playScratchReveal() = playToneSequence(
        listOf(
            ToneNote(880.0, 45, 0.20),
            ToneNote(1174.66, 70, 0.22)
        )
    )

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double
    )

    private fun playToneSequence(notes: List<ToneNote>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@runCatching

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val envelope = exp(-4.5 * i / count.toDouble())
                        val sample = sin(2.0 * PI * note.freqHz * t) * envelope * note.volume
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    offset += count
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = maxOf(minBuf, pcm.size * 2)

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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalDuration = notes.sumOf { it.durationMs.toLong() } + 80L
                kotlinx.coroutines.delay(totalDuration)
                track.stop()
                track.release()
            }
        }
    }
}
