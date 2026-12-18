package com.example.game

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin deterministic simulation engine for RIFT RUNNER.
 * Decoupled from Android UI so all gameplay systems can be verified with fast JVM tests.
 *
 * Modes:
 *  - CAMPAIGN: chapter driven objectives (reach, eliminate, survive, boss, escort).
 *  - ENDLESS: wave based survival arena; ends only on defeat or exit.
 */
class GameEngine(
    private val random: Random = Random(42),
    private val onSoundEvent: (SoundEvent) -> Unit = {},
) {
    var scene: GameScene = GameScene.MAIN_MENU
        private set
    var paused: Boolean = false
        private set
    var mode: GameMode = GameMode.CAMPAIGN
        private set
    var chapter: Int = 1
        private set
    var mission: CampaignMission = RiftCampaign.mission(1)!!
        private set
    var palette: StagePalette = mission.palette
        private set
    var levelLength: Float = GameConstants.LEVEL_LENGTH
        private set
    var extractionX: Float = GameConstants.PORTAL_X
        private set

    var screenShakeEnabled: Boolean = true
    var highQuality: Boolean = true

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

    // Campaign objective state
    var surviveTimer: Float = 0f
        private set
    var bossDefeated: Boolean = false
        private set
    var damageTakenThisRun: Int = 0
        private set
    var defeatReason: String = ""
        private set
    var escort: EscortUnit? = null
        private set
    private var escortStartX: Float = 0f
    private var killsAtStart: Int = 0

    // Endless state
    var wave: Int = 0
        private set
    var waveBreakTimer: Float = 0f
        private set
    var survivalSeconds: Float = 0f
        private set
    private var endlessStartDelay: Float = 0f

    // Checkpoints
    var lastCheckpoint: CheckpointSnapshot? = null
        private set
    var checkpointVersion: Int = 0
        private set
    private var nextCheckpointX: Float = 0f
    private var bossCheckpointDone: Boolean = false

    // Events drained by the ViewModel
    val pendingFieldLines = ArrayDeque<CampaignLine>()
    val collectedEvidence = mutableListOf<String>()

    private var nextId: Long = 1L
    private var spawnCheckpointX: Float = 1600f
    private var portalWaveSpawned: Boolean = false
    private var bossSpawned: Boolean = false
    private var reinforcementTimer: Float = 0f
    private var surviveSpawnTimer: Float = 0f
    private var prevJumpPressed: Boolean = false
    private var reachedFieldLines = mutableSetOf<Int>()
    private var pendingSpawns = mutableListOf<PendingSpawn>()

    private data class PendingSpawn(val delay: Float, val type: EnemyType, val side: Int)

    val bullets = mutableListOf<Bullet>()
    val enemies = mutableListOf<Enemy>()
    val enemyProjectiles = mutableListOf<EnemyProjectile>()
    val pickups = mutableListOf<Pickup>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val worldProps = mutableListOf<WorldProp>()

    init {
        buildWorldProps(mission.palette.motif, 4400f)
    }

    // ---------------------------------------------------------------------
    // Start / reset
    // ---------------------------------------------------------------------

    /** Legacy entry point used by early tests: starts chapter 1 from the beginning. */
    fun startNewGame() {
        startCampaign(chapterNumber = 1, checkpoint = null)
    }

    fun startCampaign(chapterNumber: Int, checkpoint: CheckpointSnapshot? = null) {
        val safeChapter = chapterNumber.coerceIn(1, RiftCampaign.CHAPTER_COUNT)
        val m = RiftCampaign.mission(safeChapter) ?: RiftCampaign.mission(1)!!
        mode = GameMode.CAMPAIGN
        chapter = safeChapter
        mission = m
        palette = m.palette
        levelLength = m.levelLength
        extractionX = m.extractionX
        scene = GameScene.DESERT_LEVEL
        paused = false
        defeatReason = ""

        val upgradedMaxHp = GameConstants.PLAYER_MAX_HP + soldierProgress.vitalityBonusHp
        val startX = (checkpoint?.x ?: 150f).coerceIn(60f, max(60f, m.arenaMaxX.takeIf { m.objectiveType == ObjectiveType.SURVIVE && it > 0f } ?: extractionX) - 120f)
        val startHp = (checkpoint?.hp ?: upgradedMaxHp).coerceIn(1, upgradedMaxHp)
        player = PlayerState(x = startX, hp = startHp, maxHp = upgradedMaxHp)
        cameraX = (startX - GameConstants.WORLD_WIDTH * 0.42f).coerceIn(0f, max(0f, levelLength - GameConstants.WORLD_WIDTH))
        score = checkpoint?.score?.coerceAtLeast(0) ?: 0
        kills = checkpoint?.kills?.coerceAtLeast(0) ?: 0
        killsAtStart = kills
        isNewRecord = false
        hpBonus = 0
        displayedHp = player.hp.toFloat()
        shakeTimer = 0f
        shakeIntensity = 0f
        screenFlashTimer = 0f
        damageTakenThisRun = 0
        surviveTimer = if (m.objectiveType == ObjectiveType.SURVIVE) m.surviveSeconds else 0f
        bossDefeated = false
        bossSpawned = false
        bossCheckpointDone = false
        portalWaveSpawned = false
        reinforcementTimer = 0f
        surviveSpawnTimer = 0f
        prevJumpPressed = false
        wave = 0
        waveBreakTimer = 0f
        survivalSeconds = 0f
        pendingSpawns.clear()
        reachedFieldLines.clear()
        pendingFieldLines.clear()
        collectedEvidence.clear()

        bullets.clear()
        enemies.clear()
        enemyProjectiles.clear()
        pickups.clear()
        particles.clear()
        floatingTexts.clear()
        buildWorldProps(m.palette.motif, levelLength)

        val isMidChapterRestart = checkpoint != null && checkpoint.x > 160f
        escort = if (m.escort) {
            val ex = if (isMidChapterRestart) startX + 90f else 330f
            EscortUnit(
                x = ex,
                y = GameConstants.GROUND_Y - 72f,
                hp = m.escortHp,
                maxHp = m.escortHp,
                goalX = extractionX,
            )
        } else null
        escortStartX = escort?.x ?: 0f

        nextCheckpointX = ((startX / GameConstants.CAMPAIGN_CHECKPOINT_STEP).toInt() + 1) * GameConstants.CAMPAIGN_CHECKPOINT_STEP
        lastCheckpoint = CheckpointSnapshot(
            chapter = safeChapter,
            x = startX,
            hp = player.hp,
            score = score,
            kills = kills,
        )
        checkpointVersion += 1

        spawnCheckpointX = max(1600f, startX + 760f)
        if (!isMidChapterRestart) {
            seedInitialEncounters(m)
        } else {
            seedEvidencePickups(m)
            seedCheckpointEncounters(m, startX)
        }

        onSoundEvent(SoundEvent.MENU_CLICK)
    }

    fun startEndless() {
        mode = GameMode.ENDLESS
        chapter = 0
        mission = RiftCampaign.mission(1)!!
        palette = StagePalettes.ENDLESS_ARENA
        levelLength = GameConstants.ENDLESS_ARENA_WIDTH
        extractionX = GameConstants.ENDLESS_ARENA_WIDTH
        scene = GameScene.DESERT_LEVEL
        paused = false
        defeatReason = ""

        val upgradedMaxHp = GameConstants.PLAYER_MAX_HP + soldierProgress.vitalityBonusHp
        player = PlayerState(x = 200f, hp = upgradedMaxHp, maxHp = upgradedMaxHp)
        cameraX = 0f
        score = 0
        kills = 0
        killsAtStart = 0
        isNewRecord = false
        hpBonus = 0
        displayedHp = player.hp.toFloat()
        shakeTimer = 0f
        shakeIntensity = 0f
        screenFlashTimer = 0f
        damageTakenThisRun = 0
        surviveTimer = 0f
        bossDefeated = false
        bossSpawned = false
        wave = 0
        waveBreakTimer = 0f
        endlessStartDelay = 1.6f
        survivalSeconds = 0f
        pendingSpawns.clear()
        reachedFieldLines.clear()
        pendingFieldLines.clear()
        collectedEvidence.clear()
        escapeEscortState()

        bullets.clear()
        enemies.clear()
        enemyProjectiles.clear()
        pickups.clear()
        particles.clear()
        floatingTexts.clear()
        buildWorldProps(StageMotif.RIFT, levelLength)
        lastCheckpoint = null
        onSoundEvent(SoundEvent.MENU_CLICK)
    }

    private fun escapeEscortState() {
        escort = null
        escortStartX = 0f
    }

    fun returnToMainMenu() {
        scene = GameScene.MAIN_MENU
        paused = false
        pendingSpawns.clear()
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

    /** Returns the latest safe checkpoint for the active campaign chapter. */
    fun currentCheckpoint(): CheckpointSnapshot {
        val c = lastCheckpoint
        if (c != null && c.chapter == chapter) return c
        return CheckpointSnapshot(chapter = max(1, chapter), x = 150f, hp = player.maxHp, score = 0, kills = 0)
    }

    // ---------------------------------------------------------------------
    // World construction and spawning
    // ---------------------------------------------------------------------

    private fun buildWorldProps(motif: StageMotif, length: Float) {
        worldProps.clear()
        val cycle: List<PropType> = when (motif) {
            StageMotif.CITY -> listOf(PropType.LAMP_POST, PropType.BARRICADE, PropType.WRECK, PropType.WARN_SIGN, PropType.RUIN_PILLAR)
            StageMotif.INDUSTRIAL -> listOf(PropType.BARRICADE, PropType.SCRAP_CRATE, PropType.WARN_SIGN, PropType.LAMP_POST, PropType.WRECK)
            StageMotif.LAB -> listOf(PropType.CONSOLE, PropType.SCRAP_CRATE, PropType.WARN_SIGN, PropType.RUIN_PILLAR, PropType.CONSOLE)
            StageMotif.FROZEN -> listOf(PropType.ICE_SPIRE, PropType.CONSOLE, PropType.BARRICADE, PropType.WARN_SIGN, PropType.ICE_SPIRE)
            StageMotif.RUINS -> listOf(PropType.RUIN_PILLAR, PropType.WARN_SIGN, PropType.SCRAP_CRATE, PropType.BARRICADE, PropType.WRECK)
            StageMotif.RIFT -> listOf(PropType.RIFT_CRYSTAL, PropType.RUIN_PILLAR, PropType.WRECK, PropType.WARN_SIGN, PropType.RIFT_CRYSTAL)
        }
        var x = 240f
        var idx = 0
        while (x < length - 120f) {
            worldProps.add(WorldProp(x = x, type = cycle[idx % cycle.size], scale = if (idx % 3 == 0) 1.12f else 0.96f))
            x += 290f + (idx % 4) * 24f
            idx++
        }
    }

    private fun seedInitialEncounters(m: CampaignMission) {
        if (m.number == 1) {
            spawnScorpion(x = 760f, patrolMin = 560f, patrolMax = 960f)
            spawnBat(x = 1040f, baseY = GameConstants.GROUND_Y - 114f)
            spawnScorpion(x = 1320f, patrolMin = 1120f, patrolMax = 1520f)
            spawnBat(x = 1560f, baseY = GameConstants.GROUND_Y - 134f)
            spawnPickup(PickupType.RIFT_SHARD, x = 910f, y = GameConstants.GROUND_Y - 135f)
            seedEvidencePickups(m)
            return
        }
        seedEvidencePickups(m)
        val hpScale = campaignHpScale(m)
        val dmgScale = campaignDmgScale(m)
        val speedMul = campaignSpeedMul(m)
        val types = spawnableTypes(m.mix)
        if (types.isEmpty()) return
        val count = if (m.objectiveType == ObjectiveType.SURVIVE) 1 else 3
        for (i in 0 until count) {
            val type = pickWeighted(m.mix, types)
            val x = 720f + i * 260f
            spawnScaled(type, x, hpScale, dmgScale, speedMul, 1f)
        }
    }

    private fun seedCheckpointEncounters(m: CampaignMission, startX: Float) {
        val hpScale = campaignHpScale(m)
        val dmgScale = campaignDmgScale(m)
        val speedMul = campaignSpeedMul(m)
        val types = spawnableTypes(m.mix)
        if (types.isEmpty()) return
        val count = if (m.objectiveType == ObjectiveType.BOSS) 1 else 2
        for (i in 0 until count) {
            val type = pickWeighted(m.mix, types)
            val x = (startX + 520f + i * 240f).coerceAtMost(levelLength - 220f)
            spawnScaled(type, x, hpScale, dmgScale, speedMul, 1f)
        }
    }

    private fun seedEvidencePickups(m: CampaignMission) {
        for (spot in m.evidence) {
            if (spot.id in collectedEvidence) continue
            pickups.add(
                Pickup(
                    id = nextId++,
                    type = PickupType.EVIDENCE,
                    x = spot.x.coerceIn(120f, levelLength - 140f),
                    y = GameConstants.GROUND_Y - 112f,
                    baseY = GameConstants.GROUND_Y - 112f,
                    width = 40f,
                    height = 40f,
                    tag = spot.id,
                )
            )
        }
    }

    fun spawnScorpion(x: Float, patrolMin: Float, patrolMax: Float): Enemy =
        spawnEnemy(EnemyType.SCORPION, x, patrolMin, patrolMax, 1f, 1f, 1f, 1f)

    fun spawnBat(x: Float, baseY: Float = GameConstants.GROUND_Y - 114f): Enemy {
        val minX = max(80f, x - 340f)
        val maxX = min(levelLength - 120f, x + 220f)
        return spawnEnemy(EnemyType.MUTANT_BAT, x, minX, maxX, 1f, 1f, 1f, 1f, baseY = baseY)
    }

    /** Spawns one enemy of [type] with difficulty scaling. Used by campaign waves and Endless. */
    fun spawnScaled(
        type: EnemyType,
        x: Float,
        hpScale: Float,
        dmgScale: Float,
        speedMul: Float,
        scoreMul: Float,
        patrolMinOverride: Float? = null,
        patrolMaxOverride: Float? = null,
        baseY: Float? = null,
    ): Enemy {
        val halfSpan = when (type) {
            EnemyType.SPITTER -> 320f
            EnemyType.ELITE -> 300f
            EnemyType.BOSS -> 560f
            else -> 240f
        }
        val minX = patrolMinOverride ?: max(60f, x - halfSpan)
        val maxX = patrolMaxOverride ?: min(levelLength - 120f, x + halfSpan)
        return spawnEnemy(type, x, minX, maxX, hpScale, dmgScale, speedMul, scoreMul, baseY)
    }

    private fun spawnEnemy(
        type: EnemyType,
        x: Float,
        patrolMin: Float,
        patrolMax: Float,
        hpScale: Float,
        dmgScale: Float,
        speedMul: Float,
        scoreMul: Float,
        baseY: Float? = null,
    ): Enemy {
        val w: Float
        val h: Float
        val baseHp: Int
        val baseDamage: Int
        val baseScore: Int
        val armor: Int
        val isBoss: Boolean
        val isElite: Boolean
        val defaultSpeed: Float
        when (type) {
            EnemyType.SCORPION -> { w = GameConstants.SCORPION_W; h = GameConstants.SCORPION_H; baseHp = GameConstants.SCORPION_HP; baseDamage = GameConstants.SCORPION_DAMAGE; baseScore = GameConstants.SCORPION_SCORE; armor = 0; isBoss = false; isElite = false; defaultSpeed = -95f }
            EnemyType.MUTANT_BAT -> { w = GameConstants.BAT_W; h = GameConstants.BAT_H; baseHp = GameConstants.BAT_HP; baseDamage = GameConstants.BAT_DAMAGE; baseScore = GameConstants.BAT_SCORE; armor = 0; isBoss = false; isElite = false; defaultSpeed = -135f }
            EnemyType.STALKER -> { w = GameConstants.STALKER_W; h = GameConstants.STALKER_H; baseHp = GameConstants.STALKER_HP; baseDamage = GameConstants.STALKER_DAMAGE; baseScore = GameConstants.STALKER_SCORE; armor = 0; isBoss = false; isElite = false; defaultSpeed = -150f }
            EnemyType.BRUTE -> { w = GameConstants.BRUTE_W; h = GameConstants.BRUTE_H; baseHp = GameConstants.BRUTE_HP + (if (hpScale > 1.4f) 2 else 0); baseDamage = GameConstants.BRUTE_DAMAGE; baseScore = GameConstants.BRUTE_SCORE; armor = GameConstants.BRUTE_ARMOR; isBoss = false; isElite = false; defaultSpeed = -72f }
            EnemyType.SPITTER -> { w = GameConstants.SPITTER_W; h = GameConstants.SPITTER_H; baseHp = GameConstants.SPITTER_HP; baseDamage = GameConstants.SPITTER_DAMAGE; baseScore = GameConstants.SPITTER_SCORE; armor = 0; isBoss = false; isElite = false; defaultSpeed = -60f }
            EnemyType.ELITE -> { w = GameConstants.ELITE_W; h = GameConstants.ELITE_H; baseHp = GameConstants.ELITE_HP; baseDamage = GameConstants.ELITE_DAMAGE; baseScore = GameConstants.ELITE_SCORE; armor = GameConstants.ELITE_ARMOR; isBoss = false; isElite = true; defaultSpeed = -120f }
            EnemyType.BOSS -> { w = GameConstants.BOSS_W; h = GameConstants.BOSS_H; baseHp = GameConstants.BOSS_HP; baseDamage = GameConstants.BOSS_DAMAGE; baseScore = GameConstants.BOSS_SCORE; armor = GameConstants.BOSS_ARMOR; isBoss = true; isElite = false; defaultSpeed = -84f }
        }
        val scaledHp = max(1, ceil(baseHp * hpScale).toInt())
        val scaledDamage = max(1, (baseDamage * dmgScale).roundToInt())
        val scaledScore = max(1, (baseScore * scoreMul).roundToInt())
        val isFlying = type == EnemyType.MUTANT_BAT
        val y = baseY ?: (if (isFlying) GameConstants.GROUND_Y - 114f else GameConstants.GROUND_Y - h)
        val e = Enemy(
            id = nextId++,
            type = type,
            x = x.coerceIn(40f, max(40f, levelLength - w - 40f)),
            y = y,
            baseY = y,
            vx = defaultSpeed * speedMul,
            width = w,
            height = h,
            hp = scaledHp,
            maxHp = scaledHp,
            damage = scaledDamage,
            scoreReward = scaledScore,
            patrolMinX = patrolMin.coerceIn(40f, max(40f, levelLength - w - 40f)),
            patrolMaxX = patrolMax.coerceIn(patrolMin + 20f, max(40f, levelLength - w - 40f)),
            facingRight = false,
            animTime = random.nextFloat() * 6f,
            attackCooldown = if (type == EnemyType.SPITTER || type == EnemyType.ELITE || type == EnemyType.BOSS) 1.2f + random.nextFloat() * 0.8f else 0f,
            armor = armor,
            speedMul = speedMul,
            isBoss = isBoss,
            elite = isElite,
        )
        enemies.add(e)
        return e
    }

    fun spawnPickup(type: PickupType, x: Float, y: Float, tag: String = ""): Pickup {
        val p = Pickup(id = nextId++, type = type, x = x, y = y, baseY = y, tag = tag)
        pickups.add(p)
        return p
    }

    private fun campaignHpScale(m: CampaignMission): Float = 1f + max(0, m.threatLevel - 1) * 0.05f
    private fun campaignDmgScale(m: CampaignMission): Float = 1f + max(0, m.threatLevel - 1) * 0.03f
    private fun campaignSpeedMul(m: CampaignMission): Float = min(1.22f, 1f + max(0, m.threatLevel - 1) * 0.012f)

    private fun spawnableTypes(mix: EnemyMix): List<EnemyType> = listOf(
        EnemyType.SCORPION, EnemyType.MUTANT_BAT, EnemyType.STALKER,
        EnemyType.BRUTE, EnemyType.SPITTER, EnemyType.ELITE,
    ).filter { mix.weightFor(it) > 0 }

    private fun pickWeighted(mix: EnemyMix, types: List<EnemyType>): EnemyType {
        val total = types.sumOf { mix.weightFor(it) }
        if (total <= 0) return EnemyType.SCORPION
        var roll = random.nextInt(total)
        for (t in types) {
            roll -= mix.weightFor(t)
            if (roll < 0) return t
        }
        return types.last()
    }

    // ---------------------------------------------------------------------
    // Main update
    // ---------------------------------------------------------------------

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
        if (mode == GameMode.CAMPAIGN) {
            updateSpawning(dt)
            updateCampaignTriggers(dt)
            updateEscort(dt)
        } else {
            updateEndless(dt)
        }
        updateBullets(dt)
        updateEnemies(dt)
        updateEnemyProjectiles(dt)
        updatePickups(dt)
        updateParticles(dt)
        updateFloatingTexts(dt)
        updateCamera(dt)

        if (mode == GameMode.CAMPAIGN) checkMissionCompletion()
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
                if (defeatReason.isBlank()) defeatReason = "ELIAS VOSS DOWN"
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

        val minX = playerMinX()
        val maxX = playerMaxX(effW)
        var newX = (p.x + vx * dt).coerceIn(minX, maxX)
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
                    colorArgb = palette.groundTop,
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

    private fun playerMinX(): Float =
        if (mode == GameMode.CAMPAIGN && mission.objectiveType == ObjectiveType.SURVIVE && mission.arenaMinX > 0f) mission.arenaMinX else 20f

    private fun playerMaxX(playerWidth: Float): Float {
        val limit = if (mode == GameMode.CAMPAIGN && mission.objectiveType == ObjectiveType.SURVIVE && mission.arenaMaxX > 0f) {
            mission.arenaMaxX
        } else {
            levelLength
        }
        return max(40f, limit - playerWidth - 20f)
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
        val flashCount = if (highQuality) 5 else 2
        repeat(flashCount) {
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
            shootCooldown = (GameConstants.SHOOT_COOLDOWN * soldierProgress.cooldownMultiplier).coerceAtLeast(0.09f),
            muzzleFlashTimer = 0.08f,
            recoilTimer = 0.07f,
        )
        triggerShake(duration = 0.06f, intensity = 3.5f)
        onSoundEvent(SoundEvent.SHOOT)
    }

    // ---------------------------------------------------------------------
    // Campaign spawning and triggers
    // ---------------------------------------------------------------------

    val killsTowardQuota: Int get() = max(0, kills - killsAtStart)

    private fun updateSpawning(dt: Float) {
        val m = mission
        val hpScale = campaignHpScale(m)
        val dmgScale = campaignDmgScale(m)
        val speedMul = campaignSpeedMul(m)

        if (m.objectiveType == ObjectiveType.SURVIVE) {
            surviveTimer = max(0f, surviveTimer - dt)
            surviveSpawnTimer -= dt
            val alive = enemies.count { it.active }
            if (surviveSpawnTimer <= 0f && alive < 7) {
                surviveSpawnTimer = max(1.5f, 3.2f / m.pressure)
                val types = spawnableTypes(m.mix)
                if (types.isNotEmpty()) {
                    val count = if (random.nextFloat() < (m.pressure - 0.7f)) 2 else 1
                    repeat(count) {
                        val fromLeft = random.nextBoolean()
                        val x = if (fromLeft) cameraX - 80f else cameraX + GameConstants.WORLD_WIDTH + 80f
                        val clamped = x.coerceIn(60f, levelLength - 130f)
                        val type = pickWeighted(m.mix, types)
                        spawnScaled(type, clamped, hpScale, dmgScale, speedMul, 1f, patrolMinOverride = 50f, patrolMaxOverride = levelLength - 120f)
                    }
                }
            }
            return
        }

        // Progressive encounters ahead of the player, like the original desert stage.
        val spawnLimit = if (m.objectiveType == ObjectiveType.BOSS) extractionX - 780f else extractionX - 420f
        while (spawnCheckpointX < spawnLimit && player.x + GameConstants.WORLD_WIDTH * 0.9f >= spawnCheckpointX) {
            val sx = spawnCheckpointX
            val types = spawnableTypes(m.mix)
            if (types.isNotEmpty()) {
                val type = pickWeighted(m.mix, types)
                spawnScaled(type, sx, hpScale, dmgScale, speedMul, 1f)
                if (random.nextFloat() < min(0.8f, 0.45f * m.pressure)) {
                    val second = pickWeighted(m.mix, types)
                    val secondX = sx + 170f
                    val batY = if (second == EnemyType.MUTANT_BAT) {
                        if (random.nextBoolean()) GameConstants.GROUND_Y - 114f else GameConstants.GROUND_Y - 142f
                    } else null
                    spawnScaled(second, secondX, hpScale, dmgScale, speedMul, 1f, baseY = batY)
                }
            }
            if (random.nextFloat() < 0.32f) {
                spawnPickup(
                    type = if (player.hp < player.maxHp * 0.65f) PickupType.MEDKIT else PickupType.RIFT_SHARD,
                    x = sx + 80f,
                    y = GameConstants.GROUND_Y - 105f,
                )
            }
            spawnCheckpointX += (520f + random.nextFloat() * 110f) / m.pressure.coerceAtLeast(0.6f)
        }

        // Extraction wave for reach/eliminate/escort chapters.
        if (!portalWaveSpawned && m.objectiveType != ObjectiveType.BOSS && player.x >= extractionX - 960f) {
            portalWaveSpawned = true
            val types = spawnableTypes(m.mix)
            if (types.isNotEmpty()) {
                repeat(3) { i ->
                    val type = pickWeighted(m.mix, types)
                    val bx = extractionX - 310f - i * 120f
                    val batY = if (type == EnemyType.MUTANT_BAT) GameConstants.GROUND_Y - 114f - i * 16f else null
                    spawnScaled(type, bx, hpScale, dmgScale, speedMul, 1f, baseY = batY)
                }
            }
        }

        // BOSS chapter: spawn the named boss when the player enters the arena.
        if (m.objectiveType == ObjectiveType.BOSS && !bossSpawned && player.alive && player.x >= extractionX - 580f) {
            bossSpawned = true
            val bossHpScale = if (m.bossHp > 0) m.bossHp / GameConstants.BOSS_HP.toFloat()
                else 1f + (m.threatLevel - 1) * 0.012f
            val boss = spawnScaled(
                EnemyType.BOSS,
                extractionX - 140f,
                hpScale = bossHpScale,
                dmgScale = dmgScale,
                speedMul = speedMul,
                scoreMul = 1f,
                patrolMinOverride = extractionX - 660f,
                patrolMaxOverride = extractionX - GameConstants.BOSS_W - 30f,
            )
            bossSpawned = boss.isBoss
            spawnScaled(EnemyType.BRUTE, extractionX - 420f, hpScale, dmgScale, speedMul, 1f)
            bossSpawned = true
            screenFlashTimer = 0.3f
            screenFlashColorArgb = 0x66FF5A36
            triggerShake(duration = 0.4f, intensity = 12f)
            floatingTexts.add(
                FloatingText(boss.centerX, boss.y - 16f, -30f, m.bossName, 1.6f, 1.6f, 0xFFFF5A36)
            )
            onSoundEvent(SoundEvent.BOSS_ROAR)
        }

        // ELIMINATE chapter: keep reinforcements coming if the quota is not met at extraction.
        if (m.objectiveType == ObjectiveType.ELIMINATE && killsTowardQuota < m.killQuota &&
            player.x >= extractionX - 520f && enemies.count { it.active } < 4
        ) {
            reinforcementTimer -= dt
            if (reinforcementTimer <= 0f) {
                reinforcementTimer = 1.3f
                val types = spawnableTypes(m.mix)
                if (types.isNotEmpty()) {
                    val type = pickWeighted(m.mix, types)
                    val x = max(120f, player.x - 300f - random.nextFloat() * 140f)
                    spawnScaled(type, x, hpScale, dmgScale, speedMul, 1f, patrolMinOverride = 60f, patrolMaxOverride = extractionX + 20f)
                }
            }
        }

        // ESCORT chapter: waves pressure the convoy from ahead and behind.
        if (m.objectiveType == ObjectiveType.ESCORT && escort != null && escort!!.active && player.alive) {
            reinforcementTimer -= dt
            if (reinforcementTimer <= 0f && enemies.count { it.active } < 6) {
                reinforcementTimer = max(2.2f, 4.0f / m.pressure)
                val types = spawnableTypes(m.mix)
                if (types.isNotEmpty()) {
                    val type = pickWeighted(m.mix, types)
                    val ahead = random.nextFloat() < 0.65f
                    val x = if (ahead) min(extractionX, escort!!.x + 520f + random.nextFloat() * 220f) else max(80f, escort!!.x - 380f)
                    val batY = if (type == EnemyType.MUTANT_BAT) GameConstants.GROUND_Y - 130f else null
                    spawnScaled(type, x, hpScale, dmgScale, speedMul, 1f, baseY = batY)
                }
            }
        }
    }

    private fun updateCampaignTriggers(dt: Float) {
        val m = mission
        // Field radio lines trigger once as the player advances.
        m.fieldDialogue.forEachIndexed { idx, field ->
            if (idx !in reachedFieldLines && player.x >= field.atX) {
                reachedFieldLines.add(idx)
                pendingFieldLines.addLast(field.line)
                onSoundEvent(SoundEvent.RADIO_BEEP)
            }
        }

        // Safe checkpoints along the route. Restoring returns to these points, never mid-combat.
        if (player.alive && m.objectiveType != ObjectiveType.SURVIVE && m.objectiveType != ObjectiveType.ESCORT) {
            val limit = extractionX - if (m.objectiveType == ObjectiveType.BOSS) 620f else 500f
            if (player.x >= nextCheckpointX && nextCheckpointX <= limit) {
                recordCheckpoint(nextCheckpointX)
                nextCheckpointX += GameConstants.CAMPAIGN_CHECKPOINT_STEP
            }
        }
        if (m.objectiveType == ObjectiveType.BOSS && !bossCheckpointDone && player.alive && player.x >= extractionX - 660f) {
            bossCheckpointDone = true
            recordCheckpoint(player.x)
        }
        if (m.objectiveType == ObjectiveType.ESCORT && escort != null && player.alive) {
            var advanced = false
            while (escort!!.x >= nextCheckpointX && nextCheckpointX <= extractionX - 500f) {
                advanced = true
                nextCheckpointX += GameConstants.CAMPAIGN_CHECKPOINT_STEP
            }
            if (advanced) recordCheckpoint(escort!!.x)
        }
    }

    private fun recordCheckpoint(x: Float) {
        val prev = lastCheckpoint
        if (prev != null && prev.chapter == chapter && prev.x >= x) return
        lastCheckpoint = CheckpointSnapshot(
            chapter = chapter,
            x = x,
            hp = player.hp,
            score = score,
            kills = kills,
        )
        checkpointVersion += 1
        floatingTexts.add(FloatingText(player.centerX, player.y - 16f, -40f, "CHECKPOINT", 1.1f, 1.1f, 0xFF24F0FF))
        onSoundEvent(SoundEvent.CHECKPOINT)
    }

    private fun checkMissionCompletion() {
        if (!player.alive) return
        val m = mission
        when (m.objectiveType) {
            ObjectiveType.REACH -> {
                if (player.x + player.width >= extractionX - 24f) triggerVictory()
            }
            ObjectiveType.ELIMINATE -> {
                if (killsTowardQuota >= m.killQuota && player.x + player.width >= extractionX - 24f) triggerVictory()
            }
            ObjectiveType.SURVIVE -> {
                if (surviveTimer <= 0f) triggerVictory()
            }
            ObjectiveType.BOSS -> {
                if (bossSpawned && bossDefeated) triggerVictory()
            }
            ObjectiveType.ESCORT -> {
                val e = escort
                if (e != null && e.active && e.x + e.width >= e.goalX - 16f) triggerVictory()
            }
        }
    }

    private fun updateEscort(dt: Float) {
        val e = escort ?: return
        if (!e.active || !player.alive) return
        val anyEnemyNear = enemies.any { it.active && abs(it.centerX - e.centerX) < 150f }
        val playerBehind = player.x < e.x - 110f
        val canMove = !anyEnemyNear && !playerBehind && e.x < e.goalX
        val nx = if (canMove) (e.x + 66f * dt).coerceAtMost(e.goalX) else e.x
        val anim = e.animTime + dt
        val flash = max(0f, e.hitFlashTimer - dt)
        escort = e.copy(x = nx, y = GameConstants.GROUND_Y - e.height, animTime = anim, hitFlashTimer = flash, moving = canMove)
        if (canMove && random.nextFloat() < dt * 6f) {
            spawnDustBurst(nx + 8f, GameConstants.GROUND_Y, 1)
        }
    }

    private fun damageEscort(amount: Int, sourceX: Float) {
        val e = escort ?: return
        if (!e.active || amount <= 0) return
        val newHp = max(0, e.hp - amount)
        escort = e.copy(hp = newHp, hitFlashTimer = 0.15f, active = newHp > 0)
        spawnImpactSparks(e.centerX, e.centerY, 0xFFFFB627, 5)
        onSoundEvent(SoundEvent.ESCORT_ALERT)
        triggerShake(duration = 0.1f, intensity = 5f)
        if (newHp <= 0) {
            spawnExplosion(e.centerX, e.centerY, 0xFFFF5A36)
            defeatReason = "THE CONVOY WAS LOST"
            screenFlashTimer = 0.25f
            screenFlashColorArgb = 0x99D92B4B
            if (player.alive) {
                player = player.copy(hp = 0, alive = false, deathTimer = 0f, animState = PlayerAnimState.DEAD)
            }
            onSoundEvent(SoundEvent.GAME_OVER)
        }
    }

    // ---------------------------------------------------------------------
    // Endless Survival
    // ---------------------------------------------------------------------

    private fun endlessHpScale(w: Int): Float = 1f + w * 0.07f
    private fun endlessDmgScale(w: Int): Float = 1f + w * 0.03f
    private fun endlessSpeedMul(w: Int): Float = min(1.35f, 1f + w * 0.015f)
    private fun endlessScoreMul(w: Int): Float = 1f + w * 0.15f

    private fun updateEndless(dt: Float) {
        if (!player.alive) return
        survivalSeconds += dt
        if (endlessStartDelay > 0f) {
            endlessStartDelay -= dt
            if (endlessStartDelay <= 0f) startNextWave()
            return
        }
        if (pendingSpawns.isNotEmpty()) {
            val spawnList = pendingSpawns
            val it = spawnList.listIterator()
            while (it.hasNext()) {
                val p = it.next()
                val remaining = p.delay - dt
                if (remaining <= 0f) {
                    it.remove()
                    spawnEndlessEnemy(p)
                } else {
                    it.set(p.copy(delay = remaining))
                }
            }
        }
        if (waveBreakTimer > 0f) {
            waveBreakTimer -= dt
            if (waveBreakTimer <= 0f) startNextWave()
        } else if (enemies.none { it.active } && pendingSpawns.isEmpty()) {
            waveBreakTimer = GameConstants.ENDLESS_WAVE_BREAK
            if (wave > 0) {
                floatingTexts.add(FloatingText(player.centerX, player.y - 24f, -20f, "WAVE $wave CLEAR", 1.2f, 1.2f, 0xFF24F0FF))
            }
        }
    }

    private fun startNextWave() {
        wave += 1
        val w = wave
        val pool = mutableListOf(EnemyType.SCORPION)
        if (w >= 2) pool.add(EnemyType.MUTANT_BAT)
        if (w >= 3) pool.add(EnemyType.STALKER)
        if (w >= 4) pool.add(EnemyType.SPITTER)
        if (w >= 6) pool.add(EnemyType.BRUTE)
        if (w >= 8) pool.add(EnemyType.ELITE)
        val count = min(10, 2 + w / 2)
        var delay = 0.2f
        repeat(count) {
            val type = pool[random.nextInt(pool.size)]
            pendingSpawns.add(PendingSpawn(delay, type, random.nextInt(2)))
            delay += max(0.18f, 0.42f - w * 0.01f)
        }
        if (w % 5 == 0) {
            pendingSpawns.add(PendingSpawn(delay + 0.4f, EnemyType.BOSS, 1))
        }
        onSoundEvent(SoundEvent.WAVE_START)
        floatingTexts.add(FloatingText(player.centerX, player.y - 24f, -24f, "WAVE $w", 1.2f, 1.2f, 0xFFFFE066))
    }

    private fun spawnEndlessEnemy(p: PendingSpawn) {
        val w = max(1, wave)
        val hpScale = endlessHpScale(w)
        val dmgScale = endlessDmgScale(w)
        val speedMul = endlessSpeedMul(w)
        val scoreMul = endlessScoreMul(w)
        val maxX = levelLength - 60f
        if (p.type == EnemyType.BOSS) {
            spawnScaled(
                type = EnemyType.BOSS,
                x = levelLength - GameConstants.BOSS_W - 80f,
                hpScale = 1.15f + w * 0.05f,
                dmgScale = dmgScale,
                speedMul = speedMul,
                scoreMul = scoreMul,
                patrolMinOverride = 280f,
                patrolMaxOverride = levelLength - GameConstants.BOSS_W - 60f,
            )
            screenFlashTimer = 0.25f
            screenFlashColorArgb = 0x66FF5A36
            triggerShake(duration = 0.35f, intensity = 11f)
            onSoundEvent(SoundEvent.BOSS_ROAR)
        } else {
            val x = if (p.side == 0) 40f else maxX - 200f
            val batY = if (p.type == EnemyType.MUTANT_BAT) {
                if (random.nextBoolean()) GameConstants.GROUND_Y - 114f else GameConstants.GROUND_Y - 148f
            } else null
            spawnScaled(
                type = p.type,
                x = x,
                hpScale = hpScale,
                dmgScale = dmgScale,
                speedMul = speedMul,
                scoreMul = scoreMul,
                patrolMinOverride = 40f,
                patrolMaxOverride = maxX - 60f,
                baseY = batY,
            )
        }
    }

    // ---------------------------------------------------------------------
    // Bullets, enemies, projectiles, pickups, effects, HUD
    // ---------------------------------------------------------------------

    private fun updateBullets(dt: Float) {
        val it = bullets.listIterator()
        while (it.hasNext()) {
            val b = it.next()
            val nx = b.x + b.vx * dt
            val outOfBounds = nx < cameraX - 80f ||
                nx > cameraX + GameConstants.WORLD_WIDTH + 80f ||
                nx < 0f || nx > levelLength ||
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
        val effective = max(1, damage - e.armor)
        val newHp = e.hp - effective
        val sparkColor = when (e.type) {
            EnemyType.SCORPION -> 0xFF5CFF5C
            EnemyType.MUTANT_BAT -> 0xFFD06EFF
            EnemyType.STALKER -> 0xFFFFB627
            EnemyType.BRUTE -> 0xFFFF8A3D
            EnemyType.SPITTER -> 0xFFB8FF5C
            EnemyType.ELITE -> 0xFFFF5A36
            EnemyType.BOSS -> 0xFFFF5A36
        }
        spawnImpactSparks(e.centerX, e.centerY, sparkColor, if (highQuality) 7 else 3)

        if (newHp <= 0) {
            enemies[index] = e.copy(hp = 0, active = false)
            kills += 1
            score += e.scoreReward
            updateHighScoreLive()
            spawnExplosion(e.centerX, e.centerY, sparkColor)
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
            if (e.isBoss) {
                bossDefeated = true
                screenFlashTimer = 0.35f
                screenFlashColorArgb = 0x88FFF1A8
                triggerShake(duration = 0.5f, intensity = 16f)
                // Boss drops a guaranteed medkit so the next chapter starts healthy.
                spawnPickup(PickupType.MEDKIT, x = e.centerX - 18f, y = GameConstants.GROUND_Y - 60f)
                onSoundEvent(SoundEvent.BOSS_ROAR)
            } else {
                val roll = random.nextFloat()
                if (roll < 0.22f) {
                    spawnPickup(
                        type = if (player.hp < player.maxHp * 0.7f) PickupType.MEDKIT else PickupType.RIFT_SHARD,
                        x = e.centerX - 18f,
                        y = min(GameConstants.GROUND_Y - 56f, e.centerY),
                    )
                }
                triggerShake(duration = 0.14f, intensity = 7.5f)
            }
            onSoundEvent(SoundEvent.ENEMY_DEATH)
        } else {
            val knockStrength = if (e.type == EnemyType.BRUTE || e.isBoss) 4f else 18f
            val knock = if (knockRight) knockStrength else -knockStrength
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
            var atkCd = max(0f, e.attackCooldown - dt)
            val sp = e.speedMul
            val escortUnit = escort?.takeIf { mode == GameMode.CAMPAIGN && it.active }
            val escortActive = escortUnit != null && escortUnit.active && escortUnit.hp > 0
            val distPlayer = player.centerX - e.centerX
            val absDistPlayer = abs(distPlayer)
            val distEscort = if (escortActive) escortUnit!!.centerX - e.centerX else 0f
            val absDistEscort = abs(distEscort)

            // Enemies near the convoy switch to it. That is what makes escort chapters tense.
            val targetEscort = escortActive && player.alive && absDistEscort < 220f && absDistEscort < absDistPlayer
            val targetIsPlayer = player.alive && !targetEscort
            val targetX = if (targetEscort) escortUnit!!.centerX else player.centerX
            val targetY = if (targetEscort) escortUnit!!.centerY else player.centerY
            val distToTarget = targetX - e.centerX
            val absDist = abs(distToTarget)
            val anyTarget = targetIsPlayer || (targetEscort && player.alive)

            var vx = e.vx
            var nx = e.x
            var ny = e.y
            var facingRight = e.facingRight
            var nextLungeCd = lungeCd
            val enraged = e.isBoss && e.hp <= e.maxHp / 2

            when (e.type) {
                EnemyType.SCORPION -> {
                    val baseSpeed = 95f * sp
                    if (anyTarget && absDist < 360f && abs(player.centerY - e.centerY) < 170f) {
                        val chaseDir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = chaseDir > 0f
                        val lungeMult = if (absDist < 220f && nextLungeCd <= 0f) {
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
                    val flySpeed = 145f * sp
                    if (anyTarget && absDist < 420f) {
                        facingRight = distToTarget >= 0f
                        vx = if (distToTarget >= 0f) flySpeed else -flySpeed
                    } else {
                        if (nx <= e.patrolMinX) {
                            vx = flySpeed * 0.85f
                            facingRight = true
                        } else if (nx >= e.patrolMaxX) {
                            vx = -flySpeed * 0.85f
                            facingRight = false
                        }
                    }
                    nx = (nx + vx * dt).coerceIn(60f, levelLength - e.width - 60f)
                    val bob = sin(animTime * 4.8f) * 14f
                    ny = e.baseY + bob
                }

                EnemyType.STALKER -> {
                    val baseSpeed = 150f * sp
                    if (anyTarget && absDist < 560f) {
                        val chaseDir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = chaseDir > 0f
                        vx = if (nextLungeCd > 0.55f && absDist < 130f) {
                            // Brief hit-and-run hop back after a bite.
                            -chaseDir * 185f * sp
                        } else {
                            chaseDir * baseSpeed * (if (absDist < 180f) 1.65f else 1.25f)
                        }
                        if (absDist < 70f && nextLungeCd <= 0f) nextLungeCd = 0.95f
                    } else {
                        if (nx <= e.patrolMinX) { vx = baseSpeed * 0.7f; facingRight = true }
                        else if (nx >= e.patrolMaxX) { vx = -baseSpeed * 0.7f; facingRight = false }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                }

                EnemyType.BRUTE -> {
                    val baseSpeed = 74f * sp
                    if (anyTarget && absDist < 540f) {
                        val chaseDir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = chaseDir > 0f
                        vx = chaseDir * baseSpeed * 1.20f
                    } else {
                        if (nx <= e.patrolMinX) { vx = baseSpeed; facingRight = true }
                        else if (nx >= e.patrolMaxX) { vx = -baseSpeed; facingRight = false }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                }

                EnemyType.SPITTER -> {
                    val keepSpeed = 108f * sp
                    if (anyTarget) {
                        val dir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = dir > 0f
                        vx = when {
                            absDist < 250f -> -dir * keepSpeed
                            absDist > 470f -> dir * keepSpeed * 0.8f
                            else -> 0f
                        }
                        if (atkCd <= 0f && absDist < 660f) {
                            fireEnemyBolt(
                                x = e.centerX + dir * 26f,
                                y = e.centerY - 18f,
                                targetX = targetX,
                                targetY = targetY,
                                speed = 330f,
                                damage = max(1, (GameConstants.SPITTER_BOLT_DAMAGE * campaignDmgScale(mission)).roundToInt()),
                                colorArgb = 0xFFB8FF5C,
                            )
                            atkCd = 2.2f
                            onSoundEvent(SoundEvent.ENEMY_SHOOT)
                        }
                    } else {
                        if (nx <= e.patrolMinX) { vx = keepSpeed * 0.6f; facingRight = true }
                        else if (nx >= e.patrolMaxX) { vx = -keepSpeed * 0.6f; facingRight = false }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                }

                EnemyType.ELITE -> {
                    val baseSpeed = 140f * sp
                    if (anyTarget && absDist < 640f) {
                        val dir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = dir > 0f
                        vx = dir * baseSpeed * (if (absDist < 190f) 1.6f else 1f)
                        if (atkCd <= 0f && absDist in 140f..600f) {
                            val dmg = max(1, (GameConstants.ELITE_BOLT_DAMAGE * campaignDmgScale(mission)).roundToInt())
                            listOf(-0.17f, 0f, 0.17f).forEach { offset ->
                                fireEnemyBolt(
                                    x = e.centerX + dir * 30f,
                                    y = e.centerY - 20f,
                                    targetX = targetX,
                                    targetY = targetY,
                                    speed = 360f,
                                    damage = dmg,
                                    colorArgb = 0xFFFF8A3D,
                                    angleOffset = offset,
                                )
                            }
                            atkCd = 2.4f
                            onSoundEvent(SoundEvent.ENEMY_SHOOT)
                        }
                    } else {
                        if (nx <= e.patrolMinX) { vx = baseSpeed * 0.85f; facingRight = true }
                        else if (nx >= e.patrolMaxX) { vx = -baseSpeed * 0.85f; facingRight = false }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                }

                EnemyType.BOSS -> {
                    val baseSpeed = (if (enraged) 118f else 78f) * sp
                    if (anyTarget) {
                        val dir = if (distToTarget >= 0f) 1f else -1f
                        facingRight = dir > 0f
                        vx = if (absDist > 130f) dir * baseSpeed else 0f
                        if (atkCd <= 0f) {
                            val bolts = if (enraged) 5 else 3
                            val spread = if (enraged) 0.42f else 0.30f
                            val dmg = max(1, (GameConstants.BOSS_BOLT_DAMAGE * campaignDmgScale(mission)).roundToInt())
                            for (i in 0 until bolts) {
                                val offset = -spread + (2f * spread) * (i / (bolts - 1f))
                                fireEnemyBolt(
                                    x = e.centerX + dir * 54f,
                                    y = e.centerY - 30f,
                                    targetX = targetX,
                                    targetY = targetY,
                                    speed = 310f,
                                    damage = dmg,
                                    colorArgb = if (enraged) 0xFFFF5A36 else 0xFFFFB627,
                                    angleOffset = offset,
                                )
                            }
                            atkCd = if (enraged) 1.5f else 2.4f
                            triggerShake(duration = 0.12f, intensity = 5f)
                            onSoundEvent(SoundEvent.ENEMY_SHOOT)
                        }
                    }
                    nx = (nx + vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    ny = GameConstants.GROUND_Y - e.height
                    if (enraged && !e.enraged) {
                        floatingTexts.add(FloatingText(e.centerX, e.y - 12f, -30f, "ENRAGED", 1.1f, 1.1f, 0xFFFF5A36))
                        onSoundEvent(SoundEvent.BOSS_ROAR)
                    }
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
                attackCooldown = atkCd,
                enraged = enraged,
            )
            it.set(updated)

            // Contact collision with player (forgiving inner hitbox for a fair arcade feel)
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

            // Contact with the escort convoy damages the convoy, not the player.
            if (escortActive && updated.active) {
                val es = escortUnit!!
                if (updated.attackCooldown <= 0f && overlaps(
                        es.x + 8f, es.y + 8f, es.width - 16f, es.height - 12f,
                        updated.x + 8f, updated.y + 8f, updated.width - 16f, updated.height - 12f,
                    )
                ) {
                    damageEscort(max(4, updated.damage / 2), updated.centerX)
                    it.set(updated.copy(attackCooldown = 0.8f))
                }
            }
        }
    }

    private fun fireEnemyBolt(
        x: Float,
        y: Float,
        targetX: Float,
        targetY: Float,
        speed: Float,
        damage: Int,
        colorArgb: Long,
        angleOffset: Float = 0f,
    ) {
        val baseAngle = atan2((targetY - y).toDouble(), (targetX - x).toDouble()).toFloat()
        val angle = baseAngle + angleOffset
        enemyProjectiles.add(
            EnemyProjectile(
                id = nextId++,
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                radius = 11f,
                damage = damage,
                colorArgb = colorArgb,
            )
        )
    }

    private fun updateEnemyProjectiles(dt: Float) {
        val it = enemyProjectiles.listIterator()
        while (it.hasNext()) {
            val p = it.next()
            val life = p.life - dt
            val nx = p.x + p.vx * dt
            val ny = p.y + p.vy * dt + GameConstants.GRAVITY * p.gravityScale * dt
            if (life <= 0f || !p.active || nx < cameraX - 120f || nx > cameraX + GameConstants.WORLD_WIDTH + 120f || ny > GameConstants.GROUND_Y + 4f || ny < -60f) {
                if (ny >= GameConstants.GROUND_Y - 2f && highQuality) {
                    spawnImpactSparks(nx, GameConstants.GROUND_Y - 4f, p.colorArgb, 3)
                }
                it.remove()
                continue
            }
            val r = p.radius
            if (player.alive && overlaps(
                    player.x + 8f, player.y + 6f, player.width - 16f, player.height - 10f,
                    nx - r, ny - r, r * 2f, r * 2f,
                )
            ) {
                applyDamageToPlayer(p.damage, knockRight = p.vx > 0f)
                it.remove()
                continue
            }
            it.set(p.copy(x = nx, y = ny, life = life))
        }
    }

    fun applyDamageToPlayer(amount: Int, knockRight: Boolean) {
        if (!player.alive || player.invulnTimer > 0f || amount <= 0) return

        val newHp = max(0, player.hp - amount)
        damageTakenThisRun += player.hp - newHp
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
        spawnImpactSparks(player.centerX, player.centerY, 0xFFFF5A36, if (highQuality) 10 else 4)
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
                        val shownHeal = if (healed > 0) healed else GameConstants.PICKUP_MEDKIT_HP
                        floatingTexts.add(
                            FloatingText(updated.x + 16f, updated.y - 8f, -60f, "+${shownHeal} HP", 0.9f, 0.9f, 0xFF5CFF5C)
                        )
                        spawnImpactSparks(updated.x + 18f, updated.y + 18f, 0xFF5CFF5C, 8)
                        onSoundEvent(SoundEvent.PICKUP)
                    }
                    PickupType.RIFT_SHARD -> {
                        score += GameConstants.PICKUP_SHARD_SCORE
                        updateHighScoreLive()
                        floatingTexts.add(
                            FloatingText(updated.x + 16f, updated.y - 8f, -60f, "+${GameConstants.PICKUP_SHARD_SCORE}", 0.9f, 0.9f, 0xFF24F0FF)
                        )
                        spawnImpactSparks(updated.x + 18f, updated.y + 18f, 0xFF24F0FF, 8)
                        onSoundEvent(SoundEvent.PICKUP)
                    }
                    PickupType.EVIDENCE -> {
                        if (updated.tag.isNotEmpty()) collectedEvidence.add(updated.tag)
                        score += GameConstants.PICKUP_EVIDENCE_SCORE
                        updateHighScoreLive()
                        floatingTexts.add(
                            FloatingText(updated.x + 16f, updated.y - 8f, -60f, "EVIDENCE +${GameConstants.PICKUP_EVIDENCE_SCORE}", 1.1f, 1.1f, 0xFFFFE066)
                        )
                        spawnImpactSparks(updated.x + 20f, updated.y + 20f, 0xFFFFE066, 10)
                        onSoundEvent(SoundEvent.EVIDENCE)
                    }
                }
                it.remove()
            }
        }
    }

    private fun triggerVictory() {
        if (mode != GameMode.CAMPAIGN) return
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
        val arenaMin = if (mode == GameMode.CAMPAIGN && mission.objectiveType == ObjectiveType.SURVIVE && mission.arenaMinX > 0f) mission.arenaMinX - 100f else 0f
        val arenaMax = if (mode == GameMode.CAMPAIGN && mission.objectiveType == ObjectiveType.SURVIVE && mission.arenaMaxX > 0f) mission.arenaMaxX + 100f else levelLength
        val maxCam = max(0f, min(arenaMax, levelLength) - GameConstants.WORLD_WIDTH)
        val minCam = max(0f, min(arenaMin, maxCam))
        val target = (player.centerX + lookAhead - GameConstants.WORLD_WIDTH * 0.42f)
            .coerceIn(minCam, maxCam)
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
        if (!screenShakeEnabled) return
        shakeTimer = max(shakeTimer, duration)
        shakeIntensity = max(shakeIntensity, intensity)
    }

    private fun spawnDustBurst(x: Float, y: Float, count: Int) {
        if (!highQuality) return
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
                    colorArgb = palette.groundTop,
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
        val count = if (highQuality) 20 else 8
        repeat(count) { i ->
            val angle = (i / count.toFloat()) * Math.PI.toFloat() * 2f + (random.nextFloat() - 0.5f) * 0.3f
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
        val rank = when {
            score >= 2000 && player.hp >= 75 -> "S"
            score >= 1400 -> "A"
            score >= 800 -> "B"
            else -> "C"
        }
        if (mode == GameMode.ENDLESS) {
            val nextWaveIn = if (waveBreakTimer > 0f) ceil(waveBreakTimer).toInt() else 0
            val waveActive = wave > 0 && waveBreakTimer <= 0f && (endlessStartDelay <= 0f)
            val boss = enemies.firstOrNull { it.isBoss && it.active }
            val progress = if (waveBreakTimer > 0f) 1f - (waveBreakTimer / GameConstants.ENDLESS_WAVE_BREAK) else 1f
            return GameHudSnapshot(
                scene = scene,
                mode = mode,
                paused = paused,
                hp = player.hp,
                maxHp = player.maxHp,
                displayedHp = displayedHp,
                score = score,
                highScore = highScore,
                isNewRecord = isNewRecord,
                kills = kills,
                progress = progress.coerceIn(0f, 1f),
                finalRank = rank,
                muted = muted,
                waveWarning = waveBreakTimer > 0f && wave > 0,
                enemyCount = enemies.size,
                chapterNumber = 0,
                chapterTitle = "ENDLESS SURVIVAL",
                objectiveLabel = "SURVIVE",
                objectiveDetail = when {
                    endlessStartDelay > 0f -> "INCOMING..."
                    waveBreakTimer > 0f && wave > 0 -> "NEXT WAVE IN ${nextWaveIn}s"
                    waveActive -> "WAVE $wave — ${enemies.count { it.active }} HOSTILES"
                    else -> "STAND BY"
                },
                objectiveProgress = progress.coerceIn(0f, 1f),
                objectiveComplete = false,
                bossVisible = boss != null,
                bossName = if (boss != null) "RIFT WARDEN" else "",
                bossHp = boss?.hp ?: 0,
                bossMaxHp = boss?.maxHp ?: 0,
                wave = wave,
                waveBreak = waveBreakTimer > 0f,
                survivalSeconds = survivalSeconds,
            )
        }
        val m = mission
        val progress: Float
        val objectiveDetail: String
        val objectiveComplete: Boolean
        when (m.objectiveType) {
            ObjectiveType.REACH -> {
                progress = (player.x / extractionX).coerceIn(0f, 1f)
                val meters = ((extractionX - player.x).coerceAtLeast(0f) / 16f).toInt()
                objectiveDetail = "${meters}M TO EXTRACTION"
                objectiveComplete = player.x + player.width >= extractionX - 24f
            }
            ObjectiveType.ELIMINATE -> {
                val q = max(1, m.killQuota)
                progress = (killsTowardQuota.toFloat() / q).coerceIn(0f, 1f)
                objectiveDetail = if (killsTowardQuota >= q) "HOSTILES ${q}/${q} — REACH EXTRACTION" else "HOSTILES ${killsTowardQuota}/$q"
                objectiveComplete = killsTowardQuota >= q
            }
            ObjectiveType.SURVIVE -> {
                progress = if (m.surviveSeconds > 0f) (1f - surviveTimer / m.surviveSeconds).coerceIn(0f, 1f) else 1f
                objectiveDetail = "HOLD ${ceil(surviveTimer).coerceAtLeast(0f).toInt()}s"
                objectiveComplete = surviveTimer <= 0f
            }
            ObjectiveType.BOSS -> {
                val boss = enemies.firstOrNull { it.isBoss && it.active }
                progress = when {
                    bossDefeated -> 1f
                    boss != null -> (1f - boss.hp / boss.maxHp.toFloat()).coerceIn(0f, 1f)
                    else -> (player.x / max(1f, extractionX - 580f)).coerceIn(0f, 1f)
                }
                objectiveDetail = when {
                    bossDefeated -> "TARGET DESTROYED"
                    boss != null -> "DESTROY ${m.bossName}"
                    else -> "ADVANCE TO THE ARENA"
                }
                objectiveComplete = bossDefeated
            }
            ObjectiveType.ESCORT -> {
                val e = escort
                val span = max(1f, extractionX - escortStartX)
                progress = if (e != null) ((e.x - escortStartX) / span).coerceIn(0f, 1f) else 0f
                objectiveDetail = if (e != null) "CONVOY HP ${e.hp}/${e.maxHp}" else "CONVOY LOST"
                objectiveComplete = e != null && e.active && e.x + e.width >= e.goalX - 16f
            }
        }
        val boss = enemies.firstOrNull { it.isBoss && it.active }
        return GameHudSnapshot(
            scene = scene,
            mode = mode,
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
            waveWarning = portalWaveSpawned && player.x < extractionX - 180f,
            enemyCount = enemies.size,
            distanceMeters = ((extractionX - player.x).coerceAtLeast(0f) / 16f).toInt(),
            chapterNumber = chapter,
            chapterTitle = m.title,
            objectiveLabel = when (m.objectiveType) {
                ObjectiveType.REACH -> "REACH EXTRACTION"
                ObjectiveType.ELIMINATE -> "ELIMINATE HOSTILES"
                ObjectiveType.SURVIVE -> "HOLD THE LINE"
                ObjectiveType.BOSS -> "DESTROY TARGET"
                ObjectiveType.ESCORT -> "PROTECT THE CONVOY"
            },
            objectiveDetail = objectiveDetail,
            objectiveProgress = progress,
            objectiveComplete = objectiveComplete,
            bossVisible = boss != null,
            bossName = if (boss != null) m.bossName else "",
            bossHp = boss?.hp ?: 0,
            bossMaxHp = boss?.maxHp ?: 0,
            killsRequired = m.killQuota,
            showEscort = escort != null && escort!!.active,
            escortHp = escort?.hp ?: 0,
            escortMaxHp = escort?.maxHp ?: 0,
            checkpointX = lastCheckpoint?.x ?: 0f,
            checkpointReached = lastCheckpoint != null,
        )
    }

    private fun overlaps(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float,
    ): Boolean = ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
}
