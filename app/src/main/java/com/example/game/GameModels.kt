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

    // Rift archetypes
    const val HUNTER_W = 74f
    const val HUNTER_H = 64f
    const val HUNTER_HP = 5
    const val HUNTER_DAMAGE = 22
    const val HUNTER_SCORE = 360

    const val SHIFTER_W = 68f
    const val SHIFTER_H = 60f
    const val SHIFTER_HP = 4
    const val SHIFTER_DAMAGE = 18
    const val SHIFTER_SCORE = 320

    const val MIMIC_W = 52f
    const val MIMIC_H = 44f
    const val MIMIC_HP = 3
    const val MIMIC_DAMAGE = 16
    const val MIMIC_SCORE = 260

    const val GUARDIAN_W = 118f
    const val GUARDIAN_H = 110f
    const val GUARDIAN_HP = 22
    const val GUARDIAN_DAMAGE = 36
    const val GUARDIAN_SCORE = 1200
    const val GUARDIAN_ARMOR = 1

    const val ECHO_STALKER_W = 82f
    const val ECHO_STALKER_H = 78f
    const val ECHO_STALKER_HP = 6
    const val ECHO_STALKER_DAMAGE = 26
    const val ECHO_STALKER_SCORE = 520

    const val PICKUP_MEDKIT_HP = 25
    const val PICKUP_SHARD_SCORE = 100
    const val PICKUP_EVIDENCE_SCORE = 250

    // Checkpoint spacing along a campaign stage.
    const val CAMPAIGN_CHECKPOINT_STEP = 760f
    // Endless arena half-width is the full virtual screen.
    const val ENDLESS_ARENA_WIDTH = WORLD_WIDTH
    const val ENDLESS_WAVE_BREAK = 2.4f

    // ECHO SHIFT / THE LIVING RIFT
    const val ECHO_MAX_CHARGE = 100f
    const val ECHO_CHARGE_PER_HIT = 6f
    const val ECHO_CHARGE_PER_KILL = 18f
    const val ECHO_CHARGE_PER_SHARD = 10f
    const val ECHO_DURATION = 4.0f
    const val ECHO_HISTORY_SECONDS = 3.0f
    const val ECHO_SAMPLE_INTERVAL = 1f / 30f
    const val ECHO_ENEMY_TIME_SCALE = 0.30f
    const val ECHO_BOSS_TIME_SCALE = 0.55f
    const val ECHO_ADAPT_MAX_STACKS = 3
    const val ECHO_ADAPT_SPEED_PER_STACK = 0.08f
}

enum class GameDimension { REALITY, RIFT }

enum class GameMode { CAMPAIGN, ENDLESS, MISSION_REPLAY, CHALLENGE }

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
    HUNTER,
    SHIFTER,
    MIMIC,
    GUARDIAN,
    ECHO_STALKER,
}

enum class PickupType {
    MEDKIT,
    RIFT_SHARD,
    EVIDENCE,
}

enum class WeaponType {
    PISTOL,
    ASSAULT_RIFLE,
    HEAVY_MG,
    SHOTGUN,
    SNIPER,
    ROCKET,
    ENERGY,
}

data class WeaponSpec(
    val type: WeaponType,
    val displayName: String,
    val damage: Int,
    val cooldown: Float,
    val range: Float,
    val speed: Float,
    val magazine: Int,
    val reserveMax: Int,
    val reloadTime: Float,
    val pellets: Int = 1,
    val spread: Float = 0f,
    val recoil: Float = 0f,
    val splashRadius: Float = 0f,
    val pierce: Boolean = false,
)

fun WeaponType.spec(): WeaponSpec = when (this) {
    WeaponType.PISTOL -> WeaponSpec(this, "Pistol", 1, 0.21f, 880f, 980f, 12, 36, 1.0f, 1, 0f, 3.5f, 0f, false)
    WeaponType.ASSAULT_RIFLE -> WeaponSpec(this, "Assault Rifle", 1, 0.11f, 1000f, 1100f, 30, 90, 1.3f, 1, 0.04f, 2.0f, 0f, false)
    WeaponType.HEAVY_MG -> WeaponSpec(this, "Heavy MG", 2, 0.08f, 900f, 1000f, 50, 150, 1.6f, 1, 0.06f, 4.5f, 0f, false)
    WeaponType.SHOTGUN -> WeaponSpec(this, "Shotgun", 1, 0.62f, 420f, 900f, 8, 24, 1.5f, 6, 0.22f, 6.0f, 0f, false)
    WeaponType.SNIPER -> WeaponSpec(this, "Sniper", 6, 0.9f, 1600f, 1600f, 5, 15, 1.8f, 1, 0f, 8.0f, 0f, true)
    WeaponType.ROCKET -> WeaponSpec(this, "Rocket Launcher", 8, 1.1f, 1200f, 600f, 3, 9, 2.0f, 1, 0f, 10.0f, 110f, false)
    WeaponType.ENERGY -> WeaponSpec(this, "Energy Rifle", 2, 0.16f, 1000f, 1200f, 20, 60, 1.2f, 1, 0f, 0.5f, 0f, true)
}

val WeaponType.displayName: String get() = spec().displayName

data class ExplosiveBarrel(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float = 40f,
    val height: Float = 40f,
    val hp: Int = 1,
    val active: Boolean = true,
)

data class BreakableBarrier(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float = 60f,
    val height: Float = 80f,
    val hp: Int = 3,
    val active: Boolean = true,
)

data class EnvironmentalTrap(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float = 48f,
    val height: Float = 24f,
    val damage: Int = 10,
    val active: Boolean = true,
    val cooldown: Float = 0f,
)

data class CoverObject(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float = 70f,
    val height: Float = 60f,
    val hp: Int = 5,
    val active: Boolean = true,
)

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
    ECHO_SHIFT,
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
    INVESTIGATE,
    PROTECT,
    ESCAPE,
    RECOVER,
    ACTIVATE,
    RECONSTRUCT,
    TRACK,
    INFILTRATE,
}

enum class BattlefieldEventType {
    REINFORCEMENTS,
    POWER_FAILURE,
    RIFT_SURGE,
    HAZARD,
    RESCUE,
    SUPPLY_DROP,
}

data class BattlefieldEvent(
    val id: Long,
    val type: BattlefieldEventType,
    val timer: Float = 0f,
    val active: Boolean = true,
    val label: String = "",
)

enum class MidCombatUpgradeType {
    WEAPON_DAMAGE,
    RELOAD_SPEED,
    MOVEMENT,
    SHIELD_STRENGTH,
    RIFT_RECOVERY,
    EQUIPMENT_EFFECT,
}

data class AftertraceEvent(
    val id: String,
    val type: String,
    val chapter: Int = 0,
    val location: String = "",
    val sequence: Int = 0,
    val outcome: String = "",
    val persistent: Boolean = true,
)

data class RealityScar(
    val id: String,
    val location: String = "",
    val state: String = "",
    val persistent: Boolean = true,
)

data class ConsequenceEvent(
    val id: String,
    val type: String,
    val chapter: Int = 0,
    val condition: String = "",
    val outcome: String = "",
    val location: String = "",
    val sequence: Int = 0,
    val persistent: Boolean = true,
)

data class RelationshipState(
    val id: String,
    val trust: Int = 0,
    val rescued: Boolean = false,
    val betrayed: Boolean = false,
    val assisted: Int = 0,
    val notes: String = "",
)

data class CompanionState(
    val id: String,
    val name: String = "",
    val x: Float = 0f,
    val y: Float = 0f,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val following: Boolean = true,
    val assisting: Boolean = false,
    val active: Boolean = true,
)

data class ExplorationDiscovery(
    val id: String,
    val type: String = "",
    val location: String = "",
    val reward: String = "",
    val found: Boolean = false,
)

data class HorrorEvent(
    val id: String,
    val type: String = "",
    val location: String = "",
    val seen: Boolean = false,
    val resolved: Boolean = false,
)

data class LivingWorldChange(
    val id: String,
    val location: String = "",
    val state: String = "",
    val persistent: Boolean = true,
)

data class RiftEcosystemNode(
    val id: String,
    val territory: String = "",
    val species: String = "",
    val count: Int = 0,
    val active: Boolean = true,
)

data class DialogueLine(
    val speaker: String = "",
    val text: String = "",
    val duration: Float = 2f,
    val emotion: String = "neutral",
)

data class DialogueChoice(
    val id: String,
    val text: String = "",
    val consequence: String = "",
)

data class CinematicShot(
    val id: String,
    val duration: Float = 2f,
    val cameraX: Float = 0f,
    val cameraY: Float = 0f,
    val zoom: Float = 1f,
    val dialogue: DialogueLine? = null,
    val choices: List<DialogueChoice> = emptyList(),
)

data class CinematicSequence(
    val id: String,
    val title: String = "",
    val shots: List<CinematicShot> = emptyList(),
    val skippable: Boolean = true,
    val memoryBased: Boolean = false,
)

data class CinematicTransition(
    val fromScene: String = "",
    val toScene: String = "",
    val duration: Float = 1f,
)

data class InventoryItem(
    val id: String,
    val name: String = "",
    val count: Int = 0,
    val max: Int = 99,
)

data class WeaponAttachment(
    val id: String,
    val slot: String = "",
    val name: String = "",
    val damageMul: Float = 1f,
    val cooldownMul: Float = 1f,
    val rangeMul: Float = 1f,
    val recoilMul: Float = 1f,
    val tradeoff: String = "",
)

data class CosmeticItem(
    val id: String,
    val name: String = "",
    val slot: String = "",
    val unlocked: Boolean = false,
)

data class SoldierProfileStats(
    val missionsCompleted: Int = 0,
    val kills: Int = 0,
    val deaths: Int = 0,
    val perfect: Int = 0,
    val evidence: Int = 0,
    val playTimeSeconds: Float = 0f,
)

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
    val weaponType: WeaponType = WeaponType.PISTOL,
    val weaponAmmo: Int = 12,
    val weaponReserve: Int = 36,
    val reloadTimer: Float = 0f,
    val dashTimer: Float = 0f,
    val dashCooldown: Float = 0f,
    val slideTimer: Float = 0f,
    val grenades: Int = 2,
    val energyGrenades: Int = 1,
    val medkits: Int = 1,
    val mines: Int = 1,
    val shieldTimer: Float = 0f,
    val grenadeCooldown: Float = 0f,
    val medkitCooldown: Float = 0f,
    val mineCooldown: Float = 0f,
    val droneTimer: Float = 0f,
    val droneCooldown: Float = 0f,
    val shieldCooldown: Float = 0f,
    val jumpsRemaining: Int = 2,
    val isSliding: Boolean = false,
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
    val vy: Float = 0f,
    val originX: Float,
    val width: Float = GameConstants.BULLET_W,
    val height: Float = GameConstants.BULLET_H,
    val damage: Int = GameConstants.BULLET_DAMAGE,
    val active: Boolean = true,
    val isEcho: Boolean = false,
    val pierce: Boolean = false,
    val weaponType: WeaponType = WeaponType.PISTOL,
    val splashRadius: Float = 0f,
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
    val bossPhase: Int = 1,
    val memoryTag: String = "",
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
    val echoHeld: Boolean = false,
    val dashJustPressed: Boolean = false,
    val slideJustPressed: Boolean = false,
    val grenadeJustPressed: Boolean = false,
    val energyGrenadeJustPressed: Boolean = false,
    val medkitJustPressed: Boolean = false,
    val mineJustPressed: Boolean = false,
    val droneJustPressed: Boolean = false,
    val shieldJustPressed: Boolean = false,
    val weaponSwitchJustPressed: Boolean = false,
    val reloadJustPressed: Boolean = false,
    val specialJustPressed: Boolean = false,
)

/** Spectral copy of Elias that replays his last recorded movement during ECHO SHIFT. */
data class EchoGhost(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val facingRight: Boolean,
    val crouching: Boolean,
    val moving: Boolean,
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
    val echoCharge: Float = 0f,
    val echoReady: Boolean = false,
    val echoActive: Boolean = false,
    val echoTimeLeft: Float = 0f,
    val echoAdaptStacks: Int = 0,
    val weaponType: WeaponType = WeaponType.PISTOL,
    val weaponName: String = "Pistol",
    val weaponAmmo: Int = 0,
    val weaponReserve: Int = 0,
    val reloadTimer: Float = 0f,
    val isReloading: Boolean = false,
    val grenades: Int = 0,
    val energyGrenades: Int = 0,
    val medkits: Int = 0,
    val mines: Int = 0,
    val shieldActive: Boolean = false,
    val shieldTimeLeft: Float = 0f,
    val dashReady: Boolean = true,
    val dashCooldown: Float = 0f,
    val droneActive: Boolean = false,
    val droneTimeLeft: Float = 0f,
    val dimension: GameDimension = GameDimension.REALITY,
    val corruption: Float = 0f,
    val timeBreakActive: Boolean = false,
    val timeBreakTimeLeft: Float = 0f,
    val echoVisionActive: Boolean = false,
    val futureShadowActive: Boolean = false,
    val riftEnergy: Float = 0f,
)
