package com.example.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin deterministic simulation engine for RIFT RUNNER V0.1.
 * Decoupled from Android UI so all gameplay systems can be verified with fast JVM tests.
 */
class GameEngine(
    private val random: Random = Random(42),
    private val onSoundEvent: (SoundEvent) -> Unit = {},
) {
    var scene: GameScene = GameScene.MAIN_MENU
        private set
    var paused: Boolean = false
        private set

    var player: PlayerState = PlayerState()
        private set
    private var soldierProgress: SoldierProgress = SoldierProgress()

    fun setSoldierProgress(progress: SoldierProgress) {
        soldierProgress = progress
    }
    var cameraX: Float = 0f
        private set
    var score: Int = 0
        private set
    var highScore: Int = 0
    var isNewRecord: Boolean = false
        private set
    var kills: Int = 0
        private set
    var hpBonus: Int = 0
        private set
    var displayedHp: Float = GameConstants.PLAYER_MAX_HP.toFloat()
        private set

    var shakeTimer: Float = 0f
        private set
    var shakeIntensity: Float = 0f
        private set
    var screenFlashTimer: Float = 0f
        private set
    var screenFlashColorArgb: Long = 0xFFFFFFFF
        private set
    var worldTime: Float = 0f
        private set

    private var nextId: Long = 1L
    private var spawnCheckpointX: Float = 1600f
    private var portalWaveSpawned: Boolean = false
    private var prevJumpPressed: Boolean = false

    val bullets = mutableListOf<Bullet>()
    val enemies = mutableListOf<Enemy>()
    val pickups = mutableListOf<Pickup>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val worldProps = mutableListOf<WorldProp>()

    init {
        buildWorldProps()
    }

    fun startNewGame() {
        scene = GameScene.DESERT_LEVEL
        paused = false
        val upgradedMaxHp = GameConstants.PLAYER_MAX_HP + soldierProgress.vitality * 15
        player = PlayerState(hp = upgradedMaxHp, maxHp = upgradedMaxHp)
        cameraX = 0f
        score = 0
        isNewRecord = false
        kills = 0
        hpBonus = 0
        displayedHp = player.maxHp.toFloat()
        shakeTimer = 0f
        shakeIntensity = 0f
        screenFlashTimer = 0f
        spawnCheckpointX = 1650f
        portalWaveSpawned = false
        prevJumpPressed = false

        bullets.clear()
        enemies.clear()
        pickups.clear()
        particles.clear()
        floatingTexts.clear()
        buildWorldProps()
        seedInitialEncounters()
        onSoundEvent(SoundEvent.MENU_CLICK)
    }

    fun returnToMainMenu() {
        scene = GameScene.MAIN_MENU
        paused = false
        onSoundEvent(SoundEvent.MENU_CLICK)
    }

    fun togglePause() {
        if (scene == GameScene.DESERT_LEVEL && player.alive) {
            paused = !paused
            onSoundEvent(SoundEvent.MENU_CLICK)
        }
    }

    fun setPaused(value: Boolean) {
        if (scene == GameScene.DESERT_LEVEL) {
            paused = value
        }
    }

    private fun buildWorldProps() {
        worldProps.clear()
        val placements = listOf(
            260f to PropType.WARN_SIGN,
            420f to PropType.CACTUS,
            690f to PropType.RUIN_PILLAR,
            940f to PropType.SCRAP_CRATE,
            1180f to PropType.CACTUS,
            1470f to PropType.RUIN_PILLAR,
            1740f to PropType.WARN_SIGN,
            1980f to PropType.CACTUS,
            2240f to PropType.SCRAP_CRATE,
            2520f to PropType.RUIN_PILLAR,
            2790f to PropType.CACTUS,
            3060f to PropType.WARN_SIGN,
            3350f to PropType.RUIN_PILLAR,
            3640f to PropType.CACTUS,
            3920f to PropType.SCRAP_CRATE,
        )
        placements.forEachIndexed { idx, (x, type) ->
            worldProps.add(WorldProp(x = x, type = type, scale = if (idx % 3 == 0) 1.12f else 0.96f))
        }
    }

    private fun seedInitialEncounters() {
        // Opening desert canyon enemies: clearly visible & well spaced for instant action
        spawnScorpion(x = 760f, patrolMin = 560f, patrolMax = 960f)
        spawnBat(x = 1040f, baseY = GameConstants.GROUND_Y - 114f)
        spawnScorpion(x = 1320f, patrolMin = 1120f, patrolMax = 1520f)
        spawnBat(x = 1560f, baseY = GameConstants.GROUND_Y - 134f)

        // Starter pickup reward mid-way
        spawnPickup(PickupType.RIFT_SHARD, x = 910f, y = GameConstants.GROUND_Y - 135f)
    }

    fun spawnScorpion(x: Float, patrolMin: Float, patrolMax: Float): Enemy {
        val e = Enemy(
            id = nextId++,
            type = EnemyType.SCORPION,
            x = x,
            y = GameConstants.GROUND_Y - GameConstants.SCORPION_H,
            baseY = GameConstants.GROUND_Y - GameConstants.SCORPION_H,
            vx = -95f,
            width = GameConstants.SCORPION_W,
            height = GameConstants.SCORPION_H,
            hp = GameConstants.SCORPION_HP,
            maxHp = GameConstants.SCORPION_HP,
            damage = GameConstants.SCORPION_DAMAGE,
            scoreReward = GameConstants.SCORPION_SCORE,
            patrolMinX = patrolMin,
            patrolMaxX = patrolMax,
            facingRight = false,
        )
        enemies.add(e)
        return e
    }

    fun spawnBat(x: Float, baseY: Float = GameConstants.GROUND_Y - 114f): Enemy {
        val e = Enemy(
            id = nextId++,
            type = EnemyType.MUTANT_BAT,
            x = x,
            y = baseY,
            baseY = baseY,
            vx = -135f,
            width = GameConstants.BAT_W,
            height = GameConstants.BAT_H,
            hp = GameConstants.BAT_HP,
            maxHp = GameConstants.BAT_HP,
            damage = GameConstants.BAT_DAMAGE,
            scoreReward = GameConstants.BAT_SCORE,
            patrolMinX = max(80f, x - 340f),
            patrolMaxX = min(GameConstants.LEVEL_LENGTH - 120f, x + 220f),
            facingRight = false,
            animTime = random.nextFloat() * 6f,
        )
        enemies.add(e)
        return e
    }

    fun spawnPickup(type: PickupType, x: Float, y: Float): Pickup {
        val p = Pickup(id = nextId++, type = type, x = x, y = y, baseY = y)
        pickups.add(p)
        return p
    }

    fun update(rawDt: Float, input: PlayerInput) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        worldTime += dt

        if (scene != GameScene.DESERT_LEVEL) {
            updateParticles(dt)
            return
        }
        if (paused) return

        val jumpPressedEdge = input.jumpJustPressed || (input.jumpHeld && !prevJumpPressed)
        prevJumpPressed = input.jumpHeld

        // Smooth visual HP bar drain
        displayedHp += (player.hp - displayedHp) * min(1f, dt * 8f)
        if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
        if (screenFlashTimer > 0f) screenFlashTimer = max(0f, screenFlashTimer - dt)

        updatePlayer(dt, input, jumpPressedEdge)
        updateSpawning()
        updateBullets(dt)
        updateEnemies(dt)
        updatePickups(dt)
        updateParticles(dt)
        updateFloatingTexts(dt)
        updateCamera(dt)

        if (player.alive && player.x + player.width >= GameConstants.PORTAL_X - 24f) {
            triggerVictory()
        }
    }

    private fun updatePlayer(dt: Float, input: PlayerInput, jumpPressedEdge: Boolean) {
        var p = player

        if (!p.alive) {
            p = p.copy(
                deathTimer = p.deathTimer + dt,
                animTime = p.animTime + dt,
                animState = PlayerAnimState.DEAD,
                vy = p.vy + GameConstants.GRAVITY * dt,
            )
            var nextY = p.y + p.vy * dt
            val groundTop = GameConstants.GROUND_Y - p.height
            if (nextY >= groundTop) {
                nextY = groundTop
                p = p.copy(vy = 0f, onGround = true)
            }
            player = p.copy(y = nextY)
            if (player.deathTimer >= GameConstants.PLAYER_DEATH_DELAY) {
                finalizeHighScore()
                scene = GameScene.GAME_OVER
                onSoundEvent(SoundEvent.GAME_OVER)
            }
            return
        }

        // Timers
        val coyote = if (p.onGround) GameConstants.COYOTE_TIME else max(0f, p.coyoteTimer - dt)
        val jumpBuf = if (jumpPressedEdge) GameConstants.JUMP_BUFFER_TIME else max(0f, p.jumpBufferTimer - dt)
        val cooldown = max(0f, p.shootCooldown - dt)
        val muzzle = max(0f, p.muzzleFlashTimer - dt)
        val recoil = max(0f, p.recoilTimer - dt)
        val invuln = max(0f, p.invulnTimer - dt)
        val hurt = max(0f, p.hurtTimer - dt)

        // Crouch state keeps player feet locked to groundY
        val wantCrouch = input.crouchHeld && p.onGround
        var newY = p.y
        if (wantCrouch && !p.crouching) {
            newY += (GameConstants.PLAYER_STAND_H - GameConstants.PLAYER_CROUCH_H)
        } else if (!wantCrouch && p.crouching) {
            newY -= (GameConstants.PLAYER_STAND_H - GameConstants.PLAYER_CROUCH_H)
        }

        val moveFactor = if (abs(input.moveX) > 0.12f) input.moveX.coerceIn(-1f, 1f) else 0f
        val facingRight = when {
            moveFactor > 0.12f -> true
            moveFactor < -0.12f -> false
            else -> p.facingRight
        }

        // Horizontal velocity
        val maxSpeed = if (wantCrouch) GameConstants.PLAYER_MOVE_SPEED * 0.35f else GameConstants.PLAYER_MOVE_SPEED
        val targetVx = moveFactor * maxSpeed
        var vx = p.vx
        if (abs(targetVx) > 0f) {
            val delta = targetVx - vx
            val step = GameConstants.PLAYER_ACCEL * dt
            vx += delta.coerceIn(-step, step)
        } else {
            val step = GameConstants.PLAYER_DECEL * dt
            vx = if (abs(vx) <= step) 0f else vx - kotlin.math.sign(vx) * step
        }

        // Jump execution (coyote time + input buffer)
        var vy = p.vy
        var onGround = p.onGround
        var activeCoyote = coyote
        var activeJumpBuf = jumpBuf
        if (activeJumpBuf > 0f && activeCoyote > 0f) {
            vy = GameConstants.JUMP_VELOCITY
            onGround = false
            activeCoyote = 0f
            activeJumpBuf = 0f
            if (wantCrouch) {
                newY -= (GameConstants.PLAYER_STAND_H - GameConstants.PLAYER_CROUCH_H)
            }
            spawnDustBurst(p.centerX, GameConstants.GROUND_Y, 6)
            onSoundEvent(SoundEvent.JUMP)
        }

        // Apply gravity
        vy += GameConstants.GRAVITY * dt
        val effectiveCrouch = wantCrouch && onGround
        val effH = if (effectiveCrouch) GameConstants.PLAYER_CROUCH_H else GameConstants.PLAYER_STAND_H
        val effW = if (effectiveCrouch) GameConstants.PLAYER_CROUCH_W else GameConstants.PLAYER_STAND_W

        var newX = (p.x + vx * dt).coerceIn(20f, GameConstants.LEVEL_LENGTH - effW - 20f)
        newY += vy * dt

        val groundTop = GameConstants.GROUND_Y - effH
        if (newY >= groundTop) {
            if (!onGround && vy > 260f) {
                spawnDustBurst(newX + effW / 2f, GameConstants.GROUND_Y, 5)
            }
            newY = groundTop
            vy = 0f
            onGround = true
        } else {
            onGround = false
        }

        // Footstep dust while running
        val animTime = p.animTime + dt
        if (onGround && abs(vx) > 120f && random.nextFloat() < dt * 9f) {
            particles.add(
                Particle(
                    x = newX + if (facingRight) 6f else effW - 6f,
                    y = GameConstants.GROUND_Y - 3f,
                    vx = -vx * 0.2f + (random.nextFloat() - 0.5f) * 30f,
                    vy = -random.nextFloat() * 45f - 10f,
                    size = 4f + random.nextFloat() * 3f,
                    life = 0.25f,
                    maxLife = 0.25f,
                    colorArgb = 0xFFD99B62,
                    gravityScale = 0.1f,
                )
            )
        }

        val animState = when {
            hurt > 0f -> PlayerAnimState.HURT
            !onGround && vy < 0f -> PlayerAnimState.JUMP
            !onGround && vy >= 0f -> PlayerAnimState.FALL
            effectiveCrouch -> PlayerAnimState.CROUCH
            abs(vx) > 30f -> PlayerAnimState.RUN
            else -> PlayerAnimState.IDLE
        }

        player = p.copy(
            x = newX,
            y = newY,
            vx = vx,
            vy = vy,
            facingRight = facingRight,
            onGround = onGround,
            crouching = effectiveCrouch,
            coyoteTimer = activeCoyote,
            jumpBufferTimer = activeJumpBuf,
            shootCooldown = cooldown,
            muzzleFlashTimer = muzzle,
            recoilTimer = recoil,
            invulnTimer = invuln,
            hurtTimer = hurt,
            animTime = animTime,
            animState = animState,
        )

        // Shooting
        if (input.shootHeld && player.shootCooldown <= 0f) {
            firePistol()
        }
    }

    private fun firePistol() {
        val dir = if (player.facingRight) 1f else -1f
        val muzzleOffsetY = if (player.crouching) 18f else 32f
        val bulletX = if (player.facingRight) player.x + player.width - 2f else player.x - GameConstants.BULLET_W + 2f
        val bulletY = player.y + muzzleOffsetY

        bullets.add(
            Bullet(
                id = nextId++,
                x = bulletX,
                y = bulletY,
                vx = dir * GameConstants.BULLET_SPEED,
                originX = bulletX,
                damage = GameConstants.BULLET_DAMAGE + soldierProgress.weapon,
            )
        )

        // Muzzle flash particles + brass shell casing eject
        repeat(5) {
            particles.add(
                Particle(
                    x = if (player.facingRight) bulletX + 10f else bulletX + 8f,
                    y = bulletY + 4f,
                    vx = dir * (120f + random.nextFloat() * 160f),
                    vy = (random.nextFloat() - 0.5f) * 140f,
                    size = 4f + random.nextFloat() * 4f,
                    life = 0.14f,
                    maxLife = 0.14f,
                    colorArgb = if (it % 2 == 0) 0xFFFFF1A8 else 0xFF24F0FF,
                )
            )
        }
        particles.add(
            Particle(
                x = player.centerX + dir * 10f,
                y = bulletY,
                vx = -dir * (60f + random.nextFloat() * 60f),
                vy = -170f - random.nextFloat() * 70f,
                size = 5f,
                life = 0.45f,
                maxLife = 0.45f,
                colorArgb = 0xFFFFB627,
                gravityScale = 0.9f,
            )
        )

        player = player.copy(
            shootCooldown = (GameConstants.SHOOT_COOLDOWN * (1f - soldierProgress.tactics * 0.08f)).coerceAtLeast(0.09f),
            muzzleFlashTimer = 0.08f,
            recoilTimer = 0.07f,
        )
        triggerShake(duration = 0.06f, intensity = 3.5f)
        onSoundEvent(SoundEvent.SHOOT)
    }

    private fun updateSpawning() {
        while (spawnCheckpointX < GameConstants.PORTAL_X - 420f &&
            player.x + GameConstants.WORLD_WIDTH * 0.9f >= spawnCheckpointX
        ) {
            val sx = spawnCheckpointX
            spawnScorpion(x = sx, patrolMin = max(200f, sx - 200f), patrolMax = min(GameConstants.LEVEL_LENGTH - 220f, sx + 220f))
            if (random.nextFloat() < 0.72f) {
                val batY = if (random.nextBoolean()) GameConstants.GROUND_Y - 114f else GameConstants.GROUND_Y - 142f
                spawnBat(x = sx + 170f, baseY = batY)
            }
            if (random.nextFloat() < 0.38f) {
                spawnPickup(
                    type = if (player.hp < 65) PickupType.MEDKIT else PickupType.RIFT_SHARD,
                    x = sx + 80f,
                    y = GameConstants.GROUND_Y - 105f,
                )
            }
            spawnCheckpointX += 460f + random.nextFloat() * 110f
        }

        if (!portalWaveSpawned && player.x >= GameConstants.PORTAL_X - 960f) {
            portalWaveSpawned = true
            spawnScorpion(GameConstants.PORTAL_X - 310f, GameConstants.PORTAL_X - 520f, GameConstants.PORTAL_X - 110f)
            spawnBat(GameConstants.PORTAL_X - 240f, GameConstants.GROUND_Y - 114f)
            spawnBat(GameConstants.PORTAL_X - 420f, GameConstants.GROUND_Y - 148f)
        }
    }

    private fun updateBullets(dt: Float) {
        val it = bullets.listIterator()
        while (it.hasNext()) {
            val b = it.next()
            val nx = b.x + b.vx * dt
            val outOfBounds = nx < cameraX - 80f ||
                nx > cameraX + GameConstants.WORLD_WIDTH + 80f ||
                nx < 0f || nx > GameConstants.LEVEL_LENGTH ||
                abs(nx - b.originX) > GameConstants.BULLET_RANGE

            if (outOfBounds || !b.active) {
                it.remove()
                continue
            }

            var hit = false
            for (i in enemies.indices) {
                val e = enemies[i]
                if (!e.active) continue
                if (overlaps(nx, b.y, b.width, b.height, e.x, e.y, e.width, e.height)) {
                    damageEnemy(i, b.damage, b.vx > 0f)
                    hit = true
                    break
                }
            }

            if (hit) {
                it.remove()
            } else {
                it.set(b.copy(x = nx))
            }
        }
    }

    private fun damageEnemy(index: Int, damage: Int, knockRight: Boolean) {
        val e = enemies[index]
        val newHp = e.hp - damage
        spawnImpactSparks(e.centerX, e.centerY, if (e.type == EnemyType.SCORPION) 0xFF5CFF5C else 0xFFD06EFF, 7)

        if (newHp <= 0) {
            enemies[index] = e.copy(hp = 0, active = false)
            kills += 1
            score += e.scoreReward
            updateHighScoreLive()
            spawnExplosion(e.centerX, e.centerY, if (e.type == EnemyType.SCORPION) 0xFFFF6D3B else 0xFFB35CFF)
            floatingTexts.add(
                FloatingText(
                    x = e.centerX,
                    y = e.y - 8f,
                    vy = -68f,
                    text = "+${e.scoreReward}",
                    life = 0.85f,
                    maxLife = 0.85f,
                    colorArgb = 0xFFFFE066,
                )
            )
            // Occasional drop
            val roll = random.nextFloat()
            if (roll < 0.24f) {
                spawnPickup(
                    type = if (player.hp < 70) PickupType.MEDKIT else PickupType.RIFT_SHARD,
                    x = e.centerX - 18f,
                    y = min(GameConstants.GROUND_Y - 56f, e.centerY),
                )
            }
            triggerShake(duration = 0.14f, intensity = 7.5f)
            onSoundEvent(SoundEvent.ENEMY_DEATH)
        } else {
            val knock = if (knockRight) 18f else -18f
            enemies[index] = e.copy(
                hp = newHp,
                hitFlashTimer = 0.12f,
                x = (e.x + knock).coerceIn(e.patrolMinX, e.patrolMaxX),
            )
            onSoundEvent(SoundEvent.ENEMY_HIT)
        }
    }

    private fun updateEnemies(dt: Float) {
        val it = enemies.listIterator()
        while (it.hasNext()) {
            val e = it.next()
            if (!e.active) {
                it.remove()
                continue
            }

            val animTime = e.animTime + dt
            val flash = max(0f, e.hitFlashTimer - dt)
            val lungeCd = max(0f, e.lungeCooldown - dt)
            val distToPlayer = player.centerX - e.centerX
            val absDist = abs(distToPlayer)

            var vx = e.vx
            var nx = e.x
            var ny = e.y
            var facingRight = e.facingRight
            var nextLungeCd = lungeCd

            when (e.type) {
                EnemyType.SCORPION -> {
                    val baseSpeed = 95f
                    if (player.alive && absDist < 360f && abs(player.centerY - e.centerY) < 160f) {
                        val chaseDir = if (distToPlayer >= 0f) 1f else -1f
                        facingRight = chaseDir > 0f
                        val lungeMult = if (absDist < 220f && lungeCd <= 0f) {
                            nextLungeCd = 1.4f
                            2.25f
                        } else {
                            1.35f
                        }
                        vx = chaseDir * baseSpeed * lungeMult
                    } else {
                        if (nx <= e.patrolMinX) {
                            vx = baseSpeed
                            facingRight = true
                        } else if (nx >= e.patrolMaxX) {
                            vx = -baseSpeed
                            facingRight = false
                        }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                }

                EnemyType.MUTANT_BAT -> {
                    val flySpeed = 145f
                    if (player.alive && absDist < 420f) {
                        facingRight = distToPlayer >= 0f
                        vx = if (distToPlayer >= 0f) flySpeed else -flySpeed
                    } else {
                        if (nx <= e.patrolMinX) {
                            vx = flySpeed * 0.85f
                            facingRight = true
                        } else if (nx >= e.patrolMaxX) {
                            vx = -flySpeed * 0.85f
                            facingRight = false
                        }
                    }
                    nx = (nx + vx * dt).coerceIn(60f, GameConstants.LEVEL_LENGTH - e.width - 60f)
                    // Smooth sine oscillation around base height (crouching ducks under bats at ~GROUND_Y - 82f)
                    val bob = sin(animTime * 4.8f) * 14f
                    ny = e.baseY + bob
                }
            }

            val updated = e.copy(
                x = nx,
                y = ny,
                vx = vx,
                facingRight = facingRight,
                animTime = animTime,
                hitFlashTimer = flash,
                lungeCooldown = nextLungeCd,
            )
            it.set(updated)

            // Contact collision with player (forgiving inner hitbox for fair arcade feel)
            if (player.alive && player.invulnTimer <= 0f) {
                val padX = 10f
                val padY = 8f
                if (overlaps(
                        player.x + 6f, player.y + 4f, player.width - 12f, player.height - 6f,
                        updated.x + padX, updated.y + padY, updated.width - padX * 2f, updated.height - padY * 2f,
                    )
                ) {
                    applyDamageToPlayer(updated.damage, knockRight = player.centerX >= updated.centerX)
                }
            }
        }
    }

    fun applyDamageToPlayer(amount: Int, knockRight: Boolean) {
        if (!player.alive || player.invulnTimer > 0f || amount <= 0) return

        val newHp = max(0, player.hp - amount)
        val knockVx = if (knockRight) 280f else -280f
        player = player.copy(
            hp = newHp,
            vx = knockVx,
            vy = -310f,
            onGround = false,
            crouching = false,
            invulnTimer = GameConstants.PLAYER_INVULN_TIME,
            hurtTimer = 0.25f,
            alive = newHp > 0,
            animState = if (newHp > 0) PlayerAnimState.HURT else PlayerAnimState.DEAD,
        )
        screenFlashTimer = 0.16f
        screenFlashColorArgb = 0x99D92B4B
        triggerShake(duration = 0.22f, intensity = 10f)
        spawnImpactSparks(player.centerX, player.centerY, 0xFFFF5A36, 10)
        floatingTexts.add(
            FloatingText(
                x = player.centerX,
                y = player.y - 10f,
                vy = -55f,
                text = "-$amount",
                life = 0.75f,
                maxLife = 0.75f,
                colorArgb = 0xFFFF5A36,
            )
        )
        onSoundEvent(if (newHp > 0) SoundEvent.PLAYER_HURT else SoundEvent.PLAYER_DEATH)
    }

    private fun updatePickups(dt: Float) {
        val it = pickups.listIterator()
        while (it.hasNext()) {
            val pk = it.next()
            if (!pk.active) {
                it.remove()
                continue
            }
            val anim = pk.animTime + dt
            val ny = pk.baseY + sin(anim * 4f) * 8f
            val updated = pk.copy(animTime = anim, y = ny)
            it.set(updated)

            if (player.alive && overlaps(
                    player.x, player.y, player.width, player.height,
                    updated.x, updated.y, updated.width, updated.height,
                )
            ) {
                when (updated.type) {
                    PickupType.MEDKIT -> {
                        val healed = min(player.maxHp, player.hp + GameConstants.PICKUP_MEDKIT_HP) - player.hp
                        player = player.copy(hp = player.hp + healed)
                        floatingTexts.add(
                            FloatingText(updated.x + 16f, updated.y - 8f, -60f, "+${max(GameConstants.PICKUP_MEDKIT_HP, healed)} HP", 0.9f, 0.9f, 0xFF5CFF5C)
                        )
                        spawnImpactSparks(updated.x + 18f, updated.y + 18f, 0xFF5CFF5C, 8)
                    }
                    PickupType.RIFT_SHARD -> {
                        score += GameConstants.PICKUP_SHARD_SCORE
                        updateHighScoreLive()
                        floatingTexts.add(
                            FloatingText(updated.x + 16f, updated.y - 8f, -60f, "+${GameConstants.PICKUP_SHARD_SCORE}", 0.9f, 0.9f, 0xFF24F0FF)
                        )
                        spawnImpactSparks(updated.x + 18f, updated.y + 18f, 0xFF24F0FF, 8)
                    }
                }
                onSoundEvent(SoundEvent.PICKUP)
                it.remove()
            }
        }
    }

    private fun triggerVictory() {
        hpBonus = player.hp * 5
        score += hpBonus
        finalizeHighScore()
        scene = GameScene.VICTORY
        screenFlashTimer = 0.35f
        screenFlashColorArgb = 0xAA24F0FF
        spawnExplosion(player.centerX, player.centerY, 0xFF24F0FF)
        onSoundEvent(SoundEvent.VICTORY)
    }

    private fun updateHighScoreLive() {
        if (score > highScore) {
            highScore = score
            isNewRecord = true
        }
    }

    private fun finalizeHighScore() {
        if (score > highScore) {
            highScore = score
            isNewRecord = true
        }
    }

    private fun updateCamera(dt: Float) {
        val lookAhead = if (player.facingRight) 200f else -80f
        val target = (player.centerX + lookAhead - GameConstants.WORLD_WIDTH * 0.42f)
            .coerceIn(0f, max(0f, GameConstants.LEVEL_LENGTH - GameConstants.WORLD_WIDTH))
        cameraX += (target - cameraX) * min(1f, dt * 6.5f)
    }

    private fun updateParticles(dt: Float) {
        val it = particles.listIterator()
        while (it.hasNext()) {
            val pt = it.next()
            val life = pt.life - dt
            if (life <= 0f) {
                it.remove()
            } else {
                val nvy = pt.vy + GameConstants.GRAVITY * pt.gravityScale * dt
                it.set(
                    pt.copy(
                        x = pt.x + pt.vx * dt,
                        y = pt.y + nvy * dt,
                        vy = nvy,
                        life = life,
                    )
                )
            }
        }
    }

    private fun updateFloatingTexts(dt: Float) {
        val it = floatingTexts.listIterator()
        while (it.hasNext()) {
            val ft = it.next()
            val life = ft.life - dt
            if (life <= 0f) {
                it.remove()
            } else {
                it.set(ft.copy(y = ft.y + ft.vy * dt, life = life))
            }
        }
    }

    private fun triggerShake(duration: Float, intensity: Float) {
        shakeTimer = max(shakeTimer, duration)
        shakeIntensity = max(shakeIntensity, intensity)
    }

    private fun spawnDustBurst(x: Float, y: Float, count: Int) {
        repeat(count) {
            particles.add(
                Particle(
                    x = x + (random.nextFloat() - 0.5f) * 20f,
                    y = y - 4f,
                    vx = (random.nextFloat() - 0.5f) * 140f,
                    vy = -random.nextFloat() * 75f - 15f,
                    size = 5f + random.nextFloat() * 4f,
                    life = 0.28f + random.nextFloat() * 0.14f,
                    maxLife = 0.42f,
                    colorArgb = 0xFFE6B076,
                    gravityScale = 0.25f,
                )
            )
        }
    }

    private fun spawnImpactSparks(x: Float, y: Float, colorArgb: Long, count: Int) {
        repeat(count) {
            val angle = random.nextFloat() * Math.PI.toFloat() * 2f
            val speed = 80f + random.nextFloat() * 210f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = 4f + random.nextFloat() * 4f,
                    life = 0.22f + random.nextFloat() * 0.14f,
                    maxLife = 0.36f,
                    colorArgb = colorArgb,
                    gravityScale = 0.3f,
                )
            )
        }
    }

    private fun spawnExplosion(x: Float, y: Float, accentColorArgb: Long) {
        val colors = longArrayOf(0xFFFFF1A8, 0xFFFFB627, 0xFFFF5A36, accentColorArgb)
        repeat(20) { i ->
            val angle = (i / 20f) * Math.PI.toFloat() * 2f + (random.nextFloat() - 0.5f) * 0.3f
            val speed = 90f + random.nextFloat() * 280f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 40f,
                    size = 6f + random.nextFloat() * 8f,
                    life = 0.35f + random.nextFloat() * 0.25f,
                    maxLife = 0.6f,
                    colorArgb = colors[i % colors.size],
                    gravityScale = 0.45f,
                )
            )
        }
    }

    fun getHudSnapshot(muted: Boolean = false): GameHudSnapshot {
        val progress = ((player.x) / GameConstants.PORTAL_X).coerceIn(0f, 1f)
        val rank = when {
            score >= 2000 && player.hp >= 75 -> "S"
            score >= 1400 -> "A"
            score >= 800 -> "B"
            else -> "C"
        }
        return GameHudSnapshot(
            scene = scene,
            paused = paused,
            hp = player.hp,
            maxHp = player.maxHp,
            displayedHp = displayedHp,
            score = score,
            highScore = highScore,
            isNewRecord = isNewRecord,
            kills = kills,
            progress = progress,
            hpBonus = hpBonus,
            finalRank = rank,
            muted = muted,
            waveWarning = portalWaveSpawned && player.x < GameConstants.PORTAL_X - 180f,
            enemyCount = enemies.size,
            distanceMeters = ((GameConstants.PORTAL_X - player.x).coerceAtLeast(0f) / 16f).toInt(),
        )
    }

    private fun overlaps(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float,
    ): Boolean = ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
}
