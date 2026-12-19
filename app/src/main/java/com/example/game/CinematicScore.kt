package com.example.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedurally synthesised 73-second soundtrack for the RIFT RUNNER opening film.
 * Score, wind, radio static, emergency alarm, impacts, creature growls and radio-style
 * comms garble are all generated on the device. No external audio files or licences.
 */
object CinematicScore {
    const val SAMPLE_RATE = 22050
    private const val TWO_PI = (PI * 2.0).toFloat()

    fun build(): ShortArray {
        val total = (CinematicScript.TOTAL_DURATION * SAMPLE_RATE).toInt()
        val buf = FloatArray(total)

        // ---- Cue-driven layers: radio garble, beeps, Elias musical notes ----
        var cueSeed = 200
        for (cue in CinematicScript.cues) {
            when (cue.style) {
                CinematicCueStyle.RADIO, CinematicCueStyle.EMERGENCY -> {
                    cueSeed++
                    beep(buf, cue.start, 980f, 0.07f, 0.055f)
                    beep(buf, cue.start + 0.09f, 1320f, 0.06f, 0.045f)
                    val dur = (cue.end - cue.start - 0.18f).coerceAtLeast(0.4f)
                    radioVoice(buf, cue.start + 0.12f, dur, if (cue.style == CinematicCueStyle.RADIO) 0.075f else 0.085f, cueSeed)
                    staticBurst(buf, cue.start, 0.12f, 0.07f, cueSeed + 50)
                }
                CinematicCueStyle.ELIAS -> {
                    val base = if (cue.text.startsWith("Repeat")) 293.66f else if (cue.text.startsWith("I'm")) 440f else 220f
                    note(buf, cue.start, 0.9f, base, 0.13f, 2)
                    note(buf, cue.start + 0.25f, 1.0f, base * 1.5f, 0.08f, 2)
                }
                CinematicCueStyle.NARRATION -> {
                    // Soft low presence under narration.
                    note(buf, cue.start, (cue.end - cue.start).coerceAtMost(3.5f), 73.42f, 0.10f, 1)
                }
                CinematicCueStyle.SYSTEM -> {
                    beep(buf, cue.start, 520f, 0.12f, 0.05f)
                }
            }
        }

        // ---- Global tension bed ----
        pad(buf, 0f, 66f, floatArrayOf(73.42f, 146.83f), 0.15f, attack = 2.5f, release = 1.5f, bright = 0.05f)
        noiseBed(buf, 0f, 30f, 0.075f, 0.02f, 1.0f, 2.5f, 11, lfoHz = 0.23f, lfoDepth = 0.55f)
        noiseBed(buf, 0f, 30f, 0.035f, 0.22f, 1.2f, 2.5f, 12, lfoHz = 0.37f, lfoDepth = 0.6f)

        // ---- Scene 1: The Darkness (0 - 5) ----
        noiseBed(buf, 0f, 5.5f, 0.045f, 0.7f, 0.3f, 1.0f, 13, lfoHz = 7f, lfoDepth = 0.8f, hp = true)
        noiseBed(buf, 2.5f, 2.6f, 0.06f, 0.9f, 0.2f, 0.8f, 14, lfoHz = 9f, lfoDepth = 0.9f, hp = true)
        pad(buf, 0f, 5f, floatArrayOf(36.71f, 73.42f), 0.13f, attack = 1.5f, release = 0.6f, bright = 0.05f)
        siren(buf, 0.8f, 4.9f, 0.05f, fA = 480f, fB = 640f, period = 1.7f)
        riser(buf, 2.0f, 3.0f, 73.4f, 146.8f, 0.16f, 3)

        // ---- Scene 2: The Fall of Kestrel (5 - 20) ----
        impact(buf, 5.0f, 0.75f, 100f, 32f, 2.4f, 0.8f)
        pad(buf, 5.0f, 4.2f, floatArrayOf(146.83f, 174.61f, 220f, 293.66f), 0.30f, 0.6f, 1.0f, 0.16f)
        pad(buf, 8.8f, 4.2f, floatArrayOf(116.54f, 146.83f, 174.61f, 233.08f), 0.30f, 0.6f, 1.0f, 0.16f)
        pad(buf, 12.6f, 4.2f, floatArrayOf(87.31f, 130.81f, 174.61f, 220f, 261.63f), 0.30f, 0.6f, 1.0f, 0.16f)
        pad(buf, 16.4f, 3.9f, floatArrayOf(130.81f, 164.81f, 196f, 261.63f), 0.32f, 0.6f, 0.8f, 0.16f)
        note(buf, 6.2f, 2.0f, 440.0f, 0.12f, 2)
        note(buf, 8.2f, 2.0f, 349.23f, 0.12f, 2)
        note(buf, 10.2f, 2.0f, 329.63f, 0.12f, 2)
        note(buf, 12.2f, 2.0f, 293.66f, 0.13f, 2)
        note(buf, 14.2f, 2.0f, 349.23f, 0.12f, 2)
        note(buf, 16.2f, 1.8f, 329.63f, 0.12f, 2)
        note(buf, 18.0f, 2.2f, 293.66f, 0.14f, 2)
        note(buf, 18.0f, 2.2f, 146.83f, 0.12f, 1)
        impact(buf, 8.9f, 0.30f, 90f, 34f, 1.5f, 0.9f)
        impact(buf, 12.6f, 0.34f, 85f, 30f, 1.6f, 0.9f)
        impact(buf, 16.4f, 0.32f, 92f, 34f, 1.5f, 0.9f)
        impact(buf, 18.7f, 0.38f, 90f, 30f, 1.8f, 0.9f)
        noiseBed(buf, 7.0f, 1.2f, 0.09f, 0.08f, 0.02f, 1.0f, 21)
        noiseBed(buf, 10.8f, 1.2f, 0.08f, 0.08f, 0.02f, 1.0f, 22)
        noiseBed(buf, 13.6f, 1.4f, 0.09f, 0.08f, 0.02f, 1.1f, 23)
        noiseBed(buf, 16.9f, 1.2f, 0.08f, 0.08f, 0.02f, 1.0f, 24)
        shimmer(buf, 6.0f, 14.0f, floatArrayOf(880f, 1174.66f, 1318.51f), 0.03f, 1)
        riser(buf, 18.0f, 2.0f, 110f, 220f, 0.15f, 5)

        // ---- Scene 3: The Nightmare (20 - 30) ----
        impact(buf, 20.0f, 0.7f, 95f, 30f, 2.2f, 0.9f)
        pad(buf, 20.0f, 9.0f, floatArrayOf(146.83f, 155.56f, 220f, 311.13f), 0.26f, 0.4f, 0.8f, 0.2f)
        var pulseT = 20.0f
        var pulseI = 0
        while (pulseT < 29.8f) {
            note(buf, pulseT, 0.22f, if (pulseI % 4 == 3) 87.31f else 73.42f, 0.15f, 3)
            pulseT += 0.25f
            pulseI++
        }
        siren(buf, 20.2f, 24.6f, 0.035f, 620f, 780f, 0.9f)
        noiseBed(buf, 20.0f, 10.0f, 0.03f, 0.8f, 0.5f, 0.6f, 31, lfoHz = 6f, lfoDepth = 0.85f, hp = true)
        val shots = floatArrayOf(21.8f, 22.6f, 23.9f, 26.4f, 27.2f, 29.0f)
        for (i in shots.indices) {
            staticBurst(buf, shots[i], 0.09f, 0.16f, 40 + i)
            impact(buf, shots[i], 0.12f, 180f, 60f, 0.12f, 0.4f)
        }
        growl(buf, 24.2f, 1.9f, 0.38f, 82f, 46f)
        growl(buf, 27.8f, 2.0f, 0.45f, 58f, 34f)
        riser(buf, 28.0f, 2.0f, 73f, 293.66f, 0.2f, 7)

        // ---- Scene 4: Elias Voss (30 - 45) ----
        impact(buf, 30.0f, 0.8f, 105f, 32f, 2.6f, 0.9f)
        pad(buf, 30.0f, 8.5f, floatArrayOf(73.42f, 110f, 146.83f, 174.61f, 220f), 0.34f, 0.8f, 1.2f, 0.14f)
        pad(buf, 37.5f, 4.8f, floatArrayOf(58.27f, 116.54f, 174.61f, 233.08f, 293.66f), 0.34f, 0.6f, 1.0f, 0.14f)
        pad(buf, 41.5f, 3.6f, floatArrayOf(73.42f, 146.83f, 220f, 293.66f, 349.23f, 440f), 0.36f, 0.6f, 0.9f, 0.15f)
        val hero = arrayOf(
            floatArrayOf(30.6f, 1.2f, 293.66f), floatArrayOf(31.8f, 0.8f, 349.23f),
            floatArrayOf(32.6f, 1.1f, 440f), floatArrayOf(33.7f, 0.6f, 392f),
            floatArrayOf(34.3f, 0.9f, 349.23f), floatArrayOf(35.2f, 1.0f, 329.63f),
            floatArrayOf(36.2f, 1.9f, 293.66f), floatArrayOf(38.0f, 1.0f, 440f),
            floatArrayOf(39.0f, 1.0f, 523.25f), floatArrayOf(40.0f, 1.0f, 466.16f),
            floatArrayOf(41.0f, 1.6f, 440f), floatArrayOf(42.7f, 0.8f, 349.23f),
            floatArrayOf(43.5f, 0.8f, 329.63f), floatArrayOf(44.2f, 1.0f, 293.66f),
        )
        for (n in hero) note(buf, n[0], n[1], n[2], 0.15f, 1)
        heartbeat(buf, 30.2f, 37.0f, 0.8f, 0.34f)
        val clinks = floatArrayOf(30.5f, 31.6f, 32.4f, 33.1f, 34.0f, 34.4f, 41.8f)
        for (i in clinks.indices) clink(buf, clinks[i], 0.06f, 2200f + (i % 3) * 240f)
        impact(buf, 37.5f, 0.4f, 90f, 36f, 1.4f, 0.5f)
        impact(buf, 39.5f, 0.48f, 96f, 34f, 1.8f, 0.6f)
        impact(buf, 41.5f, 0.4f, 90f, 36f, 1.4f, 0.5f)
        shimmer(buf, 41.0f, 4.0f, floatArrayOf(587.33f, 880f, 1174.66f), 0.05f, 2)
        riser(buf, 43.8f, 1.2f, 146.83f, 293.66f, 0.16f, 8)

        // ---- Scene 5: The Last Signal (45 - 66) ----
        impact(buf, 45.0f, 0.35f, 80f, 36f, 1.6f, 0.4f)
        pad(buf, 45.0f, 6.0f, floatArrayOf(73.42f, 110f, 146.83f, 174.61f, 220f), 0.20f, 0.5f, 1.2f, 0.10f)
        pad(buf, 50.2f, 6.0f, floatArrayOf(58.27f, 116.54f, 174.61f, 233.08f, 293.66f), 0.20f, 0.8f, 1.4f, 0.10f)
        pad(buf, 55.6f, 6.0f, floatArrayOf(73.42f, 146.83f, 220f, 349.23f, 440f), 0.22f, 1.0f, 1.2f, 0.12f)
        pad(buf, 61.2f, 4.8f, floatArrayOf(73.42f, 110f, 146.83f, 220f, 293.66f, 440f), 0.26f, 0.8f, 0.8f, 0.15f)
        heartbeat(buf, 45.4f, 52.0f, 1.1f, 0.20f)
        heartbeat(buf, 55.6f, 61.0f, 0.85f, 0.24f)
        noiseBed(buf, 45.0f, 21.0f, 0.035f, 0.5f, 0.6f, 0.6f, 51, lfoHz = 5f, lfoDepth = 0.7f, hp = true)
        shimmer(buf, CinematicScript.SIGNAL_MATCH_START, 2.0f, floatArrayOf(440f, 659.25f, 880f, 1318.51f), 0.09f, 3)
        impact(buf, CinematicScript.SIGNAL_MATCH_START, 0.28f, 70f, 30f, 1.2f, 0.5f)
        noiseBed(buf, 53.8f, 1.7f, 0.08f, 0.9f, 0.05f, 0.3f, 52, lfoHz = 13f, lfoDepth = 0.9f, hp = true)
        noiseBed(buf, CinematicScript.SIGNAL_PAUSE_START, 1.5f, 0.07f, 0.9f, 0.1f, 0.6f, 53, lfoHz = 9f, lfoDepth = 0.9f, hp = true)
        impact(buf, CinematicScript.DEPLOY_LINE_START, 0.55f, 100f, 32f, 2.2f, 0.8f)
        note(buf, CinematicScript.DEPLOY_LINE_START + 0.1f, 1.6f, 440f, 0.12f, 1)
        riser(buf, 63.9f, 2.1f, 110f, 293.66f, 0.2f, 9)
        noiseBed(buf, 65.0f, 1.0f, 0.07f, 0.8f, 0.3f, 0.4f, 54, hp = true)

        // ---- Scene 6: Title (66 - 73) ----
        impact(buf, 66.0f, 0.9f, 110f, 30f, 3.0f, 1.0f)
        pad(buf, 66.0f, 6.6f, floatArrayOf(73.42f, 110f, 146.83f, 220f, 293.66f, 349.23f, 440f, 587.33f), 0.42f, 0.25f, 1.6f, 0.16f)
        noiseBed(buf, 66.0f, 2.6f, 0.10f, 0.7f, 0.01f, 2.4f, 61, hp = true)
        impact(buf, 67.9f, 0.4f, 95f, 40f, 1.2f, 0.3f)
        impact(buf, 68.9f, 0.4f, 95f, 40f, 1.2f, 0.3f)
        impact(buf, 69.9f, 0.5f, 95f, 38f, 1.4f, 0.3f)
        val arp = floatArrayOf(587.33f, 698.46f, 880f, 1174.66f, 880f, 1396.91f, 1174.66f, 880f)
        for (i in arp.indices) note(buf, 66.5f + i * 0.16f, 0.55f, arp[i], 0.09f, 2)
        shimmer(buf, 66.4f, 5.0f, floatArrayOf(1174.66f, 1760f, 2349.32f), 0.035f, 4)

        // ---- Master: normalise, fade in/out, convert to 16-bit PCM ----
        var peak = 0.0001f
        for (v in buf) {
            val a = abs(v)
            if (a > peak) peak = a
        }
        val norm = 0.90f / peak
        val out = ShortArray(total)
        val fadeStart = CinematicScript.TITLE_FADE_START + 0.2f
        for (i in 0 until total) {
            val t = i / SAMPLE_RATE.toFloat()
            var g = 1f
            if (t < 0.4f) g *= t / 0.4f
            if (t > fadeStart) g *= ((CinematicScript.TOTAL_DURATION - t) / (CinematicScript.TOTAL_DURATION - fadeStart)).coerceIn(0f, 1f)
            val s = (buf[i] * norm * g).coerceIn(-1f, 1f)
            out[i] = (s * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    // ------------------------------------------------------------------
    // Synthesis primitives
    // ------------------------------------------------------------------

    private fun pad(
        buf: FloatArray, start: Float, dur: Float, freqs: FloatArray, amp: Float,
        attack: Float = 0.7f, release: Float = 0.7f, bright: Float = 0.25f, detune: Float = 0.004f,
    ) {
        val i0 = (start * SAMPLE_RATE).toInt().coerceIn(0, buf.size)
        val n = (dur * SAMPLE_RATE).toInt().coerceAtMost(buf.size - i0)
        if (n <= 0) return
        val phases = FloatArray(freqs.size * 2)
        val inc = FloatArray(freqs.size * 2)
        for (k in freqs.indices) {
            inc[k * 2] = freqs[k] * (1f + detune) / SAMPLE_RATE
            inc[k * 2 + 1] = freqs[k] * (1f - detune) / SAMPLE_RATE
        }
        val per = amp / freqs.size
        val a = attack.coerceAtLeast(0.01f)
        val r = release.coerceAtLeast(0.01f)
        var lp = 0f
        for (i in 0 until n) {
            val t = i / SAMPLE_RATE.toFloat()
            var s = 0f
            for (k in phases.indices) {
                phases[k] += inc[k]
                val ph = phases[k] - phases[k].toInt()
                s += ph * 2f - 1f
            }
            lp += (s - lp) * bright
            var env = 1f
            if (t < a) env = t / a
            val rem = dur - t
            if (rem < r) env *= (rem / r).coerceAtLeast(0f)
            env *= 0.85f + 0.15f * sin(TWO_PI * 0.17f * (start + t))
            buf[i0 + i] += lp * per * env * 0.55f
        }
    }

    private fun note(buf: FloatArray, at: Float, dur: Float, freq: Float, amp: Float, timbre: Int) {
        val i0 = (at * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        var ph = 0f
        var lp = 0f
        val inc = freq / SAMPLE_RATE
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            ph += inc
            val p = ph - ph.toInt()
            val raw = when (timbre) {
                0 -> sin(ph * TWO_PI)
                1 -> (if (p < 0.5f) 1f else -1f) * 0.5f + sin(ph * TWO_PI) * 0.5f
                2 -> sin(ph * TWO_PI) + sin(ph * TWO_PI * 2f) * 0.3f
                else -> p * 2f - 1f
            }
            lp += (raw - lp) * 0.28f
            val attack = (t / 0.03f).coerceAtMost(1f)
            val decay = exp(-t * if (timbre == 2) 1.6f else 0.6f)
            val release = ((dur - t) / 0.15f).coerceIn(0f, 1f)
            buf[idx] += lp * amp * attack * decay * release
        }
    }

    private fun impact(buf: FloatArray, at: Float, amp: Float, f0: Float, f1: Float, dur: Float, noiseAmp: Float) {
        val i0 = (at * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val rng = Random((at * 100).toInt() + 7)
        var ph = 0f
        var lp = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            val f = f1 + (f0 - f1) * exp(-t * 5f)
            ph += f / SAMPLE_RATE
            val body = sin(ph * TWO_PI) * exp(-t * 2.6f)
            val nz = rng.nextFloat() * 2f - 1f
            lp += (nz - lp) * 0.15f
            buf[idx] += (body + lp * noiseAmp) * amp * (1f - (t / dur).coerceAtMost(1f) * 0.2f)
        }
    }

    private fun noiseBed(
        buf: FloatArray, start: Float, dur: Float, amp: Float, lpCoef: Float,
        attack: Float, release: Float, seed: Int, lfoHz: Float = 0f, lfoDepth: Float = 0f, hp: Boolean = false,
    ) {
        val i0 = (start * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val rng = Random(seed)
        var lp = 0f
        var hpState = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            val nz = rng.nextFloat() * 2f - 1f
            lp += (nz - lp) * lpCoef
            var v = lp * 2.2f
            if (hp) {
                hpState += (v - hpState) * 0.08f
                v -= hpState
            }
            var env = 1f
            if (t < attack) env = t / attack
            val rem = dur - t
            if (rem < release) env *= (rem / release).coerceAtLeast(0f)
            if (lfoHz > 0f) env *= (1f - lfoDepth) + lfoDepth * (0.5f + 0.5f * sin(TWO_PI * lfoHz * t + seed))
            buf[idx] += v * amp * env
        }
    }

    private fun staticBurst(buf: FloatArray, at: Float, dur: Float, amp: Float, seed: Int) {
        noiseBed(buf, at, dur, amp, 0.6f, 0.01f, 0.05f, seed, hp = true)
    }

    /** Radio-style comms garble: original sound design, no recorded or synthetic words. */
    private fun radioVoice(buf: FloatArray, start: Float, dur: Float, amp: Float, seed: Int) {
        val i0 = (start * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val rng = Random(seed)
        var ph = 0f
        var lp1 = 0f
        var lp2 = 0f
        var sylT = 0f
        var sylAmp = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            if (sylT <= 0f) {
                sylT = 0.07f + rng.nextFloat() * 0.13f
                sylAmp = if (rng.nextFloat() < 0.82f) 0.55f + rng.nextFloat() * 0.45f else 0f
                ph += rng.nextFloat() * 25f
            }
            sylT -= 1f / SAMPLE_RATE
            val f0 = 118f + 26f * sin(TWO_PI * 0.7f * t + seed) + 14f * sin(TWO_PI * 3.1f * t)
            ph += f0 / SAMPLE_RATE
            val p = ph - ph.toInt()
            val raw = (p * 2f - 1f) * 0.65f + (rng.nextFloat() * 2f - 1f) * 0.35f
            lp1 += (raw - lp1) * 0.35f
            lp2 += (lp1 - lp2) * 0.35f
            val band = lp1 - lp2 * 0.6f
            val env = sylAmp * (0.75f + 0.25f * sin(TWO_PI * 31f * t))
            buf[idx] += band * env * amp
        }
    }

    private fun beep(buf: FloatArray, at: Float, freq: Float, dur: Float, amp: Float) {
        val i0 = (at * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        var ph = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            ph += freq / SAMPLE_RATE
            val env = (t / 0.005f).coerceAtMost(1f) * ((dur - t) / 0.01f).coerceIn(0f, 1f)
            buf[idx] += sin(ph * TWO_PI) * amp * env
        }
    }

    private fun heartbeat(buf: FloatArray, from: Float, to: Float, interval: Float, amp: Float) {
        var t = from
        while (t < to) {
            impact(buf, t, amp, 70f, 42f, 0.22f, 0.1f)
            impact(buf, t + interval * 0.28f, amp * 0.7f, 70f, 42f, 0.22f, 0.1f)
            t += interval
        }
    }

    private fun growl(buf: FloatArray, at: Float, dur: Float, amp: Float, f0: Float, f1: Float) {
        val i0 = (at * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val rng = Random(31 + at.toInt())
        var ph = 0f
        var lp = 0f
        var sub = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            val u = t / dur
            val f = f0 + (f1 - f0) * u + 6f * sin(TWO_PI * 11f * t)
            ph += f / SAMPLE_RATE
            val p = ph - ph.toInt()
            val saw = p * 2f - 1f
            val nz = rng.nextFloat() * 2f - 1f
            lp += (saw * 0.7f + nz * 0.3f - lp) * 0.10f
            val trem = 0.65f + 0.35f * sin(TWO_PI * 23f * t)
            val env = (t / 0.12f).coerceAtMost(1f) * ((dur - t) / 0.3f).coerceIn(0f, 1f)
            sub += (lp * 2.4f - sub) * 0.2f
            buf[idx] += sub * trem * env * amp
        }
    }

    private fun shimmer(buf: FloatArray, start: Float, dur: Float, freqs: FloatArray, amp: Float, seed: Int) {
        val i0 = (start * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val phases = FloatArray(freqs.size)
        val incs = FloatArray(freqs.size) { freqs[it] / SAMPLE_RATE * (if (it % 2 == 0) 1.001f else 0.999f) }
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            var s = 0f
            for (k in freqs.indices) {
                phases[k] += incs[k]
                s += sin(phases[k] * TWO_PI)
            }
            val env = (t / 0.6f).coerceAtMost(1f) * ((dur - t) / 0.8f).coerceIn(0f, 1f)
            val trem = 0.6f + 0.4f * sin(TWO_PI * (0.35f + 0.07f * seed) * t)
            buf[idx] += s / freqs.size * env * trem * amp
        }
    }

    private fun riser(buf: FloatArray, start: Float, dur: Float, fromFreq: Float, toFreq: Float, amp: Float, seed: Int) {
        val i0 = (start * SAMPLE_RATE).toInt()
        val n = (dur * SAMPLE_RATE).toInt()
        val rng = Random(seed)
        var ph = 0f
        var lp = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            val u = t / dur
            val f = fromFreq * (toFreq / fromFreq).pow(u)
            ph += f / SAMPLE_RATE
            val p = ph - ph.toInt()
            val tone = sin(ph * TWO_PI) * 0.6f + (p * 2f - 1f) * 0.4f
            val nz = rng.nextFloat() * 2f - 1f
            lp += (nz - lp) * (0.05f + 0.25f * u)
            buf[idx] += (tone * 0.5f + lp * 1.4f) * u * u * amp
        }
    }

    private fun siren(buf: FloatArray, start: Float, end: Float, amp: Float, fA: Float, fB: Float, period: Float) {
        val i0 = (start * SAMPLE_RATE).toInt()
        val n = ((end - start) * SAMPLE_RATE).toInt()
        var ph = 0f
        for (i in 0 until n) {
            val idx = i0 + i
            if (idx >= buf.size) break
            val t = i / SAMPLE_RATE.toFloat()
            val cyc = (t % period) / period
            val f = if (cyc < 0.5f) fA + (fB - fA) * (cyc * 2f) else fB - (fB - fA) * ((cyc - 0.5f) * 2f)
            ph += f / SAMPLE_RATE
            val p = ph - ph.toInt()
            val s = if (p < 0.5f) 1f else -1f
            val env = (t / 0.8f).coerceAtMost(1f) * ((end - start - t) / 0.5f).coerceIn(0f, 1f)
            buf[idx] += s * amp * env * 0.6f
        }
    }

    private fun clink(buf: FloatArray, at: Float, amp: Float, base: Float) {
        val freqs = floatArrayOf(base, base * 1.51f, base * 2.13f)
        val i0 = (at * SAMPLE_RATE).toInt()
        val n = (0.18f * SAMPLE_RATE).toInt()
        for (k in freqs.indices) {
            var ph = 0f
            for (i in 0 until n) {
                val idx = i0 + i
                if (idx >= buf.size) break
                val t = i / SAMPLE_RATE.toFloat()
                ph += freqs[k] / SAMPLE_RATE
                buf[idx] += sin(ph * TWO_PI) * exp(-t * (26f + k * 9f)) * amp / freqs.size
            }
        }
    }
}
