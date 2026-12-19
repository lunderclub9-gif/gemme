package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Streams the procedurally synthesised cinematic score through one AudioTrack.
 * Supports start at an offset, pause, resume, gain changes (mute) and clean release.
 * Every failure falls back to silence so the film never crashes on audio problems.
 */
class CinematicAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var pcmCache: ShortArray? = null

    @Volatile
    private var currentTrack: AudioTrack? = null

    @Volatile
    private var gain: Float = 1f

    @Volatile
    private var pausedFlag: Boolean = false

    @Volatile
    private var running: Boolean = false

    /** True once the audio track has actually started playing the score. */
    @Volatile
    var isPlaying: Boolean = false
        private set

    /**
     * Starts streaming from the current film position once the score is ready, so the music
     * always stays in sync with the picture even while synthesis warms up.
     */
    fun start(positionSeconds: () -> Float, gain: Float) {
        stop()
        this.gain = gain.coerceIn(0f, 1f)
        pausedFlag = false
        running = true
        job = scope.launch { stream(positionSeconds) }
    }

    fun setGain(value: Float) {
        gain = value.coerceIn(0f, 1f)
    }

    fun pause() {
        pausedFlag = true
        try {
            currentTrack?.pause()
        } catch (_: Throwable) {
        }
    }

    fun resume() {
        pausedFlag = false
        try {
            currentTrack?.play()
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        running = false
        isPlaying = false
        pausedFlag = false
        job?.cancel()
        job = null
        val track = currentTrack
        currentTrack = null
        try {
            track?.pause()
            track?.flush()
            track?.release()
        } catch (_: Throwable) {
        }
    }

    fun release() {
        stop()
        pcmCache = null
        scope.cancel()
    }

    private fun ensurePcm(): ShortArray? {
        pcmCache?.let { return it }
        val built = try {
            CinematicScore.build()
        } catch (_: Throwable) {
            null
        }
        pcmCache = built
        return built
    }

    private suspend fun stream(positionSeconds: () -> Float) = kotlinx.coroutines.withContext(Dispatchers.IO) {
        val pcm = ensurePcm() ?: return@withContext
        if (!isActive || !running) return@withContext
        val startSample = (positionSeconds().coerceAtLeast(0f) * SAMPLE_RATE).toInt().coerceIn(0, pcm.size)
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            currentTrack = track
            track.play()
            if (pausedFlag) track.pause()
            isPlaying = true
            val chunk = 2048
            val buf = ShortArray(chunk)
            var pos = startSample
            while (isActive && running && pos < pcm.size) {
                val g = gain
                val n = minOf(chunk, pcm.size - pos)
                if (g <= 0.0001f) {
                    java.util.Arrays.fill(buf, 0, n, 0.toShort())
                } else {
                    for (i in 0 until n) {
                        buf[i] = (pcm[pos + i] * g).toInt().coerceIn(-32767, 32767).toShort()
                    }
                }
                val written = track.write(buf, 0, n)
                if (written <= 0) break
                pos += written
            }
        } catch (_: Throwable) {
            // Audio device unavailable: stay silent, the visual film still runs.
        } finally {
            isPlaying = false
            try {
                track?.pause()
                track?.flush()
                track?.release()
            } catch (_: Throwable) {
            }
            if (currentTrack === track) currentTrack = null
        }
    }

    companion object {
        const val SAMPLE_RATE = CinematicScore.SAMPLE_RATE

        /** Cinematic loudness follows both the music and SFX volume sliders and the mute switch. */
        fun gainFor(settings: GameSettings): Float {
            if (settings.muted) return 0f
            val mixed = (settings.musicVolume * 0.65f + settings.sfxVolume * 0.35f) / 100f
            return mixed.coerceIn(0f, 1f).let { if (it < 0.01f) 0f else it }
        }
    }
}
