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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.PickupType
import com.example.game.PixelSprites
import com.example.game.PlayerAnimState
import com.example.game.PropType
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
    val skyBg = ImageBitmap.imageResource(R.drawable.img_desert_sky_bg_1797626047589)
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
        List(26) { Triple(rng.nextFloat(), rng.nextFloat(), 0.4f + rng.nextFloat() * 0.8f) }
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

        val shakeX = if (engine.shakeTimer > 0f) {
            sin(engine.worldTime * 87f) * engine.shakeIntensity * (engine.shakeTimer / 0.22f).coerceAtMost(1f)
        } else 0f
        val shakeY = if (engine.shakeTimer > 0f) {
            cos(engine.worldTime * 113f) * engine.shakeIntensity * (engine.shakeTimer / 0.22f).coerceAtMost(1f)
        } else 0f

        withTransform({
            translate(left = offsetX + shakeX * worldScale, top = offsetY + shakeY * worldScale)
            scale(scaleX = worldScale, scaleY = worldScale, pivot = Offset.Zero)
        }) {
            val camX = engine.cameraX

            // 1. Far parallax desert sunset + glowing cyan rift sky art
            drawParallaxSky(skyBg, camX)

            // 2. Mid-parallax canyon mesas silhouette layer
            drawMidMesas(camX)

            // 3. Atmospheric drifting desert dust motes
            drawAmbientDust(dustSeeds, engine.worldTime, camX)

            // 4. World Props (behind player)
            drawWorldProps(engine, sprites, camX)

            // 5. Desert Sandstone Ground Tiles
            drawGround(sprites.groundTile, camX)

            // 6. Victory Dimensional Rift Portal
            drawRiftPortal(GameConstants.PORTAL_X - camX, GameConstants.GROUND_Y, engine.worldTime)

            // 7. Pickups (Medkit / Rift Shard)
            drawPickups(engine, sprites, camX)

            // 8. Enemies (Giant Scorpion & Flying Mutant Bat)
            drawEnemies(engine, sprites, camX)

            // 9. Player (Rift Ranger)
            drawPlayer(engine, sprites, camX)

            // 10. Projectiles (Glowing energy bullets + tracer trail)
            drawBullets(engine, camX)

            // 11. Particles (Dust, Sparks, Shell Casings, Explosions)
            drawParticles(engine, camX)

            // 12. Floating Score / Damage Popups
            drawFloatingTexts(engine, camX, textPaint, shadowPaint)

            // 13. Impact / Victory Screen Flash Overlay
            if (engine.screenFlashTimer > 0f) {
                val alpha = (engine.screenFlashTimer / 0.2f).coerceIn(0f, 0.5f)
                drawRect(
                    color = Color(engine.screenFlashColorArgb).copy(alpha = alpha),
                    topLeft = Offset.Zero,
                    size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                )
            }
        }
    }
}

private fun DrawScope.drawParallaxSky(skyBg: ImageBitmap, camX: Float) {
    val bgW = GameConstants.WORLD_WIDTH
    val bgH = GameConstants.GROUND_Y + 40f
    val parallax = (camX * 0.14f) % bgW
    val startX = -parallax

    drawImage(
        image = skyBg,
        dstOffset = IntOffset(startX.toInt(), 0),
        dstSize = IntSize(bgW.toInt() + 2, bgH.toInt()),
        filterQuality = FilterQuality.None,
    )
    if (startX + bgW < GameConstants.WORLD_WIDTH) {
        drawImage(
            image = skyBg,
            dstOffset = IntOffset((startX + bgW).toInt(), 0),
            dstSize = IntSize(bgW.toInt() + 2, bgH.toInt()),
            filterQuality = FilterQuality.None,
        )
    }
    // Subtle warm sunset horizon glow band
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0x44FF8C42), Color(0x77C24E2B)),
            startY = GameConstants.GROUND_Y - 170f,
            endY = GameConstants.GROUND_Y,
        ),
        topLeft = Offset(0f, GameConstants.GROUND_Y - 170f),
        size = Size(GameConstants.WORLD_WIDTH, 170f),
    )
}

private fun DrawScope.drawMidMesas(camX: Float) {
    val span = 640f
    val shift = -((camX * 0.35f) % span)
    val ridgeColor = Color(0xFF53232A)
    val ridgeHighlight = Color(0xFF7D342E)
    var x = shift - span
    while (x < GameConstants.WORLD_WIDTH + span) {
        // Stepped pixel-art mesa clusters
        drawRect(ridgeColor, Offset(x + 20f, 448f), Size(180f, 110f))
        drawRect(ridgeColor, Offset(x + 56f, 416f), Size(112f, 34f))
        drawRect(ridgeHighlight, Offset(x + 56f, 416f), Size(112f, 6f))

        drawRect(ridgeColor, Offset(x + 280f, 468f), Size(220f, 90f))
        drawRect(ridgeColor, Offset(x + 320f, 434f), Size(128f, 36f))
        drawRect(ridgeHighlight, Offset(x + 320f, 434f), Size(128f, 6f))

        drawRect(ridgeColor, Offset(x + 540f, 488f), Size(100f, 70f))
        x += span
    }
}

private fun DrawScope.drawAmbientDust(
    seeds: List<Triple<Float, Float, Float>>,
    time: Float,
    camX: Float,
) {
    seeds.forEach { (sx, sy, speed) ->
        val px = ((sx * GameConstants.WORLD_WIDTH - time * 55f * speed - camX * 0.45f) % GameConstants.WORLD_WIDTH + GameConstants.WORLD_WIDTH) % GameConstants.WORLD_WIDTH
        val py = 120f + sy * (GameConstants.GROUND_Y - 140f) + sin(time * 2f + sx * 10f) * 12f
        val sizePx = if (speed > 0.9f) 4f else 2.5f
        drawRect(
            color = if (sy < 0.35f) Color(0x6624F0FF) else Color(0x66FFE0A3),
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
        }
        val baseH = when (prop.type) {
            PropType.RUIN_PILLAR -> 132f
            PropType.CACTUS -> 86f
            PropType.WARN_SIGN -> 78f
            PropType.SCRAP_CRATE -> 52f
        } * prop.scale
        val aspect = img.width.toFloat() / img.height.toFloat()
        val w = baseH * aspect
        drawImage(
            image = img,
            dstOffset = IntOffset(sx.toInt(), (GameConstants.GROUND_Y - baseH).toInt()),
            dstSize = IntSize(w.toInt(), baseH.toInt()),
            filterQuality = FilterQuality.None,
        )
    }
}

private fun DrawScope.drawGround(groundTile: ImageBitmap, camX: Float) {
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
    // Bright sunlit top edge highlight line for crisp figure-ground readability
    drawRect(
        color = Color(0xFFFFD9A0),
        topLeft = Offset(0f, GameConstants.GROUND_Y),
        size = Size(GameConstants.WORLD_WIDTH, 4f),
    )
}

private fun DrawScope.drawRiftPortal(screenX: Float, groundY: Float, time: Float) {
    if (screenX < -220f || screenX > GameConstants.WORLD_WIDTH + 220f) return
    val centerX = screenX + 46f
    val centerY = groundY - 125f
    val pulse = 0.9f + sin(time * 6f) * 0.12f

    // Outer ambient glow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xBB24F0FF), Color(0x440088FF), Color.Transparent),
            center = Offset(centerX, centerY),
            radius = 155f * pulse,
        ),
        topLeft = Offset(centerX - 155f * pulse, centerY - 155f * pulse),
        size = Size(310f * pulse, 310f * pulse),
    )
    // Stone arch frame
    drawRect(Color(0xFF3A243B), Offset(screenX - 14f, groundY - 236f), Size(22f, 236f))
    drawRect(Color(0xFF3A243B), Offset(screenX + 84f, groundY - 236f), Size(22f, 236f))
    drawRect(Color(0xFF563452), Offset(screenX - 24f, groundY - 256f), Size(140f, 26f))
    // Swirling rift core
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFF24F0FF), Color(0xFF3A00A8)),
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

private fun DrawScope.drawPickups(
    engine: GameEngine,
    sprites: PixelSprites,
    camX: Float,
) {
    for (pk in engine.pickups) {
        if (!pk.active) continue
        val sx = pk.x - camX
        if (sx < -60f || sx > GameConstants.WORLD_WIDTH + 60f) continue
        val glowColor = if (pk.type == PickupType.MEDKIT) Color(0x665CFF5C) else Color(0x6624F0FF)
        drawCircle(
            color = glowColor,
            radius = 28f + sin(pk.animTime * 6f) * 4f,
            center = Offset(sx + pk.width / 2f, pk.y + pk.height / 2f),
        )
        val img = if (pk.type == PickupType.MEDKIT) sprites.medkit else sprites.riftShard
        drawImage(
            image = img,
            dstOffset = IntOffset(sx.toInt(), pk.y.toInt()),
            dstSize = IntSize(pk.width.toInt(), pk.height.toInt()),
            filterQuality = FilterQuality.None,
        )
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
        if (sx < -140f || sx > GameConstants.WORLD_WIDTH + 140f) continue

        // Ground shadow
        val shadowY = if (e.type == EnemyType.SCORPION) GameConstants.GROUND_Y else GameConstants.GROUND_Y
        val shadowAlpha = if (e.type == EnemyType.SCORPION) 0.45f else 0.25f
        drawOval(
            color = Color.Black.copy(alpha = shadowAlpha),
            topLeft = Offset(sx + 8f, shadowY - 7f),
            size = Size(e.width - 16f, 14f),
        )

        val img = when (e.type) {
            EnemyType.SCORPION -> {
                if (e.hitFlashTimer > 0f) sprites.scorpionFlash
                else sprites.scorpionFrames[(e.animTime * 9f).toInt() % sprites.scorpionFrames.size]
            }
            EnemyType.MUTANT_BAT -> {
                if (e.hitFlashTimer > 0f) sprites.batFlash
                else sprites.batFrames[(e.animTime * 11f).toInt() % sprites.batFrames.size]
            }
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

        // Mini crisp HP bar when damaged
        if (e.hp < e.maxHp) {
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

    // Crisp starburst muzzle flash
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
        // Luminous streak trail
        drawRect(
            color = Color(0x8824F0FF),
            topLeft = Offset(sx + if (trailDir < 0f) -26f else b.width, b.y + 2f),
            size = Size(26f, b.height - 4f),
        )
        // Outer amber energy bolt
        drawRoundRect(
            color = Color(0xFFFFB627),
            topLeft = Offset(sx, b.y),
            size = Size(b.width, b.height),
            cornerRadius = CornerRadius(4f, 4f),
        )
        // White-hot core
        drawRect(
            color = Color(0xFFFFF8EE),
            topLeft = Offset(sx + 4f, b.y + 2f),
            size = Size(b.width - 8f, b.height - 4f),
        )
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
