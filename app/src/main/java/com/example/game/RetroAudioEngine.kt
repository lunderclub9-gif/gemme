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
 * Generates every sound effect and music loop procedurally: no external audio files,
 * no licences, no network. Music and SFX have separate volume controls.
 */
class RetroAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var musicActive = false
    private var musicTheme = 0

    @Volatile
    var muted: Boolean = false
        private set

    @Volatile
    private var sfxGain: Float = 0.8f

    @Volatile
    private var musicGain: Float = 0.7f

    private val sfxBuffers: Map<SoundEvent, ShortArray> by lazy {
        mapOf(
            SoundEvent.SHOOT to synthShoot(),
            SoundEvent.JUMP to synthSweep(180f, 520f, 0.14f, 0.32f, Wave.SQUARE),
            SoundEvent.ENEMY_HIT to synthNoiseBurst(0.08f, 0.28f, 900f),
            SoundEvent.ENEMY_DEATH to synthExplosion(0.28f),
            SoundEvent.PLAYER_HURT to synthSweep(240f, 70f, 0.22f, 0.4f, Wave.SAW),
            SoundEvent.PLAYER_DEATH to synthSequence(floatArrayOf(260f, 200f, 145f, 92f), 0.11f, 0.36f, Wave.SAW),
            SoundEvent.PICKUP to synthSequence(floatArrayOf(523f, 659f, 784f, 1046f), 0.055f, 0.25f, Wave.SQUARE),
            SoundEvent.VICTORY to synthSequence(floatArrayOf(523f, 659f, 784f, 1046f, 988f, 1046f), 0.10f, 0.30f, Wave.SQUARE),
            SoundEvent.GAME_OVER to synthSequence(floatArrayOf(330f, 294f, 262f, 196f), 0.16f, 0.30f, Wave.SAW),
            SoundEvent.MENU_CLICK to synthSweep(620f, 880f, 0.05f, 0.18f, Wave.SQUARE),
            SoundEvent.ENEMY_SHOOT to synthSweep(760f, 320f, 0.12f, 0.24f, Wave.SAW),
            SoundEvent.BOSS_ROAR to synthSweep(120f, 48f, 0.55f, 0.5f, Wave.SAW),
            SoundEvent.EVIDENCE to synthSequence(floatArrayOf(660f, 880f, 1320f), 0.09f, 0.3f, Wave.TRI),
            SoundEvent.CHECKPOINT to synthSequence(floatArrayOf(523f, 784f, 1046f), 0.07f, 0.24f, Wave.TRI),
            SoundEvent.RADIO_BEEP to synthSweep(980f, 980f, 0.07f, 0.2f, Wave.SINE),
            SoundEvent.WAVE_START to synthSequence(floatArrayOf(220f, 330f, 440f), 0.1f, 0.3f, Wave.SQUARE),
            SoundEvent.UPGRADE to synthSequence(floatArrayOf(440f, 554f, 659f, 880f), 0.06f, 0.28f, Wave.SQUARE),
            SoundEvent.UI_BACK to synthSweep(700f, 420f, 0.06f, 0.2f, Wave.TRI),
            SoundEvent.ESCORT_ALERT to synthSequence(floatArrayOf(880f, 660f, 880f), 0.07f, 0.28f, Wave.SQUARE),
            SoundEvent.ECHO_SHIFT to synthSequence(floatArrayOf(1046f, 1568f, 523f, 1046f, 440f), 0.075f, 0.32f, Wave.TRI),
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

    /** Volumes are percentages 0..100. Applied to the next sound/music step. */
    fun setVolumes(musicPercent: Int, sfxPercent: Int) {
        musicGain = musicPercent.coerceIn(0, 100) / 100f
        sfxGain = sfxPercent.coerceIn(0, 100) / 100f
    }

    fun setMusicTheme(theme: Int) {
        musicTheme = theme.coerceIn(0, 3)
    }

    fun play(event: SoundEvent) {
        if (muted || sfxGain <= 0f) return
        val pcm = sfxBuffers[event] ?: return
        val gain = sfxGain
        scope.launch {
            playPcmOnce(scalePcm(pcm, gain))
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
        if (enabled && !muted && musicGain > 0f) {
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
            val patterns = arrayOf(
                // City / campaign theme
                Pair(
                    floatArrayOf(110f, 110f, 130.8f, 110f, 98f, 98f, 146.8f, 130.8f),
                    floatArrayOf(440f, 0f, 523.2f, 659.2f, 587.3f, 0f, 440f, 392f),
                ),
                // Frozen / suspense theme
                Pair(
                    floatArrayOf(82.4f, 82.4f, 98f, 82.4f, 73.4f, 73.4f, 110f, 98f),
                    floatArrayOf(329.6f, 0f, 392f, 0f, 440f, 0f, 329.6f, 0f),
                ),
                // Lab / industrial theme
                Pair(
                    floatArrayOf(98f, 98f, 116.5f, 98f, 87.3f, 87.3f, 130.8f, 116.5f),
                    floatArrayOf(392f, 466.2f, 0f, 587.3f, 523.2f, 0f, 392f, 349.2f),
                ),
                // Endless arena theme (faster, darker)
                Pair(
                    floatArrayOf(123.5f, 123.5f, 146.8f, 123.5f, 110f, 110f, 164.8f, 146.8f),
                    floatArrayOf(493.9f, 0f, 587.3f, 740f, 659.2f, 0f, 493.9f, 440f),
                ),
            )
            val stepMs = if (musicTheme == 3) 150L else 180L
            var step = 0
            while (isActive && !muted && musicActive && musicGain > 0f) {
                val pattern = patterns[musicTheme]
                val bassFreq = pattern.first[step % pattern.first.size]
                val leadFreq = pattern.second[step % pattern.second.size]
                val pcm = synthMusicStep(bassFreq, leadFreq, step % 2 == 1, (stepMs / 1000f) - 0.015f)
                playPcmOnce(scalePcm(pcm, musicGain))
                step++
                delay(stepMs - 155L)
            }
        }
    }

    private fun scalePcm(pcm: ShortArray, gain: Float): ShortArray {
        if (gain >= 0.999f) return pcm
        if (gain <= 0f) return ShortArray(0)
        val out = ShortArray(pcm.size)
        for (i in pcm.indices) {
            out[i] = (pcm[i] * gain).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun playPcmOnce(pcm: ShortArray) {
        if (pcm.isEmpty()) return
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
            Thread.sleep(((pcm.size.toFloat() / sampleRate) * 1000f).toLong() + 20L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable (for example a headless JVM) — fail silently.
        }
    }

    private enum class Wave { SQUARE, SAW, TRI, SINE }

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
                val env = 1f - t * 0.6f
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
            Wave.SINE -> sin(phase * 2.0 * PI).toFloat()
        }
    }
}
