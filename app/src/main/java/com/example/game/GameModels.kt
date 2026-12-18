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

    const val PICKUP_MEDKIT_HP = 25
    const val PICKUP_SHARD_SCORE = 100
}

enum class GameScene {
    MAIN_MENU,
    DESERT_LEVEL,
    GAME_OVER,
    VICTORY,
}

enum class EnemyType {
    SCORPION,
    MUTANT_BAT,
}

enum class PickupType {
    MEDKIT,
    RIFT_SHARD,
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
}

enum class PropType {
    CACTUS,
    RUIN_PILLAR,
    WARN_SIGN,
    SCRAP_CRATE,
}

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
    val active: Boolean = true,
) {
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f
}

data class Pickup(
    val id: Long,
    val type: PickupType,
    val x: Float,
    val y: Float,
    val baseY: Float,
    val animTime: Float = 0f,
    val width: Float = 36f,
    val height: Float = 36f,
    val active: Boolean = true,
)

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
)
