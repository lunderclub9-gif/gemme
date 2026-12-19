package com.example.game

object GameConstants {
    const val WORLD_WIDTH = 1280f
    const val WORLD_HEIGHT = 720f
    const val GROUND_Y = 548f
    const val LEVEL_LENGTH = 4400f
    const val PORTAL_X = LEVEL_LENGTH - 180f

    const val PLAYER_STAND_W = 48f
    const val PLAYER_STAND_H = 84f
    const val PLAYER_CROUCH_W = 54f
    const val PLAYER_CROUCH_H = 50f

    const val PLAYER_MOVE_SPEED = 360f
    const val PLAYER_ACCEL = 2600f
    const val PLAYER_DECEL = 2800f
    const val GRAVITY = 2100f
    const val JUMP_VELOCITY = -780f
    const val COYOTE_TIME = 0.12f
    const val JUMP_BUFFER_TIME = 0.12f

    const val PLAYER_MAX_HP = 100
    const val PLAYER_INVULN_TIME = 1.0f
    const val PLAYER_DEATH_DELAY = 0.85f

    const val SHOOT_COOLDOWN = 0.21f
    const val BULLET_SPEED = 980f
    const val BULLET_W = 24f
    const val BULLET_H = 10f
    const val BULLET_RANGE = 880f
    const val BULLET_DAMAGE = 1

    const val SCORPION_W = 86f
    const val SCORPION_H = 54f
    const val SCORPION_HP = 3
    const val SCORPION_DAMAGE = 20
    const val SCORPION_SCORE = 150

    const val BAT_W = 70f
    const val BAT_H = 46f
    const val BAT_HP = 2
    const val BAT_DAMAGE = 15
    const val BAT_SCORE = 200

    const val STALKER_W = 78f
    const val STALKER_H = 48f
    const val STALKER_HP = 3
    const val STALKER_DAMAGE = 14
    const val STALKER_SCORE = 220

    const val BRUTE_W = 96f
    const val BRUTE_H = 92f
    const val BRUTE_HP = 9
    const val BRUTE_ARMOR = 1
    const val BRUTE_DAMAGE = 28
    const val BRUTE_SCORE = 400

    const val SPITTER_W = 72f
    const val SPITTER_H = 74f
    const val SPITTER_HP = 3
    const val SPITTER_DAMAGE = 8
    const val SPITTER_SCORE = 300
    const val SPITTER_BOLT_DAMAGE = 14

    const val ELITE_W = 92f
    const val ELITE_H = 96f
    const val ELITE_HP = 14
    const val ELITE_ARMOR = 1
    const val ELITE_DAMAGE = 30
    const val ELITE_SCORE = 700
    const val ELITE_BOLT_DAMAGE = 16

    const val BOSS_W = 172f
    const val BOSS_H = 168f
    const val BOSS_HP = 42
    const val BOSS_ARMOR = 1
    const val BOSS_DAMAGE = 34
    const val BOSS_SCORE = 3000
    const val BOSS_BOLT_DAMAGE = 18

    const val PICKUP_MEDKIT_HP = 25
    const val PICKUP_SHARD_SCORE = 100
    const val PICKUP_EVIDENCE_SCORE = 250

    // Checkpoint spacing along a campaign stage.
    const val CAMPAIGN_CHECKPOINT_STEP = 760f
    // Endless arena half-width is the full virtual screen.
    const val ENDLESS_ARENA_WIDTH = WORLD_WIDTH
    const val ENDLESS_WAVE_BREAK = 2.4f
}

enum class GameMode { CAMPAIGN, ENDLESS }

enum class GameScene {
    MAIN_MENU,
    DESERT_LEVEL,
    GAME_OVER,
    VICTORY,
}

enum class EnemyType {
    SCORPION,
    MUTANT_BAT,
    STALKER,
    BRUTE,
    SPITTER,
    ELITE,
    BOSS,
}

enum class PickupType {
    MEDKIT,
    RIFT_SHARD,
    EVIDENCE,
}

enum class PlayerAnimState {
    IDLE,
    RUN,
    JUMP,
    FALL,
    CROUCH,
    HURT,
    DEAD,
}

enum class SoundEvent {
    SHOOT,
    JUMP,
    ENEMY_HIT,
    ENEMY_DEATH,
    PLAYER_HURT,
    PLAYER_DEATH,
    PICKUP,
    VICTORY,
    GAME_OVER,
    MENU_CLICK,
    ENEMY_SHOOT,
    BOSS_ROAR,
    EVIDENCE,
    CHECKPOINT,
    RADIO_BEEP,
    WAVE_START,
    UPGRADE,
    UI_BACK,
    ESCORT_ALERT,
}

enum class PropType {
    CACTUS,
    RUIN_PILLAR,
    WARN_SIGN,
    SCRAP_CRATE,
    LAMP_POST,
    BARRICADE,
    CONSOLE,
    ICE_SPIRE,
    RIFT_CRYSTAL,
    WRECK,
}

enum class ObjectiveType {
    REACH,
    ELIMINATE,
    SURVIVE,
    BOSS,
    ESCORT,
}

enum class StageMotif {
    CITY,
    INDUSTRIAL,
    LAB,
    FROZEN,
    RUINS,
    RIFT,
}

data class StagePalette(
    val skyTop: Long,
    val skyMid: Long,
    val skyBottom: Long,
    val far: Long,
    val mid: Long,
    val highlight: Long,
    val groundTop: Long,
    val groundBody: Long,
    val groundShadow: Long,
    val accent: Long,
    val motif: StageMotif,
)

data class EndlessRunResult(
    val score: Int,
    val wave: Int,
    val timeSeconds: Float,
    val kills: Int,
    val isNewBestScore: Boolean,
    val isNewBestWave: Boolean,
    val isNewBestTime: Boolean,
)

data class PlayerState(
    val x: Float = 150f,
    val y: Float = GameConstants.GROUND_Y - GameConstants.PLAYER_STAND_H,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean = true,
    val onGround: Boolean = true,
    val crouching: Boolean = false,
    val hp: Int = GameConstants.PLAYER_MAX_HP,
    val maxHp: Int = GameConstants.PLAYER_MAX_HP,
    val coyoteTimer: Float = 0f,
    val jumpBufferTimer: Float = 0f,
    val shootCooldown: Float = 0f,
    val muzzleFlashTimer: Float = 0f,
    val recoilTimer: Float = 0f,
    val invulnTimer: Float = 0f,
    val hurtTimer: Float = 0f,
    val animTime: Float = 0f,
    val deathTimer: Float = 0f,
    val alive: Boolean = true,
    val animState: PlayerAnimState = PlayerAnimState.IDLE,
) {
    val width: Float
        get() = if (crouching) GameConstants.PLAYER_CROUCH_W else GameConstants.PLAYER_STAND_W

    val height: Float
        get() = if (crouching) GameConstants.PLAYER_CROUCH_H else GameConstants.PLAYER_STAND_H

    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class Bullet(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val originX: Float,
    val width: Float = GameConstants.BULLET_W,
    val height: Float = GameConstants.BULLET_H,
    val damage: Int = GameConstants.BULLET_DAMAGE,
    val active: Boolean = true,
)

data class Enemy(
    val id: Long,
    val type: EnemyType,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val vx: Float,
    val width: Float,
    val height: Float,
    val hp: Int,
    val maxHp: Int,
    val damage: Int,
    val scoreReward: Int,
    val patrolMinX: Float,
    val patrolMaxX: Float,
    val facingRight: Boolean = false,
    val animTime: Float = 0f,
    val hitFlashTimer: Float = 0f,
    val lungeCooldown: Float = 0f,
    val attackCooldown: Float = 0f,
    val armor: Int = 0,
    val speedMul: Float = 1f,
    val isBoss: Boolean = false,
    val enraged: Boolean = false,
    val elite: Boolean = false,
    val active: Boolean = true,
) {
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class EnemyProjectile(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val damage: Int,
    val colorArgb: Long,
    val life: Float = 3.2f,
    val gravityScale: Float = 0f,
    val active: Boolean = true,
)

data class Pickup(
    val id: Long,
    val type: PickupType,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val animTime: Float = 0f,
    val width: Float = 36f,
    val height: Float = 36f,
    val tag: String = "",
    val active: Boolean = true,
)

data class EscortUnit(
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val width: Float = 96f,
    val height: Float = 72f,
    val animTime: Float = 0f,
    val hitFlashTimer: Float = 0f,
    val moving: Boolean = false,
    val goalX: Float = GameConstants.PORTAL_X,
    val active: Boolean = true,
) {
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val life: Float,
    val maxLife: Float,
    val colorArgb: Long,
    val gravityScale: Float = 0f,
)

data class FloatingText(
    val x: Float,
    val y: Float,
    val vy: Float,
    val text: String,
    val life: Float,
    val maxLife: Float,
    val colorArgb: Long,
)

data class WorldProp(
    val x: Float,
    val type: PropType,
    val scale: Float = 1f,
)

data class PlayerInput(
    val moveX: Float = 0f,
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false,
    val crouchHeld: Boolean = false,
    val shootHeld: Boolean = false,
)

data class GameHudSnapshot(
    val scene: GameScene = GameScene.MAIN_MENU,
    val mode: GameMode = GameMode.CAMPAIGN,
    val paused: Boolean = false,
    val hp: Int = GameConstants.PLAYER_MAX_HP,
    val maxHp: Int = GameConstants.PLAYER_MAX_HP,
    val displayedHp: Float = GameConstants.PLAYER_MAX_HP.toFloat(),
    val score: Int = 0,
    val highScore: Int = 0,
    val isNewRecord: Boolean = false,
    val kills: Int = 0,
    val progress: Float = 0f,
    val hpBonus: Int = 0,
    val finalRank: String = "B",
    val muted: Boolean = false,
    val waveWarning: Boolean = false,
    val enemyCount: Int = 0,
    val distanceMeters: Int = 0,
    val chapterNumber: Int = 1,
    val chapterTitle: String = "",
    val objectiveLabel: String = "",
    val objectiveDetail: String = "",
    val objectiveProgress: Float = 0f,
    val objectiveComplete: Boolean = false,
    val bossVisible: Boolean = false,
    val bossName: String = "",
    val bossHp: Int = 0,
    val bossMaxHp: Int = 0,
    val wave: Int = 0,
    val waveBreak: Boolean = false,
    val survivalSeconds: Float = 0f,
    val killsRequired: Int = 0,
    val showEscort: Boolean = false,
    val escortHp: Int = 0,
    val escortMaxHp: Int = 0,
    val checkpointX: Float = 0f,
    val checkpointReached: Boolean = false,
    val hapticTick: Int = 0,
)
