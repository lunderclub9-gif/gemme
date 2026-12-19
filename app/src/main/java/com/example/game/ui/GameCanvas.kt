package com.example.game.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.Enemy
import com.example.game.EnemyType
import com.example.game.EscortUnit
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.PickupType
import com.example.game.PixelSprites
import com.example.game.PlayerAnimState
import com.example.game.PropType
import com.example.game.StageMotif
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DesertGameCanvas(
    engine: GameEngine,
    frameVersion: Long,
    modifier: Modifier = Modifier,
) {
    val sprites = remember { PixelSprites() }
    val context = LocalContext.current
    val pixelTypeface = remember {
        ResourcesCompat.getFont(context, R.font.press_start_2p) ?: Typeface.MONOSPACE
    }
    val textPaint = remember {
        Paint().apply {
            isAntiAlias = false
            textAlign = Paint.Align.CENTER
            textSize = 20f
            typeface = pixelTypeface
        }
    }
    val shadowPaint = remember {
        Paint().apply {
            isAntiAlias = false
            textAlign = Paint.Align.CENTER
            textSize = 20f
            typeface = pixelTypeface
            color = android.graphics.Color.BLACK
        }
    }
    val dustSeeds = remember {
        val rng = Random(99)
        List(if (engine.highQuality) 26 else 12) { Triple(rng.nextFloat(), rng.nextFloat(), 0.4f + rng.nextFloat() * 0.8f) }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "Rift Runner active game canvas" }
    ) {
        // Touch frameVersion so Canvas recomposes cleanly every simulation frame
        val _tick = frameVersion
        if (_tick < 0L) return@Canvas

        // Fit/fill virtual 1280x720 coordinate space cleanly across any landscape screen ratio
        val scaleX = size.width / GameConstants.WORLD_WIDTH
        val scaleY = size.height / GameConstants.WORLD_HEIGHT
        val worldScale = maxOf(scaleX, scaleY)
        val drawW = GameConstants.WORLD_WIDTH * worldScale
        val drawH = GameConstants.WORLD_HEIGHT * worldScale
        val offsetX = (size.width - drawW) / 2f
        val offsetY = (size.height - drawH) / 2f

        val shakeX = if (engine.shakeTimer > 0f && engine.screenShakeEnabled) {
            sin(engine.worldTime * 87f) * engine.shakeIntensity * (engine.shakeTimer / 0.22f).coerceAtMost(1f)
        } else 0f
        val shakeY = if (engine.shakeTimer > 0f && engine.screenShakeEnabled) {
            cos(engine.worldTime * 113f) * engine.shakeIntensity * (engine.shakeTimer / 0.22f).coerceAtMost(1f)
        } else 0f

        withTransform({
            translate(left = offsetX + shakeX * worldScale, top = offsetY + shakeY * worldScale)
            scale(scaleX = worldScale, scaleY = worldScale, pivot = Offset.Zero)
        }) {
            val camX = engine.cameraX
            val palette = engine.palette

            // 1. Themed sky, parallax skyline and atmosphere
            drawStageSky(engine, camX)
            drawParallaxMotif(palette.motif, palette.far, palette.mid, palette.highlight, palette.accent, camX)
            drawAmbientDust(dustSeeds, engine.worldTime, camX, palette.accent, palette.highlight)

            // 2. World props (behind actors)
            drawWorldProps(engine, sprites, camX)

            // 3. Ground
            drawGround(sprites.groundTile, camX, palette.groundTop, palette.groundBody)

            // 4. Extraction beacon / rift portal (campaign only)
            if (engine.mode == com.example.game.GameMode.CAMPAIGN) {
                drawRiftPortal(engine.extractionX - camX, GameConstants.GROUND_Y, engine.worldTime, palette.accent)
            }

            // 5. Escort convoy (escort chapters)
            engine.escort?.let { drawEscort(it, sprites, camX, engine.worldTime) }

            // 6. Pickups
            drawPickups(engine, sprites, camX)

            // 7. Enemies
            drawEnemies(engine, sprites, camX)

            // 8. Echo ghost (ECHO SHIFT)
            drawEchoGhost(engine, sprites, camX)

            // 9. Player
            drawPlayer(engine, sprites, camX)

            // 9. Projectiles
            drawBullets(engine, camX)
            drawEnemyProjectiles(engine, camX)

            // 10. Particles and floating text
            drawParticles(engine, camX)
            drawFloatingTexts(engine, camX, textPaint, shadowPaint)

            // 10b. Cinematic atmosphere: fog, light rays, vignette, foreground motes
            drawAtmosphere(engine, camX)

            // 11. Screen flash overlay
            if (engine.screenFlashTimer > 0f) {
                val alpha = (engine.screenFlashTimer / 0.2f).coerceIn(0f, 0.5f)
                drawRect(
                    color = Color(engine.screenFlashColorArgb).copy(alpha = alpha),
                    topLeft = Offset.Zero,
                    size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                )
            }

            // 12. ECHO SHIFT world tint and scanlines
            if (engine.echoActive) {
                val pulse = 0.08f + 0.04f * sin(engine.worldTime * 12f)
                drawRect(
                    color = Color(0xFF24F0FF).copy(alpha = pulse),
                    topLeft = Offset.Zero,
                    size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                )
                var lineY = 0f
                while (lineY < GameConstants.WORLD_HEIGHT) {
                    drawRect(
                        color = Color(0xFFB8FFFF).copy(alpha = 0.05f),
                        topLeft = Offset(0f, lineY),
                        size = Size(GameConstants.WORLD_WIDTH, 2f),
                    )
                    lineY += 48f
                }
            }
        }
    }
}

private fun DrawScope.drawStageSky(engine: GameEngine, camX: Float) {
    val p = engine.palette
    val skyH = GameConstants.GROUND_Y + 40f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(p.skyTop), Color(p.skyMid), Color(p.skyBottom)),
            startY = 0f,
            endY = skyH,
        ),
        topLeft = Offset.Zero,
        size = Size(GameConstants.WORLD_WIDTH, skyH),
    )
    // Horizon accent glow
    val glowX = 980f - (camX * 0.05f) % GameConstants.WORLD_WIDTH
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(p.accent).copy(alpha = 0.30f), Color(p.highlight).copy(alpha = 0.12f), Color.Transparent),
            center = Offset(glowX, GameConstants.GROUND_Y - 150f),
            radius = 280f,
        ),
        radius = 280f,
        center = Offset(glowX, GameConstants.GROUND_Y - 150f),
    )
}

private fun DrawScope.drawParallaxMotif(
    motif: StageMotif,
    far: Long,
    mid: Long,
    highlight: Long,
    accent: Long,
    camX: Float,
) {
    val farColor = Color(far)
    val midColor = Color(mid)
    val hiColor = Color(highlight)
    val accColor = Color(accent)
    val groundY = GameConstants.GROUND_Y
    when (motif) {
        StageMotif.CITY, StageMotif.RUINS, StageMotif.INDUSTRIAL -> {
            val span = 760f
            val shift = -((camX * 0.22f) % span)
            var x = shift - span
            var i = 0
            while (x < GameConstants.WORLD_WIDTH + span) {
                val idx = ((x + span).toInt() / span.toInt())
                val tall = 150f + ((idx * 53) % 150)
                val wide = 70f + ((idx * 37) % 60)
                drawRect(farColor, Offset(x + 20f, groundY - tall), Size(wide, tall + 30f))
                drawRect(midColor, Offset(x + 260f, groundY - 110f - ((idx * 29) % 70)), Size(120f, 160f))
                drawRect(hiColor.copy(alpha = 0.55f), Offset(x + 260f, groundY - 110f - ((idx * 29) % 70)), Size(120f, 6f))
                if (motif == StageMotif.INDUSTRIAL && i % 2 == 0) {
                    drawRect(farColor, Offset(x + 500f, groundY - 220f), Size(14f, 250f))
                    drawRect(farColor, Offset(x + 460f, groundY - 220f), Size(100f, 12f))
                }
                if (motif == StageMotif.CITY) {
                    // Lit windows
                    for (wy in 0 until 3) {
                        for (wx in 0 until 3) {
                            if ((idx + wx + wy) % 3 == 0) {
                                drawRect(
                                    color = if ((wx + idx) % 2 == 0) accColor.copy(alpha = 0.55f) else Color(0xFFFFB627).copy(alpha = 0.45f),
                                    topLeft = Offset(x + 34f + wx * 18f, groundY - tall + 20f + wy * 30f),
                                    size = Size(8f, 12f),
                                )
                            }
                        }
                    }
                }
                x += span
                i++
            }
        }
        StageMotif.LAB -> {
            val span = 680f
            val shift = -((camX * 0.22f) % span)
            var x = shift - span
            var i = 0
            while (x < GameConstants.WORLD_WIDTH + span) {
                drawRect(farColor, Offset(x + 40f, groundY - 190f), Size(90f, 190f))
                drawRect(midColor, Offset(x + 52f, groundY - 206f), Size(66f, 18f))
                drawRect(hiColor.copy(alpha = 0.6f), Offset(x + 60f, groundY - 150f), Size(50f, 8f))
                drawRect(accColor.copy(alpha = 0.5f), Offset(x + 70f, groundY - 186f), Size(30f, 5f))
                // pipes
                drawRect(farColor, Offset(x + 200f, groundY - 70f), Size(260f, 18f))
                drawRect(midColor, Offset(x + 430f, groundY - 250f), Size(130f, 250f))
                drawRect(hiColor.copy(alpha = 0.5f), Offset(x + 430f, groundY - 250f), Size(130f, 8f))
                if (i % 2 == 0) {
                    drawRect(accColor.copy(alpha = 0.35f), Offset(x + 450f, groundY - 200f), Size(90f, 10f))
                }
                x += span
                i++
            }
        }
        StageMotif.FROZEN -> {
            val span = 700f
            val shift = -((camX * 0.20f) % span)
            var x = shift - span
            while (x < GameConstants.WORLD_WIDTH + span) {
                // Stepped snow peaks
                drawRect(farColor, Offset(x + 20f, groundY - 180f), Size(220f, 180f))
                drawRect(farColor, Offset(x + 70f, groundY - 250f), Size(120f, 70f))
                drawRect(farColor, Offset(x + 110f, groundY - 300f), Size(44f, 50f))
                drawRect(hiColor.copy(alpha = 0.7f), Offset(x + 110f, groundY - 300f), Size(44f, 12f))
                drawRect(midColor, Offset(x + 380f, groundY - 150f), Size(170f, 150f))
                drawRect(midColor, Offset(x + 420f, groundY - 205f), Size(90f, 55f))
                // Antenna mast
                drawRect(midColor, Offset(x + 600f, groundY - 330f), Size(8f, 330f))
                drawRect(accColor.copy(alpha = 0.7f), Offset(x + 594f, groundY - 336f), Size(20f, 8f))
                x += span
            }
        }
        StageMotif.RIFT -> {
            val span = 720f
            val shift = -((camX * 0.20f) % span)
            var x = shift - span
            while (x < GameConstants.WORLD_WIDTH + span) {
                drawRect(farColor, Offset(x + 40f, groundY - 210f), Size(80f, 210f))
                drawRect(farColor, Offset(x + 60f, groundY - 260f), Size(36f, 50f))
                drawRect(hiColor.copy(alpha = 0.5f), Offset(x + 60f, groundY - 260f), Size(36f, 8f))
                drawRect(midColor, Offset(x + 300f, groundY - 140f), Size(190f, 140f))
                drawRect(midColor, Offset(x + 350f, groundY - 180f), Size(90f, 40f))
                drawRect(accColor.copy(alpha = 0.45f), Offset(x + 520f, groundY - 290f), Size(18f, 18f))
                drawRect(accColor.copy(alpha = 0.35f), Offset(x + 560f, groundY - 230f), Size(12f, 12f))
                x += span
            }
        }
    }
}

private fun DrawScope.drawAmbientDust(
    seeds: List<Triple<Float, Float, Float>>,
    time: Float,
    camX: Float,
    accent: Long,
    highlight: Long,
) {
    seeds.forEach { (sx, sy, speed) ->
        val px = ((sx * GameConstants.WORLD_WIDTH - time * 55f * speed - camX * 0.45f) % GameConstants.WORLD_WIDTH + GameConstants.WORLD_WIDTH) % GameConstants.WORLD_WIDTH
        val py = 120f + sy * (GameConstants.GROUND_Y - 140f) + sin(time * 2f + sx * 10f) * 12f
        val sizePx = if (speed > 0.9f) 4f else 2.5f
        drawRect(
            color = if (sy < 0.35f) Color(accent).copy(alpha = 0.38f) else Color(highlight).copy(alpha = 0.42f),
            topLeft = Offset(px, py),
            size = Size(sizePx, sizePx),
        )
    }
}

private fun DrawScope.drawWorldProps(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    for (prop in engine.worldProps) {
        val sx = prop.x - camX
        if (sx < -160f || sx > GameConstants.WORLD_WIDTH + 160f) continue
        val img = when (prop.type) {
            PropType.CACTUS -> sprites.cactus
            PropType.RUIN_PILLAR -> sprites.ruinPillar
            PropType.WARN_SIGN -> sprites.warnSign
            PropType.SCRAP_CRATE -> sprites.scrapCrate
            PropType.LAMP_POST -> sprites.lampPost
            PropType.BARRICADE -> sprites.barricade
            PropType.CONSOLE -> sprites.consoleProp
            PropType.ICE_SPIRE -> sprites.iceSpire
            PropType.RIFT_CRYSTAL -> sprites.riftCrystal
            PropType.WRECK -> sprites.wreck
        }
        val propAlpha = when (prop.type) {
            PropType.LAMP_POST -> 0.72f + 0.28f * (0.5f + 0.5f * sin(engine.worldTime * 9f + prop.x * 0.07f))
            PropType.RIFT_CRYSTAL -> 0.75f + 0.25f * (0.5f + 0.5f * sin(engine.worldTime * 4f + prop.x * 0.1f))
            PropType.CONSOLE -> 0.85f + 0.15f * (0.5f + 0.5f * sin(engine.worldTime * 2.5f + prop.x * 0.05f))
            else -> 1f
        }
        val baseH = when (prop.type) {
            PropType.RUIN_PILLAR -> 132f
            PropType.CACTUS -> 86f
            PropType.WARN_SIGN -> 78f
            PropType.SCRAP_CRATE -> 52f
            PropType.LAMP_POST -> 150f
            PropType.BARRICADE -> 54f
            PropType.CONSOLE -> 88f
            PropType.ICE_SPIRE -> 130f
            PropType.RIFT_CRYSTAL -> 118f
            PropType.WRECK -> 74f
        } * prop.scale
        val aspect = img.width.toFloat() / img.height.toFloat()
        val w = baseH * aspect
        drawImage(
            image = img,
            dstOffset = IntOffset(sx.toInt(), (GameConstants.GROUND_Y - baseH).toInt()),
            dstSize = IntSize(w.toInt(), baseH.toInt()),
            alpha = propAlpha,
            filterQuality = FilterQuality.None,
        )
    }
}

private fun DrawScope.drawGround(groundTile: ImageBitmap, camX: Float, topColor: Long, bodyColor: Long) {
    val tileW = 128
    val tileH = (GameConstants.WORLD_HEIGHT - GameConstants.GROUND_Y).toInt() + 8
    val startTile = floor(camX / tileW).toInt() - 1
    val count = ceil(GameConstants.WORLD_WIDTH / tileW).toInt() + 3
    for (i in startTile until startTile + count) {
        val sx = (i * tileW - camX).toInt()
        drawImage(
            image = groundTile,
            dstOffset = IntOffset(sx, GameConstants.GROUND_Y.toInt()),
            dstSize = IntSize(tileW + 1, tileH),
            filterQuality = FilterQuality.None,
        )
    }
    // Stage tint so every environment keeps the same ground read while changing colour.
    drawRect(
        color = Color(bodyColor).copy(alpha = 0.52f),
        topLeft = Offset(0f, GameConstants.GROUND_Y + 4f),
        size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT - GameConstants.GROUND_Y),
    )
    drawRect(
        color = Color(topColor),
        topLeft = Offset(0f, GameConstants.GROUND_Y),
        size = Size(GameConstants.WORLD_WIDTH, 4f),
    )
}

private fun DrawScope.drawRiftPortal(screenX: Float, groundY: Float, time: Float, accent: Long) {
    if (screenX < -220f || screenX > GameConstants.WORLD_WIDTH + 220f) return
    val centerX = screenX + 46f
    val centerY = groundY - 125f
    val pulse = 0.9f + sin(time * 6f) * 0.12f
    val accentColor = Color(accent)

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(accentColor.copy(alpha = 0.72f), Color(0x440088FF), Color.Transparent),
            center = Offset(centerX, centerY),
            radius = 155f * pulse,
        ),
        topLeft = Offset(centerX - 155f * pulse, centerY - 155f * pulse),
        size = Size(310f * pulse, 310f * pulse),
    )
    drawRect(Color(0xFF3A243B), Offset(screenX - 14f, groundY - 236f), Size(22f, 236f))
    drawRect(Color(0xFF3A243B), Offset(screenX + 84f, groundY - 236f), Size(22f, 236f))
    drawRect(Color(0xFF563452), Offset(screenX - 24f, groundY - 256f), Size(140f, 26f))
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), accentColor, Color(0xFF3A00A8)),
            center = Offset(centerX, centerY),
            radius = 96f,
        ),
        topLeft = Offset(screenX + 8f, groundY - 224f),
        size = Size(76f, 214f),
    )
    drawOval(
        color = Color(0xCCFFFFFF),
        topLeft = Offset(screenX + 20f, groundY - 208f + sin(time * 5f) * 6f),
        size = Size(52f, 182f),
        style = Stroke(width = 4f),
    )
}

private fun DrawScope.drawEscort(e: EscortUnit, sprites: PixelSprites, camX: Float, time: Float) {
    val sx = e.x - camX
    if (sx < -180f || sx > GameConstants.WORLD_WIDTH + 180f) return
    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.4f),
        topLeft = Offset(sx + 6f, GameConstants.GROUND_Y - 8f),
        size = Size(e.width - 12f, 16f),
    )
    // Headlight glow
    drawCircle(
        color = Color(0xFFFFE066).copy(alpha = 0.35f + sin(time * 8f) * 0.08f),
        radius = 46f,
        center = Offset(sx + e.width + 6f, e.y + 44f),
    )
    val img = sprites.escortVehicle
    val bob = if (e.moving) sin(time * 22f) * 1.5f else 0f
    if (e.hitFlashTimer > 0f) {
        drawRect(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(sx, e.y + bob),
            size = Size(e.width, e.height),
        )
    }
    drawImage(
        image = img,
        dstOffset = IntOffset(sx.toInt(), (e.y + bob).toInt()),
        dstSize = IntSize(e.width.toInt(), e.height.toInt()),
        filterQuality = FilterQuality.None,
    )
    // Convoy HP bar above the vehicle
    val barW = e.width
    val ratio = (e.hp.toFloat() / e.maxHp.toFloat()).coerceIn(0f, 1f)
    drawRect(Color(0xCC140D1B), Offset(sx - 2f, e.y - 20f), Size(barW + 4f, 12f))
    drawRect(
        color = when {
            ratio > 0.55f -> Color(0xFFFFB627)
            ratio > 0.3f -> Color(0xFFFF8A3D)
            else -> Color(0xFFFF5A36)
        },
        topLeft = Offset(sx, e.y - 18f),
        size = Size(barW * ratio, 8f),
    )
}

private fun DrawScope.drawPickups(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    for (pk in engine.pickups) {
        if (!pk.active) continue
        val sx = pk.x - camX
        if (sx < -60f || sx > GameConstants.WORLD_WIDTH + 60f) continue
        val glowColor = when (pk.type) {
            PickupType.MEDKIT -> Color(0x665CFF5C)
            PickupType.RIFT_SHARD -> Color(0x6624F0FF)
            PickupType.EVIDENCE -> Color(0x77FFE066)
        }
        drawCircle(
            color = glowColor,
            radius = 28f + sin(pk.animTime * 6f) * 4f,
            center = Offset(sx + pk.width / 2f, pk.y + pk.height / 2f),
        )
        val img = when (pk.type) {
            PickupType.MEDKIT -> sprites.medkit
            PickupType.RIFT_SHARD -> sprites.riftShard
            PickupType.EVIDENCE -> sprites.evidenceChip
        }
        drawImage(
            image = img,
            dstOffset = IntOffset(sx.toInt(), pk.y.toInt()),
            dstSize = IntSize(pk.width.toInt(), pk.height.toInt()),
            filterQuality = FilterQuality.None,
        )
    }
}

private fun enemySprite(sprites: PixelSprites, e: Enemy): ImageBitmap {
    val flashed = e.hitFlashTimer > 0f
    return when (e.type) {
        EnemyType.SCORPION -> if (flashed) sprites.scorpionFlash else sprites.scorpionFrames[(e.animTime * 9f).toInt() % sprites.scorpionFrames.size]
        EnemyType.MUTANT_BAT -> if (flashed) sprites.batFlash else sprites.batFrames[(e.animTime * 11f).toInt() % sprites.batFrames.size]
        EnemyType.STALKER -> if (flashed) sprites.stalkerFlash else sprites.stalkerFrames[(e.animTime * 13f).toInt() % sprites.stalkerFrames.size]
        EnemyType.BRUTE -> if (flashed) sprites.bruteFlash else sprites.bruteFrames[(e.animTime * 6f).toInt() % sprites.bruteFrames.size]
        EnemyType.SPITTER -> if (flashed) sprites.spitterFlash else sprites.spitterFrames[(e.animTime * 7f).toInt() % sprites.spitterFrames.size]
        EnemyType.ELITE -> if (flashed) sprites.eliteFlash else sprites.eliteFrames[(e.animTime * 8f).toInt() % sprites.eliteFrames.size]
        EnemyType.BOSS -> if (flashed) sprites.bossFlash else sprites.bossFrames[(e.animTime * 5f).toInt() % sprites.bossFrames.size]
        EnemyType.HUNTER -> if (flashed) sprites.stalkerFlash else sprites.stalkerFrames[(e.animTime * 13f).toInt() % sprites.stalkerFrames.size]
        EnemyType.SHIFTER -> if (flashed) sprites.batFlash else sprites.batFrames[(e.animTime * 11f).toInt() % sprites.batFrames.size]
        EnemyType.MIMIC -> if (flashed) sprites.scorpionFlash else sprites.scorpionFrames[(e.animTime * 9f).toInt() % sprites.scorpionFrames.size]
        EnemyType.GUARDIAN -> if (flashed) sprites.bruteFlash else sprites.bruteFrames[(e.animTime * 6f).toInt() % sprites.bruteFrames.size]
        EnemyType.ECHO_STALKER -> if (flashed) sprites.eliteFlash else sprites.eliteFrames[(e.animTime * 8f).toInt() % sprites.eliteFrames.size]
    }
}

private fun DrawScope.drawEnemies(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    for (e in engine.enemies) {
        if (!e.active) continue
        val sx = e.x - camX
        if (sx < -240f || sx > GameConstants.WORLD_WIDTH + 240f) continue

        val flying = e.type == EnemyType.MUTANT_BAT || e.type == EnemyType.SHIFTER
        val rim = Color(engine.palette.accent).copy(alpha = if (e.isBoss) 0.22f else 0.12f)
        drawCircle(
            color = rim,
            radius = e.width * 0.55f,
            center = Offset(sx + e.width / 2f, e.y + e.height / 2f),
        )
        drawOval(
            color = Color.Black.copy(alpha = if (flying) 0.25f else if (e.isBoss) 0.55f else 0.45f),
            topLeft = Offset(sx + 8f, GameConstants.GROUND_Y - (if (e.isBoss) 12f else 7f)),
            size = Size(e.width - 16f, if (e.isBoss) 24f else 14f),
        )

        val img = enemySprite(sprites, e)
        // Boss / elite enrage aura
        if (e.isBoss && e.enraged) {
            drawCircle(
                color = Color(0xFFFF5A36).copy(alpha = 0.20f + sin(e.animTime * 9f) * 0.06f),
                radius = e.width * 0.62f,
                center = Offset(sx + e.width / 2f, e.y + e.height / 2f),
            )
        }

        // Sprites face LEFT by default; flip horizontally when facing right
        withTransform({
            if (e.facingRight) {
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(sx + e.width / 2f, e.y + e.height / 2f))
            }
        }) {
            drawImage(
                image = img,
                dstOffset = IntOffset(sx.toInt(), e.y.toInt()),
                dstSize = IntSize(e.width.toInt(), e.height.toInt()),
                filterQuality = FilterQuality.None,
            )
        }

        // Mini crisp HP bar when damaged (boss uses the full HUD bar)
        if (e.hp < e.maxHp && !e.isBoss) {
            drawEnemyHpBar(e, sx)
        }
    }
}

private fun DrawScope.drawEnemyHpBar(e: Enemy, sx: Float) {
    val barW = e.width * 0.72f
    val barX = sx + (e.width - barW) / 2f
    val barY = e.y - 12f
    val ratio = (e.hp.toFloat() / e.maxHp.toFloat()).coerceIn(0f, 1f)
    drawRect(Color(0xCC140D1B), Offset(barX - 2f, barY - 2f), Size(barW + 4f, 10f))
    drawRect(Color(0xFFFF5A36), Offset(barX, barY), Size(barW * ratio, 6f))
}

private fun DrawScope.drawEchoGhost(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    val g = engine.echoGhost ?: return
    if (!engine.echoActive) return
    val sx = g.x - camX
    if (sx < -160f || sx > GameConstants.WORLD_WIDTH + 160f) return

    // Cyan rift aura behind the ghost
    drawCircle(
        color = Color(0x3324F0FF),
        radius = 62f,
        center = Offset(sx + g.width / 2f, g.y + g.height / 2f),
    )
    drawOval(
        color = Color(0x8824F0FF),
        topLeft = Offset(sx - 6f, GameConstants.GROUND_Y - 8f),
        size = Size(g.width + 12f, 12f),
    )

    val img = when {
        g.crouching -> sprites.playerCrouch
        g.moving -> sprites.playerRun[(engine.worldTime * 11f).toInt().mod(sprites.playerRun.size)]
        else -> sprites.playerIdle
    }
    val drawW = if (g.crouching) 84f else 80f
    val drawH = 88f
    val drawX = sx - (drawW - g.width) / 2f
    val drawY = (g.y + g.height) - drawH + 4f
    withTransform({
        if (!g.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(sx + g.width / 2f, g.y + g.height / 2f))
        }
    }) {
        drawImage(
            image = img,
            dstOffset = IntOffset(drawX.toInt(), drawY.toInt()),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
            alpha = 0.62f,
            colorFilter = ColorFilter.tint(Color(0xFF7DF9FF), BlendMode.SrcIn),
            filterQuality = FilterQuality.None,
        )
    }
}

private fun DrawScope.drawPlayer(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    val p = engine.player
    val sx = p.x - camX

    // Invulnerability blink
    if (p.alive && p.invulnTimer > 0f && ((p.invulnTimer * 18f).toInt() % 2 == 0)) {
        return
    }

    // Contact shadow on ground
    val distFromGround = (GameConstants.GROUND_Y - (p.y + p.height)).coerceAtLeast(0f)
    val shadowScale = (1f - distFromGround / 300f).coerceIn(0.35f, 1f)
    val sw = p.width * 1.1f * shadowScale
    val rimColor = Color(engine.palette.accent).copy(alpha = 0.18f)
    drawCircle(
        color = rimColor,
        radius = p.width * 0.7f,
        center = Offset(sx + p.width / 2f, p.y + p.height / 2f),
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.42f * shadowScale),
        topLeft = Offset(sx + p.width / 2f - sw / 2f, GameConstants.GROUND_Y - 7f),
        size = Size(sw, 14f),
    )

    val img = when (p.animState) {
        PlayerAnimState.RUN -> sprites.playerRun[(p.animTime * 11f).toInt() % sprites.playerRun.size]
        PlayerAnimState.JUMP, PlayerAnimState.FALL -> sprites.playerJump
        PlayerAnimState.CROUCH -> sprites.playerCrouch
        PlayerAnimState.DEAD -> sprites.playerDead
        PlayerAnimState.IDLE, PlayerAnimState.HURT -> sprites.playerIdle
    }

    val drawW = if (p.crouching) 84f else 80f
    val drawH = 88f
    val recoilOffset = if (p.recoilTimer > 0f) (if (p.facingRight) -5f else 5f) else 0f
    val drawX = sx - (drawW - p.width) / 2f + recoilOffset
    val drawY = (p.y + p.height) - drawH + 4f

    withTransform({
        if (!p.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(sx + p.width / 2f, p.y + p.height / 2f))
        }
    }) {
        drawImage(
            image = img,
            dstOffset = IntOffset(drawX.toInt(), drawY.toInt()),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
            filterQuality = FilterQuality.None,
        )
    }

    // Crisp muzzle flash
    if (p.muzzleFlashTimer > 0f) {
        val mx = if (p.facingRight) sx + p.width + 6f else sx - 16f
        val my = p.y + if (p.crouching) 22f else 36f
        drawCircle(Color(0xFFFFF8C4), radius = 16f, center = Offset(mx, my))
        drawCircle(Color(0xFF24F0FF), radius = 8f, center = Offset(mx + if (p.facingRight) 6f else -6f, my))
    }
}

private fun DrawScope.drawBullets(engine: GameEngine, camX: Float) {
    for (b in engine.bullets) {
        if (!b.active) continue
        val sx = b.x - camX
        val trailDir = if (b.vx > 0f) -1f else 1f
        if (b.isEcho) {
            drawRect(
                color = Color(0x5524F0FF),
                topLeft = Offset(sx + if (trailDir < 0f) -30f else b.width, b.y + 1f),
                size = Size(30f, b.height - 2f),
            )
            drawRoundRect(
                color = Color(0xFF24F0FF),
                topLeft = Offset(sx, b.y),
                size = Size(b.width, b.height),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRect(
                color = Color(0xFFE8FFFF),
                topLeft = Offset(sx + 4f, b.y + 2f),
                size = Size(b.width - 8f, b.height - 4f),
            )
            continue
        }
        drawRect(
            color = Color(0x8824F0FF),
            topLeft = Offset(sx + if (trailDir < 0f) -26f else b.width, b.y + 2f),
            size = Size(26f, b.height - 4f),
        )
        drawRoundRect(
            color = Color(0xFFFFB627),
            topLeft = Offset(sx, b.y),
            size = Size(b.width, b.height),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRect(
            color = Color(0xFFFFF8EE),
            topLeft = Offset(sx + 4f, b.y + 2f),
            size = Size(b.width - 8f, b.height - 4f),
        )
    }
}

private fun DrawScope.drawEnemyProjectiles(engine: GameEngine, camX: Float) {
    for (p in engine.enemyProjectiles) {
        if (!p.active) continue
        val sx = p.x - camX
        if (sx < -60f || sx > GameConstants.WORLD_WIDTH + 60f) continue
        drawCircle(color = Color(p.colorArgb).copy(alpha = 0.35f), radius = p.radius * 1.8f, center = Offset(sx, p.y))
        drawCircle(color = Color(p.colorArgb), radius = p.radius, center = Offset(sx, p.y))
        drawCircle(color = Color(0xFFFFF8EE), radius = p.radius * 0.45f, center = Offset(sx, p.y))
    }
}

private fun DrawScope.drawParticles(engine: GameEngine, camX: Float) {
    for (pt in engine.particles) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        val sx = pt.x - camX
        drawRect(
            color = Color(pt.colorArgb).copy(alpha = alpha),
            topLeft = Offset(sx - pt.size / 2f, pt.y - pt.size / 2f),
            size = Size(pt.size, pt.size),
        )
    }
}

private fun DrawScope.drawFloatingTexts(
    engine: GameEngine,
    camX: Float,
    textPaint: Paint,
    shadowPaint: Paint,
) {
    val canvas = drawContext.canvas.nativeCanvas
    for (ft in engine.floatingTexts) {
        val alpha = ((ft.life / ft.maxLife) * 255f).toInt().coerceIn(0, 255)
        val sx = ft.x - camX
        shadowPaint.alpha = alpha
        textPaint.alpha = alpha
        textPaint.color = ft.colorArgb.toInt()
        canvas.drawText(ft.text, sx + 2f, ft.y + 2f, shadowPaint)
        canvas.drawText(ft.text, sx, ft.y, textPaint)
    }
}

private fun DrawScope.drawAtmosphere(engine: GameEngine, camX: Float) {
    val p = engine.palette
    val time = engine.worldTime
    val accent = Color(p.accent)
    val highlight = Color(p.highlight)
    val mid = Color(p.mid)

    // Animated fog band
    val fogAlpha = 0.10f + 0.06f * sin(time * 0.7f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(mid.copy(alpha = fogAlpha), Color.Transparent, accent.copy(alpha = fogAlpha * 0.6f)),
            startY = 0f,
            endY = GameConstants.GROUND_Y,
        ),
        topLeft = Offset.Zero,
        size = Size(GameConstants.WORLD_WIDTH, GameConstants.GROUND_Y),
    )

    // Volumetric light rays
    for (i in 0 until 4) {
        val baseX = (i * 320f + (camX * 0.05f)) % (GameConstants.WORLD_WIDTH + 200f)
        val rayX = baseX - 100f + sin(time * 0.4f + i) * 40f
        drawRect(
            color = accent.copy(alpha = 0.045f + 0.02f * sin(time * 1.1f + i)),
            topLeft = Offset(rayX, 0f),
            size = Size(70f, GameConstants.GROUND_Y),
        )
    }

    // Rift distortion lines during ECHO SHIFT
    if (engine.echoActive) {
        var y = 0f
        while (y < GameConstants.GROUND_Y) {
            val offset = sin(time * 18f + y * 0.05f) * 6f
            drawRect(
                color = Color(0xFF24F0FF).copy(alpha = 0.07f),
                topLeft = Offset(offset, y),
                size = Size(GameConstants.WORLD_WIDTH, 1.5f),
            )
            y += 24f
        }
    }

    // Vignette
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
            center = Offset(GameConstants.WORLD_WIDTH / 2f, GameConstants.GROUND_Y / 2f),
            radius = GameConstants.WORLD_WIDTH * 0.62f,
        ),
        topLeft = Offset.Zero,
        size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
    )

    // Foreground dust motes
    val moteCount = if (engine.highQuality) 14 else 6
    for (i in 0 until moteCount) {
        val mx = ((i * 197f + time * (30f + i * 7f) - camX * 0.9f) % (GameConstants.WORLD_WIDTH + 40f)) - 20f
        val my = 80f + (i * 73f % (GameConstants.GROUND_Y - 120f)) + sin(time * 1.6f + i) * 8f
        drawRect(
            color = highlight.copy(alpha = 0.35f),
            topLeft = Offset(mx, my),
            size = Size(3f, 3f),
        )
    }
}
