package com.example.game.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.CinematicScript
import com.example.game.CinematicScene
import com.example.game.PixelSprites
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * In-engine pixel-art film renderer for the RIFT RUNNER opening cinematic.
 * Everything is drawn at a logical 480 x 270 resolution and scaled to cover the screen,
 * so the film matches the game's pixel-art identity and needs no video assets.
 */
private const val LW = 480f
private const val LH = 270f

/** Fraction of screen height used by the cinematic letterbox bars. */
const val CINEMATIC_BAR_FRACTION = 0.07f

private val C_Cyan = Color(0xFF24F0FF)
private val C_Violet = Color(0xFFB35CFF)
private val C_Amber = Color(0xFFFFB627)
private val C_AmberBright = Color(0xFFFFE066)
private val C_Ember = Color(0xFFFF5A36)
private val C_Crimson = Color(0xFFE84A3C)
private val C_White = Color(0xFFFFF8EE)

internal fun hash01(i: Int, seed: Int): Float {
    var x = i * 374761393 + seed * 668265263
    x = (x xor (x shr 13)) * 1274126177
    x = x xor (x shr 16)
    return (x and 0x7FFFFFFF) / 2147483647f
}

private fun wrap(v: Float, m: Float): Float = ((v % m) + m) % m

private fun ease(u: Float): Float {
    val c = u.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

internal fun plateAlpha(t: Float, start: Float, end: Float, fadeIn: Float, fadeOut: Float): Float {
    if (t <= start || t >= end) return 0f
    return ((t - start) / fadeIn).coerceIn(0f, 1f) * ((end - t) / fadeOut).coerceIn(0f, 1f)
}

private fun DrawScope.rect(x: Float, y: Float, w: Float, h: Float, color: Color, alpha: Float = 1f) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.002f || w <= 0f || h <= 0f) return
    drawRect(color = color, topLeft = Offset(x, y), size = Size(w, h), alpha = a)
}

private fun DrawScope.glow(x: Float, y: Float, r: Float, color: Color, alpha: Float) {
    val a = alpha.coerceIn(0f, 1f)
    if (a <= 0.002f || r <= 0f) return
    drawCircle(color = color, radius = r, center = Offset(x, y), alpha = a)
}

// ---------------------------------------------------------------------------
// Entry point
// ---------------------------------------------------------------------------

internal fun DrawScope.drawCinematicFrame(time: Float, sprites: PixelSprites) {
    drawRect(Color(0xFF020306), size = size)
    val cover = max(size.width / LW, size.height / LH)
    val offX = (size.width - LW * cover) / 2f
    val offY = (size.height - LH * cover) / 2f
    withTransform({
        translate(offX, offY)
        scale(cover, cover, pivot = Offset.Zero)
    }) {
        clipRect(0f, 0f, LW, LH) {
            when (CinematicScript.sceneAt(time)) {
                CinematicScene.DARKNESS -> drawDarkness(time)
                CinematicScene.FALL -> drawFall(time)
                CinematicScene.NIGHTMARE -> drawNightmare(time)
                CinematicScene.ELIAS -> drawElias(time, sprites)
                CinematicScene.SIGNAL -> drawSignal(time, sprites)
                CinematicScene.TITLE -> drawTitle(time)
            }
            drawVignette()
            drawCutFades(time)
        }
    }
    // Letterbox bars and film grain are drawn in screen space.
    val bar = size.height * CINEMATIC_BAR_FRACTION
    drawRect(Color.Black, topLeft = Offset(0f, 0f), size = Size(size.width, bar))
    drawRect(Color.Black, topLeft = Offset(0f, size.height - bar), size = Size(size.width, bar))
    drawGrain(time)
}

private fun DrawScope.drawGrain(t: Float) {
    val frame = (t * 24f).toInt()
    for (i in 0 until 120) {
        val x = hash01(i * 3 + 1, frame) * size.width
        val y = hash01(i * 3 + 2, frame + 17) * size.height
        val a = 0.03f + hash01(i * 3 + 3, frame + 31) * 0.06f
        val col = if (i % 3 == 0) Color.White else Color(0xFF9FC7E8)
        drawRect(col, topLeft = Offset(x, y), size = Size(1.5f, 1.5f), alpha = a)
    }
    val step = (size.height / 135f).coerceAtLeast(2f)
    var y = 0f
    while (y < size.height) {
        drawRect(Color.Black, topLeft = Offset(0f, y), size = Size(size.width, step * 0.5f), alpha = 0.08f)
        y += step
    }
}

private fun DrawScope.drawVignette() {
    drawRect(
        brush = Brush.radialGradient(listOf(Color.Transparent, Color(0xB304060B)), center = Offset(240f, 135f), radius = 310f),
        topLeft = Offset(0f, 0f), size = Size(LW, LH),
    )
}

private fun DrawScope.drawCutFades(t: Float) {
    for (b in floatArrayOf(
        CinematicScript.DARKNESS_END,
        CinematicScript.FALL_END,
        CinematicScript.NIGHTMARE_END,
        CinematicScript.ELIAS_END,
        CinematicScript.SIGNAL_END,
    )) {
        val d = abs(t - b)
        if (d < 0.22f) rect(0f, 0f, LW, LH, Color.Black, 0.75f * (1f - d / 0.22f))
    }
    val fadeOut = ((t - CinematicScript.TITLE_FADE_START) / (CinematicScript.TOTAL_DURATION - CinematicScript.TITLE_FADE_START - 0.15f)).coerceIn(0f, 1f)
    if (fadeOut > 0f) rect(0f, 0f, LW, LH, Color.Black, fadeOut)
}

// ---------------------------------------------------------------------------
// Shared environment pieces
// ---------------------------------------------------------------------------

private val FAR_TOWERS: List<FloatArray> = buildList {
    var x = -80f
    var i = 0
    while (x < 600f) {
        val w = 14f + hash01(i, 71) * 22f
        val h = 34f + hash01(i, 72) * 70f
        add(floatArrayOf(x, w, h, hash01(i, 73), hash01(i, 74)))
        x += w + 2f + hash01(i, 75) * 8f
        i++
    }
}

private val MID_TOWERS: List<FloatArray> = buildList {
    var x = -100f
    var i = 0
    while (x < 640f) {
        val w = 22f + hash01(i, 81) * 20f
        val h = 44f + hash01(i, 82) * 64f
        add(floatArrayOf(x, w, h, hash01(i, 83)))
        x += w + 6f + hash01(i, 84) * 18f
        i++
    }
}

private val NIGHTMARE_EYES: List<FloatArray> = listOf(
    floatArrayOf(292f, 146f, 21.3f, 0f),
    floatArrayOf(118f, 164f, 22.7f, 1f),
    floatArrayOf(360f, 138f, 23.4f, 0f),
    floatArrayOf(206f, 128f, 24.9f, 0f),
    floatArrayOf(408f, 158f, 26.4f, 1f),
    floatArrayOf(150f, 122f, 27.4f, 0f),
)

private fun DrawScope.drawRift(cx: Float, cy: Float, t: Float, power: Float) {
    val pulse = 1f + 0.05f * sin(t * 2.3f)
    glow(cx, cy, 78f * pulse, C_Violet, 0.07f * power)
    glow(cx, cy, 52f * pulse, C_Violet, 0.11f * power)
    glow(cx, cy, 34f * pulse, C_Cyan, 0.16f * power)
    glow(cx, cy, 20f * pulse, C_Cyan, 0.24f * power)
    val frame = (t * 10f).toInt()
    val rx = 13f * pulse
    val ry = 44f * pulse
    fun tear(scaleX: Float, scaleY: Float, jitterBase: Float, jitterSpan: Float, seed: Int): Path {
        val p = Path()
        for (k in 0..16) {
            val a = (k / 16f) * 6.2832f
            val j = jitterBase + jitterSpan * hash01(k + seed, frame + seed)
            val x = cx + cos(a) * rx * scaleX * j
            val y = cy + sin(a) * ry * scaleY * j
            if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }
    drawPath(tear(1f, 1f, 0.72f, 0.5f, 0), C_Violet, alpha = 0.55f * power)
    drawPath(tear(0.62f, 0.8f, 0.62f, 0.4f, 20), C_Cyan, alpha = 0.85f * power)
    drawPath(tear(0.30f, 0.6f, 0.55f, 0.35f, 40), C_White, alpha = 0.9f * power)
    for (k in 0 until 7) {
        val a = hash01(k, 91) * 6.2832f
        val len = 26f + hash01(k, 92 + frame / 2) * 44f
        val x1 = cx + cos(a) * (rx + 6f)
        val y1 = cy + sin(a) * (ry * 0.7f + 4f)
        val x2 = cx + cos(a + (hash01(k, 93) - 0.5f) * 0.5f) * (rx + len)
        val y2 = cy + sin(a) * (ry + len * 0.8f)
        drawLine(C_Cyan, Offset(x1, y1), Offset(x2, y2), strokeWidth = 1f, alpha = 0.25f * power * (0.5f + 0.5f * hash01(k, frame)))
    }
    val boltFrame = frame % 5
    if (boltFrame < 2) {
        var bx = cx + (hash01(boltFrame, 95) - 0.5f) * 8f
        var by = cy - 34f
        for (s in 0 until 5) {
            val nx = bx + (hash01(s + boltFrame * 7, frame + 3) - 0.5f) * 16f
            val ny = by + 13f
            drawLine(C_White, Offset(bx, by), Offset(nx, ny), strokeWidth = 1.2f, alpha = 0.85f * power)
            bx = nx
            by = ny
        }
    }
    rect(cx - 3f, cy + 30f, 6f, 60f, C_Cyan, 0.06f * power)
}

private fun DrawScope.drawSmokeColumn(
    x: Float, baseY: Float, height: Float, t: Float, seed: Int, density: Int, alpha: Float, tint: Color,
) {
    for (i in 0 until density) {
        val age = (i / density.toFloat() + t * 0.055f) % 1f
        val y = baseY - age * height
        val drift = hash01(i, seed) * 10f - 5f + sin(t * 0.8f + i * 1.7f + seed) * 4f - age * age * 18f
        val r = 5f + age * 15f
        val a = alpha * (1f - age) * (0.5f + 0.5f * hash01(i, seed + 3))
        drawCircle(tint, radius = r, center = Offset(x + drift, y), alpha = a)
    }
}

private fun DrawScope.drawFire(x: Float, baseY: Float, t: Float, scale: Float, seed: Int) {
    val flick = (0.75f + 0.25f * sin(t * 17f + seed) + 0.12f * sin(t * 31f + seed * 2f)).coerceAtLeast(0.35f)
    glow(x, baseY - 4f * scale, 26f * scale, C_Ember, 0.22f)
    glow(x, baseY - 4f * scale, 12f * scale, C_Amber, 0.35f * flick)
    rect(x - 6f * scale, baseY - 8f * scale * flick, 12f * scale, 8f * scale * flick, C_Ember, 0.9f)
    rect(x - 4f * scale, baseY - 14f * scale * flick, 8f * scale, 10f * scale * flick, C_Amber, 0.9f)
    rect(x - 2f * scale, baseY - 19f * scale * flick, 4f * scale, 10f * scale * flick, C_AmberBright, 0.95f)
    for (i in 0 until 6) {
        val age = (t * 0.7f + hash01(i, seed + 9)) % 1f
        val sx = x + (hash01(i, seed + 5) - 0.5f) * 26f * scale + sin(t * 2f + i) * 4f
        val sy = baseY - age * 46f * scale
        rect(sx, sy, 1.2f, 1.2f, C_AmberBright, (1f - age) * 0.8f)
    }
}

private fun DrawScope.drawRain(t: Float, count: Int, alpha: Float, speed: Float, wind: Float) {
    for (i in 0 until count) {
        val seedX = hash01(i, 201)
        val seedY = hash01(i, 202)
        val sp = 0.7f + hash01(i, 203) * 0.6f
        val y = wrap(seedY * 320f + t * speed * sp, 320f) - 25f
        val x = wrap(seedX * 620f + t * wind * sp, 620f) - 70f
        val len = 5f + hash01(i, 204) * 8f
        drawLine(
            Color(0xFFA8D4F2),
            Offset(x, y),
            Offset(x + wind * 0.035f, y + len),
            strokeWidth = 1f,
            alpha = alpha * (0.5f + 0.5f * sp),
        )
    }
}

private fun DrawScope.drawExplosion(u: Float, at: Float, x: Float, y: Float) {
    val d = u - at
    if (d < 0f || d > 0.55f) return
    val p = d / 0.55f
    glow(x, y, 14f + p * 70f, C_Amber, (1f - p) * 0.5f)
    glow(x, y, 6f + p * 26f, C_White, (1f - p) * 0.7f)
}

private fun DrawScope.drawDropship(x: Float, y: Float, t: Float, scale: Float) {
    if (x < -50f || x > 530f) return
    val s = scale
    val cone = Path().apply {
        moveTo(x - 4f * s, y + 3f * s)
        lineTo(x - 22f * s, y + 62f * s)
        lineTo(x + 16f * s, y + 62f * s)
        lineTo(x + 6f * s, y + 3f * s)
        close()
    }
    drawPath(cone, Color(0xFFBFE9FF), 0.06f)
    rect(x - 16f * s, y - 2f * s, 32f * s, 5f * s, Color(0xFF0B111C))
    rect(x - 6f * s, y - 5f * s, 14f * s, 4f * s, Color(0xFF131C2A))
    rect(x - 20f * s, y - 1f * s, 6f * s, 2f * s, Color(0xFF131C2A))
    rect(x - 8f * s, y, 6f * s, 1.4f * s, C_Cyan, 0.9f)
    val blink = if (sin(t * 8f) > 0f) 1f else 0.2f
    rect(x - 17f * s, y - 3f * s, 2f * s, 2f * s, C_Crimson, blink)
    rect(x + 15f * s, y - 3f * s, 2f * s, 2f * s, C_Crimson, 1.2f - blink)
    rect(x + 18f * s, y, 5f * s, 3f * s, C_Amber, 0.55f + 0.3f * sin(t * 31f))
}

private fun DrawScope.drawSearchlight(x: Float, y: Float, angle: Float, len: Float, alpha: Float) {
    val spread = 0.10f
    val p = Path().apply {
        moveTo(x, y)
        lineTo(x + cos(angle - spread) * len, y + sin(angle - spread) * len)
        lineTo(x + cos(angle + spread) * len, y + sin(angle + spread) * len)
        close()
    }
    drawPath(p, Color(0xFFBFE9FF), alpha)
}

// ---------------------------------------------------------------------------
// Scene 1 - The Darkness (0 - 5s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawDarkness(t: Float) {
    drawRect(Color(0xFF020306), topLeft = Offset(0f, 0f), size = Size(LW, LH))
    drawRect(
        brush = Brush.radialGradient(listOf(Color(0xFF0B1424), Color.Transparent), center = Offset(240f, 150f), radius = 260f),
        topLeft = Offset.Zero, size = Size(LW, LH),
        alpha = 0.7f * plateAlpha(t, 0.2f, 5.2f, 1.0f, 0.5f),
    )
    val beaconAlpha = plateAlpha(t, 0.4f, 5.2f, 1.2f, 0.3f)
    val ang = (t * 0.9f) % 1f * 6.2832f
    val bx = 78f
    val by = 96f
    glow(bx, by, 34f, Color(0xFFD92B4B), 0.05f * beaconAlpha)
    glow(bx, by, 16f, C_Crimson, 0.10f * beaconAlpha * (0.6f + 0.4f * sin(t * 7f)))
    val beam = Path().apply {
        moveTo(bx, by)
        lineTo(bx + cos(ang) * 140f, by + sin(ang) * 60f)
        lineTo(bx + cos(ang + 0.28f) * 140f, by + sin(ang + 0.28f) * 60f)
        close()
    }
    drawPath(beam, C_Crimson, alpha = 0.05f * beaconAlpha)
    for (i in 0 until 34) {
        val x = wrap(hash01(i, 5) * 480f + t * (4f + hash01(i, 6) * 8f), 480f)
        val y = hash01(i, 7) * 270f + sin(t * 0.7f + i) * 4f
        rect(x, y, 1f, 1f, Color(0xFF9FC7E8), 0.10f + 0.10f * hash01(i, 8))
    }
    // Signal scope line (radio static)
    val scopeAlpha = plateAlpha(t, 0.8f, 5.2f, 1.0f, 0.4f)
    val baseY = 176f
    for (i in 0 until 96) {
        val x = 150f + i * 1.9f
        val n = sin(i * 0.35f + t * 9f) * 0.5f + sin(i * 0.9f - t * 13f) * 0.5f
        val rnd = (hash01(i, (t * 14f).toInt()) - 0.5f) * 2f
        val h = abs(n + rnd * 0.5f).coerceAtMost(1f) * (2.5f + 6f * hash01(i, (t * 8f).toInt() + 3))
        rect(x, baseY - h, 1f, h * 2f, C_Cyan, 0.22f * scopeAlpha)
    }
    rect(150f, baseY - 0.5f, 182f, 1f, C_Cyan, 0.12f * scopeAlpha)
}

// ---------------------------------------------------------------------------
// Scene 2 - The Fall of Kestrel (5 - 20s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawFall(t: Float) {
    val u = (t - CinematicScript.DARKNESS_END).coerceIn(0f, 15f)
    val uu = u / 15f
    val camX = 24f + ease(uu) * 96f
    val zoom = 1f + 0.11f * ease(((u - 6.5f) / 8.5f).coerceIn(0f, 1f))
    val shake = maxOf(
        if (u >= 3.2f) (1f - (u - 3.2f) / 0.55f).coerceIn(0f, 1f) else 0f,
        if (u >= 10.4f) (1f - (u - 10.4f) / 0.65f).coerceIn(0f, 1f) else 0f,
        if (u >= 13.4f) (1f - (u - 13.4f) / 0.55f).coerceIn(0f, 1f) else 0f,
    )
    val shX = sin(t * 57f) * 2.4f * shake
    val shY = cos(t * 49f) * 1.7f * shake
    val horizon = 178f
    withTransform({
        scale(zoom, zoom, pivot = Offset(240f, 135f))
        translate(shX, shY)
    }) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFF04070E),
                0.45f to Color(0xFF0A1322),
                0.72f to Color(0xFF172539),
                0.95f to Color(0xFF3A2838),
                1f to Color(0xFF4A2A30),
                startY = 0f, endY = 270f,
            ),
            topLeft = Offset(0f, 0f), size = Size(LW, LH),
        )
        val riftX = 346f - camX * 0.18f
        drawRect(
            brush = Brush.radialGradient(listOf(Color(0x66FF5A36), Color(0x22FFB627), Color.Transparent), center = Offset(220f - camX * 0.3f, horizon), radius = 190f),
            topLeft = Offset(0f, 0f), size = Size(LW, LH),
        )
        for (i in 0 until 44) {
            val sx = wrap(hash01(i, 301) * 620f - camX * 0.08f, 620f) - 70f
            val sy = 8f + hash01(i, 302) * 84f
            val tw = 0.25f + 0.55f * (0.5f + 0.5f * sin(t * (1.2f + hash01(i, 303) * 2f) + i))
            rect(sx, sy, 1f, 1f, Color(0xFFBBD4EE), tw * 0.7f)
        }
        // Far skyline
        for (b in FAR_TOWERS) {
            val x = b[0] - camX * 0.28f
            val w = b[1]
            val h = b[2]
            if (x > -40f && x < 520f) {
                rect(x, horizon - h + 4f, w, h, Color(0xFF111B2B))
                if (b[3] > 0.55f) rect(x, horizon - h + 1f, w * 0.45f, 3f, Color(0xFF111B2B))
                if (b[4] > 0.6f) rect(x + w * 0.5f, horizon - h - 6f, 1f, 10f, Color(0xFF1A2638))
                val cols = (w / 6f).toInt().coerceAtLeast(1)
                for (c in 0 until cols) {
                    if (hash01(c + b[0].toInt(), 311) > 0.62f) {
                        val wy = horizon - h + 8f + hash01(c, 312) * (h - 14f)
                        val lit = if (hash01(c, 313 + (t * 0.2f).toInt()) > 0.75f) C_Cyan else C_Amber
                        rect(x + 3f + c * 6f, wy, 1.6f, 2f, lit, 0.5f)
                    }
                }
            }
        }
        drawRift(riftX, 102f, t, 1f)
        // Mid skyline
        for (b in MID_TOWERS) {
            val x = b[0] - camX * 0.6f
            val w = b[1]
            val h = b[2]
            if (x > -50f && x < 530f) {
                val top = horizon - h
                if (b[3] > 0.6f) {
                    val p = Path().apply {
                        moveTo(x, horizon); lineTo(x, top + 8f); lineTo(x + w * 0.4f, top + 8f)
                        lineTo(x + w * 0.55f, top + 20f); lineTo(x + w, top + 26f); lineTo(x + w, horizon); close()
                    }
                    drawPath(p, Color(0xFF0C1320))
                } else {
                    rect(x, top, w, h, Color(0xFF0C1320))
                    if (b[3] > 0.25f) rect(x, top - 6f, w * 0.3f, 6f, Color(0xFF0C1320))
                }
                rect(x, top + 4f, 1.4f, h - 4f, Color(0xFF22344C), 0.5f)
                if (hash01((b[0] / 10f).toInt(), 321) > 0.5f) {
                    val blink = if (sin(t * 3.4f + b[0]) > 0.2f) 0.85f else 0.15f
                    rect(x + w * 0.7f, top - 3f, 2f, 2f, C_Crimson, blink)
                }
            }
        }
        // Smoke and roof fires
        val fires = floatArrayOf(120f, 262f, 408f, 512f)
        for (fi in fires.indices) {
            drawSmokeColumn(fires[fi] - camX * 0.6f, horizon - 46f, 120f, t, 400 + fi, 12, 0.42f, Color(0xFF1C1A26))
        }
        for (fi in fires.indices) {
            drawFire(fires[fi] - camX * 0.6f, horizon - 48f, t, 0.9f + 0.25f * (fi % 2), 410 + fi)
        }
        drawExplosion(u, 3.2f, 150f - camX * 0.3f, 156f)
        drawExplosion(u, 10.4f, 408f - camX * 0.3f, 150f)
        drawExplosion(u, 13.4f, 250f - camX * 0.6f, 152f)
        // Overpass with a broken gap
        val op = -camX * 0.85f
        rect(-60f + op, 136f, 280f, 7f, Color(0xFF070B13))
        rect(310f + op, 136f, 290f, 7f, Color(0xFF070B13))
        for (px in floatArrayOf(20f, 110f, 200f, 340f, 440f, 530f)) rect(px + op, 143f, 5f, 36f, Color(0xFF070B13))
        rect(-60f + op, 136f, 280f, 1.4f, Color(0xFF3A4A60), 0.6f)
        rect(310f + op, 136f, 290f, 1.4f, Color(0xFF3A4A60), 0.6f)
        if (u in 2.6f..8.8f) {
            val p = (u - 2.6f) / 6.2f
            drawDropship(540f - p * 640f + op, 104f - sin(p * 3.14f) * 12f, t, 1f)
        }
        if (u in 9.6f..14.6f) {
            val p = (u - 9.6f) / 5f
            drawDropship(520f - p * 560f + op, 78f + sin(p * 3.14f) * 8f, t, 0.7f)
        }
        drawSearchlight(72f - camX * 0.7f, 178f, -1.25f + 0.35f * sin(t * 0.6f), 150f, 0.05f)
        drawSearchlight(430f - camX * 0.7f, 178f, -1.65f + 0.3f * sin(t * 0.5f + 1.3f), 130f, 0.045f)
        // Foreground ridge
        val fgShift = -camX
        val ridge = Path().apply {
            moveTo(-120f, 272f)
            lineTo(-120f, 232f)
            lineTo(20f + fgShift, 224f)
            lineTo(70f + fgShift, 228f)
            lineTo(130f + fgShift, 218f)
            lineTo(180f + fgShift, 226f)
            lineTo(240f + fgShift, 222f)
            lineTo(300f + fgShift, 230f)
            lineTo(360f + fgShift, 220f)
            lineTo(420f + fgShift, 227f)
            lineTo(500f + fgShift, 224f)
            lineTo(640f + fgShift, 238f)
            lineTo(640f, 272f)
            close()
        }
        drawPath(ridge, Color(0xFF04060B))
        // Tiny evacuation column moving along the ridge
        for (i in 0 until 5) {
            val sx = 372f - u * 9f - i * 12f + fgShift
            val step = sin(t * 9f + i * 1.4f)
            rect(sx, 213f, 4f, 3f, Color(0xFF04060B))
            rect(sx, 216f, 5f, 5f, Color(0xFF04060B))
            rect(sx + 1f, 221f + maxOf(0f, step) * 1.5f, 1.6f, 3f, Color(0xFF04060B))
            rect(sx + 3f, 221f + maxOf(0f, -step) * 1.5f, 1.6f, 3f, Color(0xFF04060B))
            rect(sx + 5f, 215f, 1f, 5f, C_Crimson, 0.5f)
            if (i == 1) {
                val beam = Path().apply {
                    moveTo(sx, 217f); lineTo(sx - 34f, 206f); lineTo(sx - 32f, 212f); close()
                }
                drawPath(beam, Color(0xFFBFE9FF), 0.10f)
            }
        }
        // Wrecked vehicle on the ridge
        val wx = 96f + fgShift
        rect(wx, 218f, 34f, 8f, Color(0xFF0A0E16))
        rect(wx + 8f, 213f, 16f, 6f, Color(0xFF0A0E16))
        rect(wx + 10f, 214f, 5f, 3f, Color(0xFF33506A), 0.8f)
        rect(wx + 25f, 215f, 2f, 2f, C_Amber, 0.6f + 0.4f * sin(t * 9f))
        drawCircle(Color(0xFF04060B), 3f, Offset(wx + 8f, 226f))
        drawCircle(Color(0xFF04060B), 3f, Offset(wx + 27f, 226f))
        // Tilted street lamp
        val lx = 300f + fgShift
        drawLine(Color(0xFF05080F), Offset(lx, 224f), Offset(lx + 8f, 182f), strokeWidth = 2f)
        drawLine(Color(0xFF05080F), Offset(lx + 8f, 182f), Offset(lx - 4f, 179f), strokeWidth = 2f)
        rect(lx - 8f, 178f, 6f, 2f, C_Amber, if (sin(t * 11f) > -0.6f) 0.8f else 0.2f)
        // Embers and ash
        for (i in 0 until 38) {
            val ex = wrap(hash01(i, 351) * 560f + sin(t * 0.9f + i) * 14f - camX * 0.7f, 560f) - 40f
            val ey = wrap(hash01(i, 352) * 210f - t * (10f + hash01(i, 353) * 16f), 220f)
            val amber = i % 3 != 0
            rect(ex, ey, 1.3f, 1.3f, if (amber) C_Amber else Color(0xFF9C8A84), if (amber) 0.65f else 0.35f)
        }
        drawRain(t, 70, 0.16f, 200f, -70f)
    }
}

// ---------------------------------------------------------------------------
// Scene 3 - The Nightmare (20 - 30s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawSoldier(x: Float, baseY: Float, t: Float, idx: Int, crouch: Boolean) {
    val body = Color(0xFF03050A)
    if (crouch) {
        rect(x, baseY - 14f, 5f, 5f, body)
        rect(x - 1f, baseY - 9f, 10f, 6f, body)
        rect(x - 5f, baseY - 8f, 6f, 2f, body)
        rect(x + 9f, baseY - 11f, 9f, 2f, body)
        rect(x + 3f, baseY - 6f, 3f, 6f, body)
        rect(x + 6f, baseY - 6f, 3f, 6f, body)
        rect(x + 10f, baseY - 11f, 1.4f, 8f, C_Crimson, 0.5f)
    } else {
        val step = sin(t * 10f + idx * 1.7f)
        rect(x + 1f, baseY - 22f, 5f, 5f, body)
        rect(x, baseY - 17f, 7f, 8f, body)
        rect(x - 6f, baseY - 15f, 7f, 2f, body)
        rect(x + 1f, baseY - 9f + maxOf(0f, step) * 2f, 2.4f, 9f, body)
        rect(x + 4f, baseY - 9f + maxOf(0f, -step) * 2f, 2.4f, 9f, body)
        rect(x + 7f, baseY - 22f, 1.4f, 10f, C_Crimson, 0.45f)
        rect(x - 2f, baseY - 14f, 1.2f, 4f, C_Crimson, 0.35f)
    }
}

private fun DrawScope.drawNightmare(t: Float) {
    val u = (t - CinematicScript.FALL_END).coerceIn(0f, 10f)
    val zoom = 1f + 0.06f * (u / 10f)
    val shake = maxOf(
        if (u >= 4.2f) (1f - (u - 4.2f) / 1.0f).coerceIn(0f, 1f) else 0f,
        if (u >= 7.6f) (1f - (u - 7.6f) / 0.9f).coerceIn(0f, 1f) else 0f,
    )
    val shX = sin(t * 61f) * 3.4f * shake + sin(t * 1.9f) * 1.1f
    val shY = cos(t * 53f) * 2.4f * shake + cos(t * 1.3f) * 0.8f - ease(((u - 6.8f) / 2.0f).coerceIn(0f, 1f)) * 8f
    withTransform({
        scale(zoom, zoom, pivot = Offset(240f, 160f))
        translate(shX, shY)
    }) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFF04060C), 0.5f to Color(0xFF120E18), 0.78f to Color(0xFF281622), 1f to Color(0xFF0A0A10),
                startY = 0f, endY = 270f,
            ),
            topLeft = Offset(-20f, -30f), size = Size(540f, 330f),
        )
        glow(452f, 108f, 90f, C_Violet, 0.10f)
        glow(456f, 108f, 46f, C_Cyan, 0.12f)
        // Distant ruins
        for (i in 0 until 9) {
            val bx = -30f + i * 62f + hash01(i, 501) * 18f
            val bw = 26f + hash01(i, 502) * 26f
            val bh = 34f + hash01(i, 503) * 52f
            val top = 212f - bh
            val p = Path().apply {
                moveTo(bx, 212f); lineTo(bx, top + 6f); lineTo(bx + bw * 0.45f, top + 6f)
                lineTo(bx + bw * 0.6f, top + 18f); lineTo(bx + bw, top + 26f); lineTo(bx + bw, 212f); close()
            }
            drawPath(p, Color(0xFF0B0D16), 0.9f)
        }
        // Perimeter fence with a breach gap
        for (px in 0 until 18) {
            val fx = -20f + px * 30f
            if (fx in 205f..262f) continue
            rect(fx, 138f, 3f, 74f, Color(0xFF0A0D16))
            if (px % 4 == 1) {
                val strobe = if (sin(t * 7f + px) > 0f) 0.9f else 0.15f
                rect(fx - 1f, 132f, 5f, 5f, C_Crimson, strobe)
                glow(fx + 1.5f, 134f, 16f, C_Crimson, 0.22f * strobe)
            }
        }
        drawLine(Color(0xFF161C28), Offset(-20f, 148f), Offset(204f, 148f), strokeWidth = 1.5f)
        drawLine(Color(0xFF161C28), Offset(264f, 148f), Offset(510f, 148f), strokeWidth = 1.5f)
        drawLine(Color(0xFF161C28), Offset(-20f, 168f), Offset(204f, 168f), strokeWidth = 1.2f)
        drawLine(Color(0xFF161C28), Offset(264f, 168f), Offset(510f, 168f), strokeWidth = 1.2f)
        // Smoke wall
        for (i in 0 until 16) {
            val sx = wrap(hash01(i, 511) * 580f + u * (6f + hash01(i, 512) * 8f) * (if (i % 2 == 0) 1f else -0.5f), 580f) - 50f
            val sy = 128f + hash01(i, 513) * 74f + sin(t * 0.7f + i) * 4f
            drawCircle(Color(0xFF221C2C), radius = 26f + hash01(i, 514) * 26f, center = Offset(sx, sy), alpha = 0.32f)
        }
        // Ground
        rect(-20f, 212f, 520f, 70f, Color(0xFF07080E))
        rect(-20f, 212f, 520f, 1.5f, Color(0xFF2A1620), 0.7f)
        for (i in 0 until 8) {
            val rx = 40f + i * 58f
            rect(rx, 218f + (i % 3) * 7f, 22f, 1.2f, if (i % 2 == 0) C_Crimson else C_Amber, 0.10f + 0.08f * sin(t * 4f + i))
        }
        // Wrecked vehicle
        rect(356f, 192f, 76f, 18f, Color(0xFF0B0E18))
        rect(372f, 180f, 40f, 14f, Color(0xFF0B0E18))
        rect(376f, 183f, 30f, 7f, Color(0xFF1B2A3C), 0.8f)
        drawCircle(Color(0xFF04060A), 8f, Offset(374f, 211f))
        drawCircle(Color(0xFF04060A), 8f, Offset(418f, 211f))
        rect(430f, 197f, 4f, 4f, C_Amber, if (sin(t * 8f) > 0f) 0.9f else 0.2f)
        // Barricade
        rect(36f, 190f, 70f, 22f, Color(0xFF0C1019))
        for (k in 0 until 4) rect(42f + k * 16f, 190f, 8f, 22f, C_Amber, 0.35f)
        rect(60f, 176f, 4f, 36f, Color(0xFF0C1019))
        rect(57f, 172f, 10f, 6f, C_Crimson, 0.5f + 0.5f * sin(t * 6f))
        // Emergency strobes
        val strobeA = 0.5f + 0.5f * sin(t * 6.4f)
        glow(58f, 44f, 60f, C_Crimson, 0.12f * strobeA)
        glow(420f, 38f, 50f, C_Amber, 0.09f * (1f - strobeA))

        val giant = ease(((u - 7.2f) / 1.4f).coerceIn(0f, 1f))

        // Eyes in the smoke
        for (i in NIGHTMARE_EYES.indices) {
            val e = NIGHTMARE_EYES[i]
            val appear = e[2]
            val kind = e[3]
            if (t < appear) continue
            if (u >= 4.2f && i == 0) continue
            if (giant > 0.2f && abs(e[0] - 128f) < 60f) continue
            val a = ((t - appear) / 0.35f).coerceIn(0f, 1f)
            val dx = -(t - appear) * 1.6f
            val bob = sin(t * 1.8f + i) * 1.6f
            val ex = e[0] + dx
            val ey = e[1] + bob
            val col = if (kind == 1f) C_Ember else C_AmberBright
            drawOval(Color(0xFF060810), topLeft = Offset(ex - 16f, ey - 10f), size = Size(32f, 22f), alpha = 0.65f * a)
            val blink = if (hash01(i, (t * 1.4f + i).toInt() + 5) > 0.86f) 0.15f else 1f
            glow(ex - 4f, ey, 6f, col, 0.32f * a * blink)
            glow(ex + 4f, ey, 6f, col, 0.32f * a * blink)
            rect(ex - 6f, ey - 1.5f, 4f, 3f, col, a * blink)
            rect(ex + 2f, ey - 1.5f, 4f, 3f, col, a * blink)
        }

        // Huge distant shape at the end - only hinted, never fully shown
        if (giant > 0.01f) {
            val gx = 128f
            val gy = 216f - sin(t * 0.9f) * 3f
            val body = Path().apply {
                moveTo(gx - 92f, gy)
                lineTo(gx - 84f, gy - 70f * giant)
                lineTo(gx - 62f, gy - 112f * giant)
                lineTo(gx - 30f, gy - 132f * giant)
                lineTo(gx - 16f, gy - 160f * giant)
                lineTo(gx + 12f, gy - 166f * giant)
                lineTo(gx + 34f, gy - 140f * giant)
                lineTo(gx + 74f, gy - 124f * giant)
                lineTo(gx + 96f, gy - 84f * giant)
                lineTo(gx + 100f, gy)
                close()
            }
            drawPath(body, Color(0xFF05070E), 0.88f * giant)
            drawLine(C_Cyan, Offset(gx + 74f, gy - 124f * giant), Offset(gx + 96f, gy - 84f * giant), strokeWidth = 1.6f, alpha = 0.25f * giant)
            val eg = 0.6f + 0.4f * sin(t * 2.2f)
            glow(gx - 8f, gy - 148f * giant, 12f, C_AmberBright, 0.30f * giant * eg)
            glow(gx + 14f, gy - 148f * giant, 12f, C_AmberBright, 0.30f * giant * eg)
            rect(gx - 12f, gy - 150f * giant, 8f * giant, 3f, C_AmberBright, giant * eg)
            rect(gx + 10f, gy - 150f * giant, 8f * giant, 3f, C_AmberBright, giant * eg)
        }

        // The brute emerges briefly from the smoke
        val bAlpha = ((u - 4.2f) / 0.6f).coerceIn(0f, 1f)
        if (bAlpha > 0.01f) {
            val rise = ease(((u - 4.2f) / 1.6f).coerceIn(0f, 1f))
            val bx = 300f + sin(t * 1.1f) * 2f
            val baseY = 214f
            val body = Color(0xFF07090F)
            withTransform({ translate(0f, (1f - rise) * 34f + sin(t * 2.4f) * 2f) }) {
                rect(bx - 30f, baseY - 44f, 20f, 46f, body, bAlpha)
                rect(bx + 12f, baseY - 44f, 20f, 46f, body, bAlpha)
                val armL = Path().apply {
                    moveTo(bx - 44f, baseY - 96f); lineTo(bx - 70f, baseY - 56f); lineTo(bx - 62f, baseY - 18f)
                    lineTo(bx - 48f, baseY - 20f); lineTo(bx - 52f, baseY - 56f); lineTo(bx - 32f, baseY - 84f); close()
                }
                val armR = Path().apply {
                    moveTo(bx + 44f, baseY - 96f); lineTo(bx + 70f, baseY - 56f); lineTo(bx + 62f, baseY - 18f)
                    lineTo(bx + 48f, baseY - 20f); lineTo(bx + 52f, baseY - 56f); lineTo(bx + 32f, baseY - 84f); close()
                }
                drawPath(armL, body, alpha = bAlpha)
                drawPath(armR, body, alpha = bAlpha)
                val torso = Path().apply {
                    moveTo(bx - 48f, baseY - 96f); lineTo(bx - 40f, baseY - 128f); lineTo(bx - 16f, baseY - 138f)
                    lineTo(bx + 16f, baseY - 138f); lineTo(bx + 40f, baseY - 128f); lineTo(bx + 48f, baseY - 96f)
                    lineTo(bx + 30f, baseY - 48f); lineTo(bx - 30f, baseY - 48f); close()
                }
                drawPath(torso, body, alpha = bAlpha)
                rect(bx - 16f, baseY - 156f, 32f, 22f, body, bAlpha)
                rect(bx - 22f, baseY - 150f, 6f, 10f, body, bAlpha)
                rect(bx + 16f, baseY - 150f, 6f, 10f, body, bAlpha)
                rect(bx - 34f, baseY - 128f, 22f, 5f, Color(0xFFA82F40), 0.8f * bAlpha)
                rect(bx - 24f, baseY - 104f, 40f, 4f, Color(0xFF8C2430), 0.8f * bAlpha)
                rect(bx - 66f, baseY - 52f, 6f, 16f, Color(0xFFA82F40), 0.7f * bAlpha)
                rect(bx + 60f, baseY - 52f, 6f, 16f, Color(0xFFA82F40), 0.7f * bAlpha)
                drawLine(C_Crimson, Offset(bx + 48f, baseY - 96f), Offset(bx + 40f, baseY - 128f), strokeWidth = 1.5f, alpha = 0.5f * bAlpha)
                val eg = 0.7f + 0.3f * sin(t * 5f)
                glow(bx - 7f, baseY - 144f, 10f, C_AmberBright, 0.4f * bAlpha * eg)
                glow(bx + 7f, baseY - 144f, 10f, C_AmberBright, 0.4f * bAlpha * eg)
                rect(bx - 12f, baseY - 146f, 8f, 4f, C_AmberBright, bAlpha * eg)
                rect(bx + 4f, baseY - 146f, 8f, 4f, C_AmberBright, bAlpha * eg)
                rect(bx - 10f, baseY - 145f, 3f, 2f, C_Ember, bAlpha)
                rect(bx + 6f, baseY - 145f, 3f, 2f, C_Ember, bAlpha)
                for (k in 0 until 3) {
                    rect(bx - 66f + k * 4f, baseY - 10f, 2f, 8f, body, bAlpha)
                    rect(bx + 52f + k * 4f, baseY - 10f, 2f, 8f, body, bAlpha)
                }
            }
            for (i in 0 until 9) {
                val sx = bx - 90f + hash01(i, 531) * 180f + sin(t * 0.9f + i) * 8f + (u - 4.2f) * 4f * (if (i % 2 == 0) 1f else -1f)
                val sy = baseY - 10f - hash01(i, 532) * 26f
                drawCircle(Color(0xFF1A1624), radius = 16f + hash01(i, 533) * 14f, center = Offset(sx, sy), alpha = 0.55f * bAlpha)
            }
        }

        // Retreating soldiers
        val shots = floatArrayOf(21.8f, 22.6f, 23.9f, 26.4f, 27.2f, 29.0f)
        for (i in 0 until 3) {
            if (i == 0 && u > 5.4f) {
                val fall = ((u - 5.4f) / 0.45f).coerceIn(0f, 1f)
                val sx = 330f - u * 22f - 2f
                withTransform({ rotate(78f * fall, pivot = Offset(sx, 212f)) }) {
                    drawSoldier(sx, 212f, t, i, crouch = false)
                }
                continue
            }
            val sx = if (i == 1) (330f - minOf(u, 1.4f) * 22f + 26f) else (330f - u * 22f + i * 26f)
            if (sx < -30f) continue
            drawSoldier(sx, 212f, t, i, crouch = i == 1 && u >= 1.4f)
            if (i == 1 && u >= 1.4f) {
                for (s in shots) {
                    val d = t - s
                    if (d >= 0f && d < 0.10f) {
                        val mx = sx + 11f
                        val my = 197f
                        glow(mx, my, 12f, C_Amber, 0.8f)
                        rect(mx - 1f, my - 5f, 2f, 10f, C_White, 0.95f)
                        rect(mx - 5f, my - 1f, 10f, 2f, C_AmberBright, 0.95f)
                    }
                    if (d >= 0f && d < 0.30f) {
                        val p = d / 0.30f
                        val tx = sx + 14f + p * 320f
                        drawLine(C_AmberBright, Offset(tx, 197f), Offset(tx + 16f, 197f - p * 2f), strokeWidth = 1.6f, alpha = (1f - p) * 0.8f)
                    }
                }
            }
        }
        // Low foreground smoke
        for (i in 0 until 10) {
            val sx = wrap(hash01(i, 541) * 560f + u * 22f, 560f) - 40f
            val sy = 188f + hash01(i, 542) * 50f + sin(t * 0.6f + i) * 5f
            drawCircle(Color(0xFF15111D), radius = 22f + hash01(i, 543) * 20f, center = Offset(sx, sy), alpha = 0.35f)
        }
        // Signal glitch during the last transmission
        if (u in 7.8f..9.8f) {
            val frame = (t * 24f).toInt()
            for (i in 0 until 4) {
                val gy = 40f + hash01(i, frame + 11) * 170f
                rect(-10f, gy, 500f, 1.5f + hash01(i, frame + 12) * 2f, C_Cyan, 0.10f + 0.10f * hash01(i, frame + 13))
            }
        }
        if (u < 0.5f) {
            val frame = (t * 24f).toInt()
            for (i in 0 until 6) {
                val gy = hash01(i, frame + 21) * 230f
                rect(-10f, gy, 500f, 1.5f, Color.White, 0.18f * (1f - u / 0.5f))
            }
        }
        drawRain(t, 44, 0.12f, 190f, -60f)
    }
}

// ---------------------------------------------------------------------------
// Scene 4 - Elias Voss (30 - 45s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawElias(t: Float, sprites: PixelSprites) {
    val u = (t - CinematicScript.NIGHTMARE_END).coerceIn(0f, 15f)
    when {
        u < 4.5f -> drawEliasGear(t, u)
        u < 9.5f -> drawEliasPortrait(t, u - 4.5f, sprites)
        else -> drawEliasHero(t, u - 9.5f, sprites)
    }
}

private fun DrawScope.drawEliasGear(t: Float, u: Float) {
    drawRect(
        brush = Brush.verticalGradient(0f to Color(0xFF03050A), 0.5f to Color(0xFF0A111C), 1f to Color(0xFF06080F), startY = 0f, endY = 270f),
        topLeft = Offset(-30f, -30f), size = Size(540f, 330f),
    )
    drawRect(brush = Brush.radialGradient(listOf(Color(0x5524F0FF), Color.Transparent), center = Offset(130f, 70f), radius = 170f), topLeft = Offset(0f, 0f), size = Size(LW, LH))
    drawRect(brush = Brush.radialGradient(listOf(Color(0x44FFB627), Color.Transparent), center = Offset(400f, 220f), radius = 150f), topLeft = Offset(0f, 0f), size = Size(LW, LH))
    for (i in 0 until 36) {
        val dx = wrap(hash01(i, 701) * 520f + t * 6f, 520f) - 20f
        val dy = wrap(hash01(i, 702) * 300f - t * 9f, 300f) - 15f
        rect(dx, dy, 1.4f, 1.4f, Color(0xFFBFD8EE), 0.18f + 0.14f * hash01(i, 703))
    }
    val p = ease(u / 4.5f)
    withTransform({
        val z = 1.05f + 0.06f * p
        scale(z, z, pivot = Offset(240f, 135f))
        translate(-12f + p * 22f, 8f - p * 14f)
    }) {
        rotate(-24f, pivot = Offset(240f, 135f)) {
            // Sling
            drawLine(Color(0xFF1B202C), Offset(62f, 146f), Offset(140f, 172f), strokeWidth = 3f)
            // Stock
            rect(58f, 124f, 26f, 26f, Color(0xFF9C6034))
            rect(84f, 128f, 66f, 16f, Color(0xFFD99B62))
            rect(84f, 138f, 66f, 5f, Color(0xFF9C6034))
            rect(52f, 122f, 8f, 30f, Color(0xFF475060))
            rect(66f, 119f, 36f, 7f, Color(0xFFB87B46))
            rect(84f, 128f, 4f, 16f, C_Amber)
            // Receiver
            rect(150f, 122f, 96f, 24f, Color(0xFF8A95A5))
            rect(150f, 122f, 96f, 4f, Color(0xFFC7D0DC))
            rect(150f, 140f, 96f, 6f, Color(0xFF475060))
            rect(178f, 128f, 26f, 8f, Color(0xFF1A1F2B))
            rect(204f, 118f, 14f, 6f, Color(0xFF475060))
            // Grip and trigger guard
            rect(164f, 146f, 14f, 24f, Color(0xFF2B3340))
            rect(182f, 148f, 16f, 4f, Color(0xFF475060))
            // Magazine
            rotate(10f, pivot = Offset(226f, 146f)) {
                rect(216f, 146f, 22f, 36f, Color(0xFF2B3340))
                rect(216f, 146f, 22f, 3f, Color(0xFF475060))
                rect(231f, 152f, 3f, 24f, Color(0xFFB9C4D2), 0.35f)
            }
            // Handguard
            rect(246f, 124f, 110f, 20f, Color(0xFF8A95A5))
            rect(246f, 124f, 110f, 3f, Color(0xFFC7D0DC))
            for (k in 0 until 5) rect(258f + k * 18f, 130f, 9f, 4f, Color(0xFF1A202C))
            rect(250f, 119f, 102f, 5f, Color(0xFF475060))
            for (k in 0 until 12) rect(254f + k * 8f, 117f, 4f, 2f, Color(0xFF2B3340))
            // Barrel and brake
            rect(356f, 128f, 70f, 8f, Color(0xFF8A95A5))
            rect(356f, 134f, 70f, 2f, Color(0xFF475060))
            rect(370f, 120f, 10f, 18f, Color(0xFF475060))
            rect(426f, 124f, 18f, 16f, Color(0xFF475060))
            for (k in 0 until 3) rect(430f + k * 5f, 127f, 2f, 10f, Color(0xFF141A24))
            // Scope
            rect(170f, 98f, 90f, 12f, Color(0xFF475060))
            rect(174f, 100f, 82f, 3f, Color(0xFF8A95A5))
            rect(160f, 95f, 14f, 18f, Color(0xFF2B3340))
            rect(162f, 97f, 10f, 14f, C_Cyan, 0.9f)
            rect(174f, 100f, 30f, 4f, Color(0xFF1A202C), 0.9f)
            rect(262f, 97f, 12f, 14f, Color(0xFF2B3340))
            rect(190f, 110f, 8f, 12f, Color(0xFF2B3340))
            rect(238f, 110f, 8f, 12f, Color(0xFF2B3340))
            // Arm, armour plate and glove
            val sleeve = Path().apply { moveTo(366f, 176f); lineTo(430f, 160f); lineTo(470f, 250f); lineTo(360f, 250f); close() }
            drawPath(sleeve, Color(0xFF285B8E))
            val sleeveShade = Path().apply { moveTo(390f, 172f); lineTo(420f, 166f); lineTo(452f, 250f); lineTo(410f, 250f); close() }
            drawPath(sleeveShade, Color(0xFF1B3C61))
            rect(300f, 178f, 70f, 34f, Color(0xFFD99B62))
            rect(300f, 202f, 70f, 10f, Color(0xFF9C6034))
            rect(306f, 182f, 8f, 8f, C_Amber)
            rect(330f, 182f, 8f, 8f, C_Amber)
            rect(160f, 146f, 16f, 32f, Color(0xFF475060))
            val fingers = Path().apply { moveTo(170f, 150f); lineTo(204f, 152f); lineTo(204f, 170f); lineTo(176f, 172f); close() }
            drawPath(fingers, Color(0xFF1A1F2B))
            rect(186f, 154f, 14f, 3f, Color(0xFF475060))
            rect(186f, 161f, 14f, 3f, Color(0xFF475060))
            rect(332f, 196f, 9f, 9f, Color(0xFF8A95A5))
            rect(344f, 201f, 9f, 9f, Color(0xFF8A95A5))
            rect(344f, 188f, 9f, 9f, Color(0xFF8A95A5))
            // Travelling glint along the barrel
            val gx = 70f + wrap(u * 130f, 360f)
            rect(gx, 126f, 22f, 2f, C_White, 0.55f)
            // Loose brass cartridge
            rect(118f, 100f, 14f, 6f, C_Amber)
            rect(132f, 101f, 6f, 4f, Color(0xFF9C6034))
        }
    }
}

private fun DrawScope.drawEliasPortrait(t: Float, v: Float, sprites: PixelSprites) {
    drawRect(
        brush = Brush.verticalGradient(0f to Color(0xFF03050B), 0.55f to Color(0xFF0A1320), 1f to Color(0xFF05070D), startY = 0f, endY = 270f),
        topLeft = Offset(-30f, -30f), size = Size(540f, 330f),
    )
    drawRect(brush = Brush.radialGradient(listOf(Color(0x5524F0FF), Color(0x2212A8C8), Color.Transparent), center = Offset(170f, 96f), radius = 190f), topLeft = Offset(0f, 0f), size = Size(LW, LH))
    drawRect(brush = Brush.radialGradient(listOf(Color(0x44FFB627), Color.Transparent), center = Offset(360f, 210f), radius = 150f), topLeft = Offset(0f, 0f), size = Size(LW, LH))
    for (i in 0 until 30) {
        val dx = wrap(hash01(i, 711) * 520f + t * 4f, 520f) - 20f
        val dy = wrap(hash01(i, 712) * 280f - t * 6f, 280f) - 5f
        rect(dx, dy, 1.2f, 1.2f, Color(0xFFBFD8EE), 0.16f)
    }
    val zoom = 1.02f + 0.11f * ease(v / 5f)
    val pan = -8f + 16f * ease(v / 5f)
    withTransform({
        scale(zoom, zoom, pivot = Offset(240f, 135f))
        translate(pan, 0f)
    }) {
        val pScale = 4.6f
        val px = 240f - 18f * pScale
        val py = 33f
        glow(px + 18f * pScale, py + 16f * pScale, 86f, C_Cyan, 0.16f + 0.04f * sin(t * 2f))
        drawImage(
            image = sprites.eliasPortrait,
            dstOffset = IntOffset(px.toInt(), py.toInt()),
            dstSize = IntSize((36f * pScale).toInt(), (40f * pScale).toInt()),
            filterQuality = FilterQuality.None,
        )
        val vx = px + 12f * pScale
        val vy = py + 13f * pScale
        val vw = 12f * pScale
        val vh = 5f * pScale
        val sweep = vx + wrap(v * 60f, vw + 14f) - 14f
        val clipped = sweep.coerceIn(vx, vx + vw - 6f)
        rect(clipped, vy + 4f, 6f, vh - 8f, C_White, 0.5f)
        val flick = if (hash01((t * 12f).toInt(), 88) > 0.86f) 0.18f else 1f
        glow(vx + vw / 2f, vy + vh / 2f, 26f, C_Cyan, 0.22f * flick)
        drawLine(C_Cyan, Offset(px + 4f * pScale, py + 12f * pScale), Offset(px + 6f * pScale, py + 24f * pScale), strokeWidth = 2f, alpha = 0.16f)
    }
}

private fun DrawScope.drawEliasHero(t: Float, w: Float, sprites: PixelSprites) {
    val zoom = 1f + 0.08f * ease(w / 5.5f)
    val litP = ((w - 2.3f) / 0.35f).coerceIn(0f, 1f)
    drawRect(
        brush = Brush.verticalGradient(0f to Color(0xFF03060D), 0.5f to Color(0xFF0B1626), 0.78f to Color(0xFF1A2A3C), 1f to Color(0xFF06080F), startY = 0f, endY = 270f),
        topLeft = Offset(-30f, -30f), size = Size(540f, 330f),
    )
    withTransform({
        scale(zoom, zoom, pivot = Offset(240f, 140f))
        translate(14f - 16f * ease(w / 5.5f), 0f)
    }) {
        for (b in FAR_TOWERS) {
            val x = b[0] * 0.9f - 40f
            if (x > -30f && x < 520f) rect(x, 196f - b[2] * 0.9f, b[1], b[2] * 0.9f + 20f, Color(0xFF070B13))
        }
        drawRift(342f, 100f, t, 0.9f)
        rect(-60f, 214f, 620f, 80f, Color(0xFF04060B))
        rect(-60f, 214f, 620f, 1.6f, Color(0xFF22344C), 0.8f)
        glow(205f, 150f, 74f, C_Cyan, 0.22f + 0.10f * litP)
        if (litP > 0.01f) glow(205f, 160f, 150f, C_Cyan, 0.14f * litP * (1f - 0.4f * ease(((w - 2.7f) / 2.8f).coerceIn(0f, 1f))))
        val s = 4.6f
        val sw = (16f * s).toInt()
        val sh = (17f * s).toInt()
        val dx = 168f
        val dy = 214f - 17f * s
        drawImage(
            image = sprites.playerIdle,
            dstOffset = IntOffset((dx + 2.4f).toInt(), (dy - 1.6f).toInt()),
            dstSize = IntSize(sw, sh),
            alpha = 0.55f,
            colorFilter = ColorFilter.tint(C_Cyan, BlendMode.SrcIn),
            filterQuality = FilterQuality.None,
        )
        if (litP < 0.99f) {
            drawImage(
                image = sprites.playerIdle,
                dstOffset = IntOffset(dx.toInt(), dy.toInt()),
                dstSize = IntSize(sw, sh),
                alpha = 1f - litP,
                colorFilter = ColorFilter.tint(Color(0xFF03050A), BlendMode.SrcIn),
                filterQuality = FilterQuality.None,
            )
        }
        if (litP > 0.01f) {
            drawImage(
                image = sprites.playerIdle,
                dstOffset = IntOffset(dx.toInt(), dy.toInt()),
                dstSize = IntSize(sw, sh),
                alpha = litP,
                filterQuality = FilterQuality.None,
            )
            val gx = dx + 4.7f * s + wrap(w * 40f, 2.4f * s)
            rect(gx, dy + 3.4f * s, 1.2f * s, 1.0f * s, C_White, 0.55f * litP)
        }
        for (i in 0 until 8) {
            val sx = wrap(hash01(i, 721) * 520f + w * 14f, 520f) - 20f
            val sy = 208f + hash01(i, 722) * 26f
            drawCircle(Color(0xFF0C1320), radius = 16f + hash01(i, 723) * 12f, center = Offset(sx, sy), alpha = 0.5f)
        }
        drawRain(t, 84, 0.22f, 220f, -80f)
    }
}

// ---------------------------------------------------------------------------
// Scene 5 - The Last Signal (45 - 66s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawSignal(t: Float, sprites: PixelSprites) {
    val u = (t - CinematicScript.ELIAS_END).coerceIn(0f, 21f)
    val zoomBase = 1f + 0.04f * ease((u / 21f).coerceIn(0f, 1f))
    val focus = ease(((u - 18.0f) / 3.0f).coerceIn(0f, 1f))
    val zoom = zoomBase * (1f + 0.30f * focus)
    withTransform({
        scale(zoom, zoom, pivot = Offset(240f + 120f * focus, 140f))
    }) {
        drawRect(
            brush = Brush.verticalGradient(0f to Color(0xFF04070D), 0.6f to Color(0xFF0A111C), 1f to Color(0xFF070A12), startY = 0f, endY = 270f),
            topLeft = Offset(-50f, -50f), size = Size(580f, 370f),
        )
        for (i in 0 until 6) {
            val px = -20f + i * 92f
            drawLine(Color(0xFF0E1724), Offset(px, 0f), Offset(px, 200f), strokeWidth = 1.5f)
        }
        // Window strip with the rainy city and the rift
        rect(18f, 18f, 252f, 58f, Color(0xFF04070E))
        rect(20f, 20f, 248f, 54f, Color(0xFF0A1422))
        glow(214f, 44f, 34f, C_Violet, 0.24f)
        glow(214f, 44f, 16f, C_Cyan, 0.32f)
        for (i in 0 until 10) {
            val bx = 22f + i * 25f + hash01(i, 601) * 8f
            val bh = 10f + hash01(i, 602) * 22f
            rect(bx, 74f - bh, 18f, bh, Color(0xFF05090F))
            if (i % 3 == 0) rect(bx + 4f, 74f - bh - 3f, 1.5f, 3f, C_Crimson, if (sin(t * 3f + i) > 0f) 0.9f else 0.2f)
        }
        for (i in 0 until 16) {
            val rx = 20f + wrap(hash01(i, 611) * 248f - t * 26f, 248f)
            val ry = 20f + wrap(hash01(i, 612) * 54f + t * 60f, 54f)
            drawLine(Color(0xFFA8D4F2), Offset(rx, ry), Offset(rx - 1.5f, ry + 6f), strokeWidth = 0.8f, alpha = 0.35f)
        }
        drawRect(color = Color(0xFF1C2838), topLeft = Offset(18f, 18f), size = Size(252f, 58f), style = Stroke(width = 2f))
        // Emergency beacon
        val beacon = 0.5f + 0.5f * sin(t * 2.6f)
        glow(438f, 36f, 34f, C_Crimson, 0.16f + 0.12f * beacon)
        rect(432f, 30f, 12f, 6f, C_Crimson, 0.5f + 0.5f * beacon)
        // Console desk
        rect(36f, 190f, 268f, 44f, Color(0xFF0D1520))
        rect(36f, 188f, 268f, 3f, Color(0xFF22344A))
        for (i in 0 until 9) {
            val kx = 50f + i * 27f
            rect(kx, 198f, 14f, 7f, Color(0xFF172233))
            val on = sin(t * 2f + i * 1.3f) > 0.3f
            rect(
                kx + 4f, 200f, 3f, 3f,
                if (i % 3 == 0) C_Crimson else if (i % 3 == 1) C_Amber else C_Cyan,
                if (on) 0.9f else 0.15f,
            )
        }
        // Screen
        rect(52f, 68f, 240f, 118f, Color(0xFF16202E))
        rect(58f, 74f, 228f, 104f, Color(0xFF040A11))
        drawRect(color = C_Cyan.copy(alpha = 0.45f), topLeft = Offset(58f, 74f), size = Size(228f, 104f), style = Stroke(width = 1.2f))
        for (i in 1 until 6) drawLine(C_Cyan, Offset(58f + i * 38f, 74f), Offset(58f + i * 38f, 178f), strokeWidth = 0.8f, alpha = 0.08f)
        for (i in 1 until 4) drawLine(C_Cyan, Offset(58f, 74f + i * 26f), Offset(286f, 74f + i * 26f), strokeWidth = 0.8f, alpha = 0.08f)
        val spike = when {
            t in 53.6f..56.9f -> 1f
            t > 63.2f -> 0.85f
            t in 60.5f..63.4f -> 0.55f
            else -> 0.25f
        }
        val frame = (t * 18f).toInt()
        val centerY = 128f
        for (i in 0 until 72) {
            val x = 64f + i * 3.02f
            val n1 = sin(i * 0.34f + t * 7.5f) * 0.5f + sin(i * 0.83f - t * 11f) * 0.5f
            val n2 = hash01(i, frame) - 0.5f
            val h = 2.5f + (abs(n1) * 0.7f + abs(n2) * 0.6f) * 34f * spike
            rect(x, centerY - h, 2f, h * 2f, if (h > 20f) C_Amber else C_Cyan, 0.80f * (0.65f + 0.35f * hash01(i, frame + 9)))
        }
        for (i in 0 until 5) rect(64f, 80f + i * 8f, 8f, 3f, if (i == 0) C_Crimson else C_Cyan, 0.5f + 0.4f * sin(t * 5f + i))
        rect(58f, 76f + wrap(u * 26f, 98f), 228f, 1.4f, C_Cyan, 0.15f)
        if (spike > 0.7f) {
            for (i in 0 until 14) {
                val sx = 60f + hash01(i, frame + 31) * 224f
                val sy = 76f + hash01(i, frame + 32) * 100f
                rect(sx, sy, 1.6f, 1.6f, Color.White, 0.55f)
            }
        }
        glow(230f, 150f, 130f, C_Cyan, 0.10f + 0.05f * spike)

        // Elias at the console
        val pScale = 3.1f
        val px = 332f
        val py = 96f
        glow(px + 56f, py + 66f, 86f, C_Cyan, 0.14f)
        drawImage(
            image = sprites.eliasPortrait,
            dstOffset = IntOffset(px.toInt(), py.toInt()),
            dstSize = IntSize((36f * pScale).toInt(), (40f * pScale).toInt()),
            filterQuality = FilterQuality.None,
        )
        val visorX = px + 12f * pScale
        val visorY = py + 13f * pScale
        val visorW = 12f * pScale
        val visorH = 5f * pScale
        val flicker = if (t in 56.8f..57.5f) (if (hash01((t * 30f).toInt(), 77) > 0.45f) 0.15f else 1f) else 1f
        val resolve = ease(((t - CinematicScript.DEPLOY_LINE_START) / 0.5f).coerceIn(0f, 1f))
        glow(visorX + visorW / 2f, visorY + visorH / 2f, 22f + 10f * resolve, C_Cyan, (0.20f + 0.28f * resolve) * flicker)
        val sweepX = visorX + wrap(u * 34f, visorW)
        rect(sweepX, visorY, 2.4f, visorH, C_White, 0.55f * flicker)
        if (resolve > 0.01f) {
            glow(visorX + visorW / 2f, visorY + visorH / 2f, 120f * resolve, C_Cyan, 0.16f * resolve)
            glow(px + 56f, py + 68f, 150f, C_Cyan, 0.14f * resolve)
        }
        // Glitch bands while the signal is unstable
        if (t in CinematicScript.SIGNAL_PAUSE_START..CinematicScript.SIGNAL_PAUSE_END || t in 53.8f..54.3f) {
            val gf = (t * 24f).toInt()
            for (i in 0 until 5) {
                val gy = hash01(i, gf + 41) * 230f
                rect(-20f, gy, 520f, 2f + hash01(i, gf + 42) * 2.4f, C_Cyan, 0.10f + 0.14f * hash01(i, gf + 43))
            }
        }
        for (i in 0 until 22) {
            val dx = wrap(hash01(i, 621) * 520f + t * 5f, 520f) - 20f
            val dy = wrap(hash01(i, 622) * 240f - t * 3f, 240f)
            rect(dx, dy, 1.2f, 1.2f, Color(0xFF9FC7E8), 0.15f)
        }
    }
}

// ---------------------------------------------------------------------------
// Scene 6 - The Title (66 - 73s)
// ---------------------------------------------------------------------------

private fun DrawScope.drawTitle(t: Float) {
    val u = (t - CinematicScript.SIGNAL_END).coerceIn(0f, 7f)
    drawRect(Color(0xFF020306), topLeft = Offset(-20f, -20f), size = Size(520f, 310f))
    if (u < 0.3f) rect(-20f, -20f, 520f, 310f, Color(0xFFBFEFFF), ((0.3f - u) / 0.3f) * 0.55f)
    drawRect(
        brush = Brush.radialGradient(listOf(Color(0x5524F0FF), Color(0x33B35CFF), Color.Transparent), center = Offset(240f, 130f), radius = 210f),
        topLeft = Offset(0f, 0f), size = Size(LW, LH), alpha = 0.9f,
    )
    drawRift(240f, 130f, t, 0.5f)
    for (i in 0 until 12) {
        val a = (i / 12f) * 6.2832f + t * 0.08f
        val len = 120f + 40f * hash01(i, 801)
        drawLine(
            C_Cyan,
            Offset(240f + cos(a) * 26f, 130f + sin(a) * 22f),
            Offset(240f + cos(a) * len, 130f + sin(a) * len * 0.62f),
            strokeWidth = 1.2f,
            alpha = 0.06f * (0.5f + 0.5f * sin(t * 2f + i)),
        )
    }
    val streak = ease(((u - 0.3f) / 0.7f).coerceIn(0f, 1f))
    if (streak > 0.01f) {
        val sw = 460f * streak
        rect(240f - sw / 2f, 129f, sw, 1.4f, C_Cyan, 0.35f * (1f - 0.5f * ease(((u - 1f) / 2f).coerceIn(0f, 1f))))
    }
    for (b in FAR_TOWERS) {
        val x = b[0] * 0.95f - 30f
        if (x > -30f && x < 520f) rect(x, 246f - b[2] * 0.35f, b[1], b[2] * 0.35f + 30f, Color(0xFF05070D))
    }
    for (i in 0 until 34) {
        val ex = wrap(hash01(i, 811) * 520f + sin(t * 0.8f + i) * 12f, 520f) - 20f
        val ey = wrap(hash01(i, 812) * 260f - u * (10f + hash01(i, 813) * 14f), 270f)
        rect(ex, ey, 1.3f, 1.3f, if (i % 2 == 0) C_Cyan else C_Violet, 0.35f + 0.3f * hash01(i, 814))
    }
}
