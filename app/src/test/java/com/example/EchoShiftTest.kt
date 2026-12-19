package com.example

import com.example.game.Bullet
import com.example.game.CheckpointSnapshot
import com.example.game.EnemyProjectile
import com.example.game.EnemyType
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.PickupType
import com.example.game.PlayerInput
import com.example.game.SoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/**
 * ECHO SHIFT / THE LIVING RIFT v1: meter, activation, world slowdown, echo replay,
 * Living Rift adaptation and reset rules.
 */
class EchoShiftTest {

    private fun newEngine(events: MutableList<SoundEvent> = mutableListOf()): GameEngine =
        GameEngine(random = Random(42), onSoundEvent = { events.add(it) })

    private fun frames(engine: GameEngine, count: Int, input: PlayerInput = PlayerInput()) {
        repeat(count) { engine.update(1f / 60f, input) }
    }

    @Test
    fun meterFillsFromHitsKillsAndShardsAndStopsAtMax() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.bullets.clear()

        // Scorpion: 3 hits (+6 each) and the kill (+18) = 36.
        engine.spawnScorpion(
            x = engine.player.x + 170f,
            patrolMin = engine.player.x + 150f,
            patrolMax = engine.player.x + 300f,
        )
        frames(engine, 90, PlayerInput(shootHeld = true))
        assertEquals(
            GameConstants.ECHO_CHARGE_PER_HIT * 3f + GameConstants.ECHO_CHARGE_PER_KILL,
            engine.echoCharge,
            0.01f,
        )

        // Rift Shard pickup adds +10.
        val beforeShard = engine.echoCharge
        engine.enemies.clear()
        engine.spawnPickup(PickupType.RIFT_SHARD, engine.player.x + 4f, engine.player.y + 10f)
        frames(engine, 1)
        assertEquals(beforeShard + GameConstants.ECHO_CHARGE_PER_SHARD, engine.echoCharge, 0.01f)

        // Charge is capped at 100.
        engine.echoCharge = 96f
        engine.spawnPickup(PickupType.RIFT_SHARD, engine.player.x + 4f, engine.player.y + 10f)
        frames(engine, 1)
        assertEquals(GameConstants.ECHO_MAX_CHARGE, engine.echoCharge, 0.01f)
    }

    @Test
    fun activationNeedsFullMeterConsumesItAndExposesHudState() {
        val events = mutableListOf<SoundEvent>()
        val engine = newEngine(events)
        engine.startNewGame()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.pendingFieldLines.clear()

        // Meter not full: the press is ignored and charge is kept.
        engine.echoCharge = 60f
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertFalse(engine.echoActive)
        assertEquals(60f, engine.echoCharge, 0.01f)
        frames(engine, 1)

        // Full meter: activation consumes the meter, starts the shift and raises one Adapt stack.
        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertTrue(engine.echoActive)
        assertEquals(0f, engine.echoCharge, 0.01f)
        assertEquals(1, engine.echoAdaptStacks)
        assertEquals(GameConstants.ECHO_DURATION, engine.echoTimeLeft, 0.02f)
        assertTrue(events.contains(SoundEvent.ECHO_SHIFT))
        assertNotNull(engine.echoGhost)
        assertTrue(engine.pendingFieldLines.any { it.channel == "RIFT" })

        val hud = engine.getHudSnapshot()
        assertTrue(hud.echoActive)
        assertFalse(hud.echoReady)
        assertEquals(0f, hud.echoCharge, 0.01f)
        assertTrue(hud.echoTimeLeft > 0f)
        assertEquals(1, hud.echoAdaptStacks)

        // A second press during an active shift does nothing.
        frames(engine, 1)
        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertEquals(1, engine.echoAdaptStacks)
        assertEquals(GameConstants.ECHO_MAX_CHARGE, engine.echoCharge, 0.01f)

        // The shift ends after its duration and clears the ghost.
        frames(engine, 250)
        assertFalse(engine.echoActive)
        assertNull(engine.echoGhost)
        assertFalse(engine.getHudSnapshot().echoActive)
    }

    @Test
    fun echoSlowsRegularEnemiesAndBossesResist() {
        val dt = 1f / 60f

        // Regular enemy in patrol mode, far from the player.
        val normal = newEngine()
        normal.startNewGame()
        normal.enemies.clear()
        normal.pickups.clear()
        val normalScorpion = normal.spawnScorpion(1400f, 1200f, 1700f)
        frames(normal, 61)
        val normalDx = abs(normalScorpion.x - normal.enemies.first().x)

        val slow = newEngine()
        slow.startNewGame()
        slow.enemies.clear()
        slow.pickups.clear()
        val slowScorpion = slow.spawnScorpion(1400f, 1200f, 1700f)
        slow.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(slow, 1, PlayerInput(echoHeld = true))
        frames(slow, 60)
        val slowDx = abs(slowScorpion.x - slow.enemies.first().x)
        assertTrue("Expected enemy to move in both runs", normalDx > 50f && slowDx > 10f)
        assertEquals(
            GameConstants.ECHO_ENEMY_TIME_SCALE * (1f + GameConstants.ECHO_ADAPT_SPEED_PER_STACK),
            slowDx / normalDx,
            0.03f,
        )

        // Boss: slower during the shift, but only to the boss resist factor.
        val bossNormal = newEngine()
        bossNormal.startNewGame()
        bossNormal.enemies.clear()
        bossNormal.pickups.clear()
        val bossA = bossNormal.spawnScaled(
            EnemyType.BOSS, 1400f, 1f, 1f, 1f, 1f,
            patrolMinOverride = 700f, patrolMaxOverride = 2000f,
        )
        frames(bossNormal, 61)
        val bossNormalDx = abs(bossA.x - bossNormal.enemies.first { it.isBoss }.x)

        val bossSlow = newEngine()
        bossSlow.startNewGame()
        bossSlow.enemies.clear()
        bossSlow.pickups.clear()
        val bossB = bossSlow.spawnScaled(
            EnemyType.BOSS, 1400f, 1f, 1f, 1f, 1f,
            patrolMinOverride = 700f, patrolMaxOverride = 2000f,
        )
        bossSlow.echoCharge = GameConstants.ECHO_MAX_CHARGE
        bossSlow.update(dt, PlayerInput(echoHeld = true))
        frames(bossSlow, 60)
        val bossSlowDx = abs(bossB.x - bossSlow.enemies.first { it.isBoss }.x)
        assertEquals(
            GameConstants.ECHO_BOSS_TIME_SCALE * (1f + GameConstants.ECHO_ADAPT_SPEED_PER_STACK),
            bossSlowDx / bossNormalDx,
            0.03f,
        )
    }

    @Test
    fun echoSlowsEnemyProjectiles() {
        val dt = 1f / 60f

        val normal = newEngine()
        normal.startNewGame()
        normal.enemies.clear()
        normal.enemyProjectiles.clear()
        normal.enemyProjectiles.add(
            EnemyProjectile(id = 900L, x = 600f, y = 300f, vx = 300f, vy = 0f, radius = 11f, damage = 1, colorArgb = 0xFFFF5A36)
        )
        normal.update(dt, PlayerInput())
        val normalStep = normal.enemyProjectiles.first().x - 600f

        val slow = newEngine()
        slow.startNewGame()
        slow.enemies.clear()
        slow.echoCharge = GameConstants.ECHO_MAX_CHARGE
        slow.update(dt, PlayerInput(echoHeld = true))
        slow.enemyProjectiles.clear()
        slow.enemyProjectiles.add(
            EnemyProjectile(id = 901L, x = 600f, y = 300f, vx = 300f, vy = 0f, radius = 11f, damage = 1, colorArgb = 0xFFFF5A36)
        )
        slow.update(dt, PlayerInput())
        val slowStep = slow.enemyProjectiles.first().x - 600f
        assertEquals(GameConstants.ECHO_ENEMY_TIME_SCALE, slowStep / normalStep, 0.02f)
    }

    @Test
    fun echoGhostReplaysRecordedMovementAndShots() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.bullets.clear()
        engine.pendingFieldLines.clear()

        // Record 0.8 s of running + shooting, then 0.2 s of standing + shooting.
        frames(engine, 48, PlayerInput(moveX = 1f, shootHeld = true))
        frames(engine, 12, PlayerInput(shootHeld = true))
        val recordedX = engine.player.x
        assertTrue("Player should have moved while recording", recordedX > 300f)

        // Start the shift with the player standing still.
        engine.bullets.clear()
        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertTrue(engine.echoActive)
        val ghostStart = engine.echoGhost
        assertNotNull(ghostStart)

        var sawEchoBullet = false
        var minGhostX = Float.MAX_VALUE
        var maxGhostX = -Float.MAX_VALUE
        repeat(150) {
            engine.update(1f / 60f, PlayerInput())
            engine.echoGhost?.let {
                minGhostX = minOf(minGhostX, it.x)
                maxGhostX = maxOf(maxGhostX, it.x)
            }
            if (engine.bullets.any { it.isEcho }) sawEchoBullet = true
        }
        assertTrue("Echo ghost must replay recorded movement", maxGhostX - minGhostX > 100f)
        assertTrue("Echo ghost must replay recorded shots", sawEchoBullet)
        assertEquals("Player must stay still while the ghost moves", recordedX, engine.player.x, 12f)
    }

    @Test
    fun echoBoltsDealDamageButDoNotChargeTheMeter() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.bullets.clear()

        val scorpion = engine.spawnScorpion(
            x = 300f,
            patrolMin = 280f,
            patrolMax = 520f,
        )
        engine.bullets.add(
            Bullet(
                id = 999L,
                x = scorpion.x - 10f,
                y = scorpion.y + 20f,
                vx = GameConstants.BULLET_SPEED,
                originX = scorpion.x - 10f,
                damage = 3,
                isEcho = true,
            )
        )
        frames(engine, 1)
        assertTrue("Echo bolt must kill the scorpion", engine.enemies.none { it.type == EnemyType.SCORPION && it.active })
        assertEquals(1, engine.kills)
        assertTrue(engine.score >= GameConstants.SCORPION_SCORE)
        assertEquals("Echo hits must not refill the echo meter", 0f, engine.echoCharge, 0.01f)
    }

    @Test
    fun adaptStacksCapAtThreeAndSpeedUpEnemies() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.pendingFieldLines.clear()

        for (activation in 1..4) {
            engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
            frames(engine, 1, PlayerInput(echoHeld = true))
            assertEquals(minOf(activation, GameConstants.ECHO_ADAPT_MAX_STACKS), engine.echoAdaptStacks)
            frames(engine, 1)
            frames(engine, 250)
            assertFalse(engine.echoActive)
        }
        assertEquals(GameConstants.ECHO_ADAPT_MAX_STACKS, engine.echoAdaptStacks)
        assertEquals(4, engine.pendingFieldLines.size)

        // At 3 stacks enemies move 24% faster than a fresh run.
        val baseline = newEngine()
        baseline.startNewGame()
        baseline.enemies.clear()
        baseline.pickups.clear()
        val baseEnemy = baseline.spawnScorpion(1400f, 1200f, 1700f)
        frames(baseline, 60)
        val baseDx = abs(baseEnemy.x - baseline.enemies.first().x)

        val adapted = engine.spawnScorpion(1400f, 1200f, 1700f)
        val adaptedId = adapted.id
        frames(engine, 60)
        val adaptedUpdated = engine.enemies.firstOrNull { it.id == adaptedId } ?: adapted
        val adaptedDx = abs(adapted.x - adaptedUpdated.x)
        assertEquals(
            1f + GameConstants.ECHO_ADAPT_MAX_STACKS * GameConstants.ECHO_ADAPT_SPEED_PER_STACK,
            adaptedDx / baseDx,
            0.03f,
        )
    }

    @Test
    fun campaignAndCheckpointStartsResetEchoState() {
        val engine = newEngine()
        engine.startNewGame()
        engine.enemies.clear()
        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertTrue(engine.echoActive)
        assertEquals(1, engine.echoAdaptStacks)

        engine.startCampaign(
            chapterNumber = 2,
            checkpoint = CheckpointSnapshot(chapter = 2, x = 900f, hp = 80, score = 150, kills = 4),
        )
        assertEquals(0f, engine.echoCharge, 0.01f)
        assertFalse(engine.echoActive)
        assertEquals(0, engine.echoAdaptStacks)
        assertNull(engine.echoGhost)

        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertTrue(engine.echoActive)

        engine.startEndless()
        assertEquals(0f, engine.echoCharge, 0.01f)
        assertFalse(engine.echoActive)
        assertEquals(0, engine.echoAdaptStacks)
        assertNull(engine.echoGhost)
    }

    @Test
    fun echoWorksInEndlessWithoutCampaignRewards() {
        val engine = newEngine()
        engine.startEndless()
        engine.enemies.clear()
        engine.pickups.clear()
        engine.echoCharge = GameConstants.ECHO_MAX_CHARGE
        frames(engine, 1, PlayerInput(echoHeld = true))
        assertTrue(engine.echoActive)
        assertEquals(1, engine.echoAdaptStacks)
        assertTrue(engine.getHudSnapshot().echoActive)
        assertTrue(engine.pendingFieldLines.any { it.channel == "RIFT" })

        // Slow-motion must not stop the run clock.
        val startedAt = engine.survivalSeconds
        frames(engine, 120)
        assertTrue(engine.survivalSeconds > startedAt + 1.5f)
        frames(engine, 140)
        assertFalse(engine.echoActive)
    }
}
