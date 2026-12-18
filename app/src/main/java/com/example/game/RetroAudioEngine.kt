package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin offline retro synthesizer using AudioTrack.
 * Generates punchy arcade SFX and a subtle looping desert synth pulse with zero external files.
 */
class RetroAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicActive = false

    @Volatile
    var muted: Boolean = false
        private set

    private val sfxBuffers: Map<SoundEvent, ShortArray> by lazy {
        mapOf(
            SoundEvent.SHOOT to synthShoot(),
            SoundEvent.JUMP to synthSweep(180f, 520f, 0.14f, 0.32f, wave = Wave.SQUARE),
            SoundEvent.ENEMY_HIT to synthNoiseBurst(0.08f, 0.28f, pitch = 900f),
            SoundEvent.ENEMY_DEATH to synthExplosion(0.28f),
            SoundEvent.PLAYER_HURT to synthSweep(240f, 70f, 0.22f, 0.4f, wave = Wave.SAW),
            SoundEvent.PLAYER_DEATH to synthSequence(floatArrayOf(260f, 200f, 145f, 92f), 0.11f, 0.36f, Wave.SAW),
            SoundEvent.PICKUP to synthSequence(floatArrayOf(523f, 659f, 784f, 1046f), 0.055f, 0.25f, Wave.SQUARE),
            SoundEvent.VICTORY to synthSequence(floatArrayOf(523f, 659f, 784f, 1046f, 988f, 1046f), 0.10f, 0.30f, Wave.SQUARE),
            SoundEvent.GAME_OVER to synthSequence(floatArrayOf(330f, 294f, 262f, 196f), 0.16f, 0.30f, Wave.SAW),
            SoundEvent.MENU_CLICK to synthSweep(620f, 880f, 0.05f, 0.18f, wave = Wave.SQUARE),
        )
    }

    fun setMuted(value: Boolean) {
        muted = value
        if (muted) {
            stopMusic()
        } else if (musicActive) {
            startMusicLoop()
        }
    }

    fun play(event: SoundEvent) {
        if (muted) return
        val pcm = sfxBuffers[event] ?: return
        scope.launch {
            playPcmOnce(pcm)
        }
    }

    fun startMusic() {
        musicActive = true
        if (!muted && musicJob?.isActive != true) {
            startMusicLoop()
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicActive = enabled
        if (enabled && !muted) {
            startMusicLoop()
        } else {
            stopMusic()
        }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val bassPattern = floatArrayOf(110f, 110f, 130.8f, 110f, 98f, 98f, 146.8f, 130.8f)
            val leadPattern = floatArrayOf(440f, 0f, 523.2f, 659.2f, 587.3f, 0f, 440f, 392f)
            val stepMs = 180L
            var step = 0
            while (isActive && !muted && musicActive) {
                val bassFreq = bassPattern[step % bassPattern.size]
                val leadFreq = leadPattern[step % leadPattern.size]
                val pcm = synthMusicStep(bassFreq, leadFreq, step % 2 == 1, 0.165f)
                playPcmOnce(pcm)
                step++
                delay(stepMs - 155L)
            }
        }
    }

    private fun playPcmOnce(pcm: ShortArray) {
        try {
            val byteLen = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteLen)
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 25L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable (e.g., headless JVM / Robolectric) — fail silently.
        }
    }

    private enum class Wave { SQUARE, SAW, TRI }

    private fun synthShoot(): ShortArray {
        val dur = 0.11f
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val rng = Random(7)
        var phase = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = 920f * (1f - t * 0.82f)
            phase += freq / sampleRate
            val sq = if (sin(phase * 2.0 * PI) >= 0) 0.55f else -0.55f
            val noise = (rng.nextFloat() * 2f - 1f) * 0.45f * (1f - t)
            val env = (1f - t) * (1f - t)
            out[i] = ((sq + noise) * env * 0.36f * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthExplosion(dur: Float): ShortArray {
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val rng = Random(19)
        var hold = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            if (i % (2 + (t * 8).toInt()) == 0) {
                hold = rng.nextFloat() * 2f - 1f
            }
            val env = (1f - t) * (1f - t * 0.5f)
            out[i] = (hold * env * 0.42f * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthNoiseBurst(dur: Float, volume: Float, pitch: Float): ShortArray {
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val rng = Random(3)
        var phase = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            phase += pitch / sampleRate
            val ping = if (sin(phase * 2.0 * PI) >= 0) 0.4f else -0.4f
            val noise = (rng.nextFloat() * 2f - 1f) * 0.6f
            val env = 1f - t
            out[i] = ((ping + noise) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthSweep(startFreq: Float, endFreq: Float, dur: Float, volume: Float, wave: Wave): ShortArray {
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        var phase = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += freq / sampleRate
            val s = sampleWave(phase, wave)
            val env = 1f - t
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthSequence(freqs: FloatArray, noteDur: Float, volume: Float, wave: Wave): ShortArray {
        val perNote = (sampleRate * noteDur).toInt()
        val out = ShortArray(perNote * freqs.size)
        var phase = 0f
        for (n in freqs.indices) {
            val f = freqs[n]
            for (i in 0 until perNote) {
                val t = i.toFloat() / perNote
                phase += f / sampleRate
                val s = sampleWave(phase, wave)
                val env = (1f - t * 0.6f)
                out[n * perNote + i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun synthMusicStep(bassFreq: Float, leadFreq: Float, hiHat: Boolean, dur: Float): ShortArray {
        val count = (sampleRate * dur).toInt()
        val out = ShortArray(count)
        val rng = Random(bassFreq.toInt())
        var bassPhase = 0f
        var leadPhase = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            bassPhase += bassFreq / sampleRate
            val bass = sampleWave(bassPhase, Wave.SAW) * (1f - t * 0.7f) * 0.09f
            val lead = if (leadFreq > 0f) {
                leadPhase += leadFreq / sampleRate
                sampleWave(leadPhase, Wave.SQUARE) * (1f - t * 0.85f) * 0.045f
            } else 0f
            val hat = if (hiHat && t < 0.25f) {
                (rng.nextFloat() * 2f - 1f) * (1f - t / 0.25f) * 0.03f
            } else 0f
            out[i] = ((bass + lead + hat) * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun sampleWave(phase: Float, wave: Wave): Float {
        val frac = phase - phase.toInt()
        return when (wave) {
            Wave.SQUARE -> if (frac < 0.5f) 1f else -1f
            Wave.SAW -> frac * 2f - 1f
            Wave.TRI -> if (frac < 0.5f) frac * 4f - 1f else 3f - frac * 4f
        }
    }
}
