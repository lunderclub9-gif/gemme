package com.example

import com.example.game.EnemyType
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.GameScene
import com.example.game.PickupType
import com.example.game.PlayerInput
import com.example.game.SoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Automated QA test suite covering core gameplay mechanics for RIFT RUNNER V0.1.
 */
class RiftRunnerEngineTest {

    private fun newEngine(events: MutableList<SoundEvent> = mutableListOf()): GameEngine =
        GameEngine(random = Random(42), onSoundEvent = { events.add(it) })

    private fun stepSeconds(engine: GameEngine, seconds: Float, input: PlayerInput = PlayerInput()) {
        val dt = 1f / 60f
        var elapsed = 0f
        while (elapsed < seconds) {
            engine.update(dt, input)
            elapsed += dt
        }
    }

    @Test
    fun initialSceneIsMainMenuAndStartEntersDesertLevel() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        assertEquals(GameScene.MAIN_MENU, engine.scene)

        engine.startNewGame()
        assertEquals(GameScene.DESERT_LEVEL, engine.scene)
        assertFalse(engine.paused)
        assertEquals(GameConstants.PLAYER_MAX_HP, engine.player.hp)
        assertEquals(0, engine.score)
        assertTrue(engine.enemies.isNotEmpty())
        assertTrue(events.contains(SoundEvent.MENU_CLICK))
    }

    @Test
    fun playerHorizontalMovementAndFacingWork() {
        val engine = newEngine()
        engine.startNewGame()
        val startX = engine.player.x

        stepSeconds(engine, 0.5f, PlayerInput(moveX = 1f))
        assertTrue("Expected player to move right", engine.player.x > startX + 80f)
        assertTrue(engine.player.facingRight)

        val rightX = engine.player.x
        stepSeconds(engine, 0.4f, PlayerInput(moveX = -1f))
        assertTrue("Expected player to move left", engine.player.x < rightX - 40f)
        assertFalse(engine.player.facingRight)
    }

    @Test
    fun playerJumpAndGravityLandingWork() {
        val engine = newEngine()
        engine.startNewGame()
        val groundY = engine.player.y

        engine.update(1f / 60f, PlayerInput(jumpHeld = true, jumpJustPressed = true))
        assertFalse(engine.player.onGround)
        assertTrue("Expected player upward motion", engine.player.vy < 0f)

        stepSeconds(engine, 0.25f, PlayerInput(jumpHeld = true))
        assertTrue("Expected player to rise above ground", engine.player.y < groundY - 80f)

        stepSeconds(engine, 1.0f, PlayerInput())
        assertTrue("Expected player to land back on ground", engine.player.onGround)
        assertEquals(groundY, engine.player.y, 1.5f)
    }

    @Test
    fun playerCrouchReducesHeightAndLocksFeetToGround() {
        val engine = newEngine()
        engine.startNewGame()
        val standBottom = engine.player.y + engine.player.height

        engine.update(1f / 60f, PlayerInput(crouchHeld = true))
        assertTrue(engine.player.crouching)
        assertEquals(GameConstants.PLAYER_CROUCH_H, engine.player.height, 0.01f)
        assertEquals(standBottom, engine.player.y + engine.player.height, 0.5f)

        engine.update(1f / 60f, PlayerInput(crouchHeld = false))
        assertFalse(engine.player.crouching)
        assertEquals(GameConstants.PLAYER_STAND_H, engine.player.height, 0.01f)
        assertEquals(standBottom, engine.player.y + engine.player.height, 0.5f)
    }

    @Test
    fun pistolRespectsCooldownAndSpawnsProjectiles() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        engine.startNewGame()

        engine.update(1f / 60f, PlayerInput(shootHeld = true))
        assertEquals(1, engine.bullets.size)
        assertTrue(events.contains(SoundEvent.SHOOT))

        // Immediate next frame must respect cooldown
        engine.update(1f / 60f, PlayerInput(shootHeld = true))
        assertEquals(1, engine.bullets.size)

        // After cooldown elapses, a second bullet fires
        stepSeconds(engine, GameConstants.SHOOT_COOLDOWN + 0.05f, PlayerInput(shootHeld = true))
        assertTrue(engine.bullets.size >= 2)
    }

    @Test
    fun bulletsHitScorpionDealDamageKillAndAwardScore() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        engine.startNewGame()
        engine.enemies.clear()
        val scorp = engine.spawnScorpion(
            x = engine.player.x + 170f,
            patrolMin = engine.player.x + 140f,
            patrolMax = engine.player.x + 300f,
        )
        assertEquals(GameConstants.SCORPION_HP, scorp.hp)

        // Fire sustained pistol shots until scorpion dies
        stepSeconds(engine, 1.0f, PlayerInput(shootHeld = true))

        assertTrue("Expected scorpion to be killed by bullets", engine.enemies.none { it.type == EnemyType.SCORPION })
        assertTrue("Expected enemy kill counter >= 1", engine.kills >= 1)
        assertTrue("Expected score >= SCORPION_SCORE", engine.score >= GameConstants.SCORPION_SCORE)
        assertTrue(events.contains(SoundEvent.ENEMY_HIT))
        assertTrue(events.contains(SoundEvent.ENEMY_DEATH))
    }

    @Test
    fun mutantBatAiFliesAndCanBeShotDown() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        val startX = engine.player.x + 210f
        engine.spawnBat(x = startX, baseY = engine.player.y + 18f)

        val initialBatY = engine.enemies.first().y
        stepSeconds(engine, 0.2f, PlayerInput())
        val movedBat = engine.enemies.first()
        assertTrue("Expected bat to oscillate or move horizontally", movedBat.x != startX || movedBat.y != initialBatY)

        stepSeconds(engine, 0.9f, PlayerInput(shootHeld = true))
        assertTrue("Expected mutant bat defeated", engine.enemies.none { it.type == EnemyType.MUTANT_BAT })
        assertTrue(engine.score >= GameConstants.BAT_SCORE)
    }

    @Test
    fun playerDamageHealthInvulnerabilityAndGameOverWork() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        engine.startNewGame()
        engine.enemies.clear()

        engine.applyDamageToPlayer(30, knockRight = false)
        assertEquals(70, engine.player.hp)
        assertTrue(engine.player.invulnTimer > 0f)
        assertTrue(events.contains(SoundEvent.PLAYER_HURT))

        // Invulnerability window blocks immediate second hit
        engine.applyDamageToPlayer(30, knockRight = false)
        assertEquals(70, engine.player.hp)

        // Wait out invulnerability and apply lethal damage
        stepSeconds(engine, GameConstants.PLAYER_INVULN_TIME + 0.1f)
        engine.applyDamageToPlayer(100, knockRight = false)
        assertEquals(0, engine.player.hp)
        assertFalse(engine.player.alive)

        // Wait death delay -> GameOver scene
        stepSeconds(engine, GameConstants.PLAYER_DEATH_DELAY + 0.2f)
        assertEquals(GameScene.GAME_OVER, engine.scene)
        assertTrue(events.contains(SoundEvent.GAME_OVER))
    }

    @Test
    fun pauseFreezesSimulationAndRestartResetsState() {
        val engine = newEngine()
        engine.startNewGame()
        stepSeconds(engine, 0.3f, PlayerInput(moveX = 1f))
        val pausedX = engine.player.x

        engine.togglePause()
        assertTrue(engine.paused)
        stepSeconds(engine, 0.5f, PlayerInput(moveX = 1f, shootHeld = true))
        assertEquals(pausedX, engine.player.x, 0.01f)
        assertEquals(0, engine.bullets.size)

        engine.togglePause()
        assertFalse(engine.paused)

        // Simulate score then restart
        engine.applyDamageToPlayer(40, knockRight = true)
        engine.startNewGame()
        assertEquals(GameScene.DESERT_LEVEL, engine.scene)
        assertEquals(GameConstants.PLAYER_MAX_HP, engine.player.hp)
        assertEquals(0, engine.score)
        assertEquals(0, engine.kills)
        assertEquals(150f, engine.player.x, 0.01f)
    }

    @Test
    fun reachingRiftPortalTriggersVictoryAndHpBonus() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        engine.startNewGame()
        engine.enemies.clear()

        // Run all the way to the Rift Portal (with safety cap)
        var elapsed = 0f
        while (engine.scene == GameScene.DESERT_LEVEL && elapsed < 18f) {
            engine.update(1f / 60f, PlayerInput(moveX = 1f))
            elapsed += 1f / 60f
        }
        assertEquals(GameScene.VICTORY, engine.scene)
        assertTrue("Expected dynamic wave spawning during traversal", engine.player.hp < GameConstants.PLAYER_MAX_HP || engine.enemies.isNotEmpty())
        assertEquals(engine.player.hp * 5, engine.hpBonus)
        assertTrue(engine.score >= engine.hpBonus)
        assertTrue(events.contains(SoundEvent.VICTORY))
    }

    @Test
    fun pickupsRestoreHealthAndAwardBonusScore() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.applyDamageToPlayer(40, knockRight = false)
        stepSeconds(engine, 0.5f)
        val hpAfterHit = engine.player.hp

        engine.spawnPickup(PickupType.MEDKIT, x = engine.player.x, y = engine.player.y + 10f)
        engine.spawnPickup(PickupType.RIFT_SHARD, x = engine.player.x, y = engine.player.y + 10f)
        engine.update(1f / 60f, PlayerInput())

        assertTrue(engine.player.hp > hpAfterHit)
        assertTrue(engine.score >= GameConstants.PICKUP_SHARD_SCORE)
    }
}
