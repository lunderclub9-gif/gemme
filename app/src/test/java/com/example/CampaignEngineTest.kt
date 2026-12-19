package com.example

import com.example.game.EnemyType
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameScene
import com.example.game.PlayerInput
import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

class CampaignEngineTest {
    private val dt = 1f / 60f

    private fun newEngine(): GameEngine = GameEngine(random = Random(42))

    private fun walkClearingEnemies(engine: GameEngine, maxSeconds: Float, stopWhen: () -> Boolean = { false }): Float {
        var t = 0f
        while (t < maxSeconds && engine.scene == GameScene.DESERT_LEVEL && !stopWhen()) {
            engine.enemies.clear()
            engine.update(dt, PlayerInput(moveX = 1f))
            t += dt
        }
        return t
    }

    @Test
    fun reachChapterGrantsVictoryAndCollectsEvidence() {
        val engine = newEngine()
        engine.startCampaign(1, null)
        assertEquals(GameMode.CAMPAIGN, engine.mode)
        assertEquals(1, engine.chapter)
        walkClearingEnemies(engine, 20f)
        assertEquals(GameScene.VICTORY, engine.scene)
        assertTrue("Expected optional evidence to be collected on the route", engine.collectedEvidence.contains("ch1_log"))
        assertTrue(engine.collectedEvidence.contains("ch1_tag"))
    }

    @Test
    fun checkpointsRecordSafeProgressAndRestoreFromSnapshot() {
        val engine = newEngine()
        engine.startCampaign(1, null)
        val initialVersion = engine.checkpointVersion
        walkClearingEnemies(engine, 3f, stopWhen = { engine.currentCheckpoint().x >= GameConstants.CAMPAIGN_CHECKPOINT_STEP })
        assertTrue(engine.checkpointVersion > initialVersion)
        assertTrue(engine.currentCheckpoint().x >= GameConstants.CAMPAIGN_CHECKPOINT_STEP)

        engine.applyDamageToPlayer(30, knockRight = false)
        walkClearingEnemies(engine, 4f, stopWhen = { engine.currentCheckpoint().x >= 2 * GameConstants.CAMPAIGN_CHECKPOINT_STEP })
        val cp = engine.currentCheckpoint()
        assertEquals(1, cp.chapter)
        assertTrue(cp.x >= 2 * GameConstants.CAMPAIGN_CHECKPOINT_STEP)
        assertTrue("Checkpoint must store the damaged health", cp.hp < 100)

        val restored = newEngine()
        restored.startCampaign(1, cp)
        assertEquals(GameScene.DESERT_LEVEL, restored.scene)
        assertEquals(cp.x, restored.player.x, 0.01f)
        assertEquals(cp.hp, restored.player.hp)
        assertEquals(cp.score, restored.score)
        assertEquals(cp.kills, restored.kills)
        assertTrue("Restored chapter must repopulate encounters", restored.enemies.isNotEmpty())
    }

    @Test
    fun eliminateChapterRequiresTheKillQuotaBeforeExtraction() {
        // Reaching extraction with an unfinished quota must not complete the chapter.
        val runner = newEngine()
        runner.startCampaign(3, null)
        walkClearingEnemies(runner, 16f)
        assertEquals(GameScene.DESERT_LEVEL, runner.scene)
        assertEquals(0, runner.killsTowardQuota)
        assertEquals(14, runner.getHudSnapshot().killsRequired)

        // Real bullet kills count towards the quota and then allow extraction.
        val engine = newEngine()
        engine.startCampaign(3, null)
        walkClearingEnemies(engine, 3f)
        var guard = 0
        while (engine.killsTowardQuota < 14 && guard < 60 * 45 && engine.scene == GameScene.DESERT_LEVEL) {
            if (engine.enemies.none { it.active }) {
                engine.spawnScorpion(engine.player.x + 240f, engine.player.x + 190f, engine.player.x + 330f)
            }
            engine.enemies.forEachIndexed { i, e ->
                engine.enemies[i] = e.copy(x = max(e.x, engine.player.x + 190f))
            }
            engine.update(dt, PlayerInput(shootHeld = true))
            guard++
        }
        assertEquals(14, engine.killsTowardQuota)
        engine.enemies.clear()
        walkClearingEnemies(engine, 16f)
        assertEquals(GameScene.VICTORY, engine.scene)
    }

    @Test
    fun surviveChapterCompletesWhenTheTimerExpiresAndRespectsTheArena() {
        val engine = newEngine()
        engine.startCampaign(4, null)
        var t = 0f
        while (t < 33f && engine.scene == GameScene.DESERT_LEVEL) {
            engine.enemies.clear()
            engine.update(dt, PlayerInput(moveX = 1f))
            t += dt
            assertTrue("Player must stay inside the defend arena", engine.player.x <= 2400f)
        }
        assertEquals(GameScene.VICTORY, engine.scene)
        assertEquals(0f, engine.surviveTimer, 0.001f)
    }

    @Test
    fun escortChapterFailsWhenConvoyIsDestroyed() {
        val engine = newEngine()
        engine.startCampaign(2, null)
        val escort = engine.escort
        assertNotNull(escort)
        engine.enemies.clear()
        engine.spawnScaled(
            EnemyType.BRUTE,
            escort!!.x,
            1f, 1f, 1f, 1f,
            patrolMinOverride = 40f,
            patrolMaxOverride = 2000f,
        )
        var t = 0f
        while (t < 1.6f) {
            engine.update(dt, PlayerInput())
            t += dt
        }
        val hurt = engine.escort!!
        assertTrue("Convoy must take damage from adjacent enemies", hurt.hp < hurt.maxHp)
        var guard = 0
        while (engine.scene == GameScene.DESERT_LEVEL && guard < 60 * 90) {
            engine.update(dt, PlayerInput())
            guard++
        }
        assertEquals(GameScene.GAME_OVER, engine.scene)
        assertEquals("THE CONVOY WAS LOST", engine.defeatReason)
    }

    @Test
    fun escortChapterCompletesWhenConvoyReachesExtraction() {
        val engine = newEngine()
        engine.startCampaign(2, null)
        val startEscortX = engine.escort!!.x
        walkClearingEnemies(engine, 90f, stopWhen = { engine.escort == null || engine.escort!!.x >= engine.escort!!.goalX - 20f })
        assertEquals(GameScene.VICTORY, engine.scene)
        assertTrue(engine.escort == null || engine.escort!!.x > startEscortX + 3000f)
    }

    @Test
    fun bossChapterSpawnsNamedBossAndEndsOnBossKill() {
        val engine = newEngine()
        engine.startCampaign(7, null)
        var t = 0f
        var found = false
        while (t < 20f && engine.scene == GameScene.DESERT_LEVEL) {
            val boss = engine.enemies.firstOrNull { it.isBoss }
            if (boss != null) {
                found = true
                break
            }
            engine.enemies.clear()
            engine.update(dt, PlayerInput(moveX = 1f))
            t += dt
        }
        assertTrue("Boss must spawn when the arena is reached", found)
        val hud = engine.getHudSnapshot()
        assertTrue(hud.bossVisible)
        assertEquals("THE QUIET", hud.bossName)
        val boss = engine.enemies.first { it.isBoss }
        assertEquals(30, boss.hp)
        assertEquals(30, boss.maxHp)

        val idx = engine.enemies.indexOfFirst { it.isBoss }
        engine.enemies[idx] = boss.copy(hp = 1, x = engine.player.x + 150f, y = GameConstants.GROUND_Y - boss.height)
        engine.enemies.removeAll { !it.isBoss }
        t = 0f
        while (t < 3f && engine.scene == GameScene.DESERT_LEVEL) {
            engine.update(dt, PlayerInput(shootHeld = true))
            t += dt
        }
        assertTrue(engine.bossDefeated)
        assertEquals(GameScene.VICTORY, engine.scene)
    }

    @Test
    fun enemyArchetypesHaveDistinctStatsAndBehaviours() {
        val engine = newEngine()
        engine.setSoldierProgress(SoldierProgress(weapon = 2))
        engine.startCampaign(1, null)
        engine.enemies.clear()

        // BRUTE: heavy armour reduces an upgraded bullet by exactly one damage.
        val brute = engine.spawnScaled(EnemyType.BRUTE, engine.player.x + 250f, 1f, 1f, 1f, 1f)
        assertEquals(1, brute.armor)
        assertEquals(GameConstants.BRUTE_HP, brute.hp)
        engine.enemies.forEachIndexed { i, e -> engine.enemies[i] = e.copy(x = engine.player.x + 250f) }
        var t = 0f
        while (t < 0.75f) {
            engine.enemies.forEachIndexed { i, e -> engine.enemies[i] = e.copy(x = engine.player.x + 250f) }
            engine.update(dt, PlayerInput(shootHeld = true))
            t += dt
        }
        val damaged = engine.enemies.firstOrNull { it.type == EnemyType.BRUTE }
        assertNotNull(damaged)
        assertTrue("Brute must take damage", damaged!!.hp < damaged.maxHp)
        val dealt = damaged.maxHp - damaged.hp
        assertEquals("3 damage bullets minus 1 armour = 2 damage per hit", 0, dealt % 2)

        // SPITTER: fires ranged bolts.
        engine.enemies.clear()
        engine.enemyProjectiles.clear()
        engine.bullets.clear()
        engine.spawnScaled(EnemyType.SPITTER, engine.player.x + 420f, 1f, 1f, 1f, 1f)
        var sawBolt = false
        t = 0f
        while (t < 4f && !sawBolt) {
            engine.update(dt, PlayerInput())
            if (engine.enemyProjectiles.isNotEmpty()) sawBolt = true
            t += dt
        }
        assertTrue("Spitter must fire a projectile", sawBolt)

        // STALKER is much faster than BRUTE.
        engine.enemies.clear()
        val stalker = engine.spawnScaled(EnemyType.STALKER, engine.player.x + 400f, 1f, 1f, 1f, 1f)
        val slowBrute = engine.spawnScaled(EnemyType.BRUTE, engine.player.x + 400f, 1f, 1f, 1f, 1f)
        val stalkerStart = stalker.x
        val bruteStart = slowBrute.x
        repeat(20) { engine.update(dt, PlayerInput()) }
        val stalkerMoved = abs(engine.enemies.first { it.type == EnemyType.STALKER }.x - stalkerStart)
        val bruteMoved = abs(engine.enemies.first { it.type == EnemyType.BRUTE }.x - bruteStart)
        assertTrue("Stalker must chase faster than brute", stalkerMoved > bruteMoved * 2f)

        // ELITE and BOSS flags.
        engine.enemies.clear()
        val elite = engine.spawnScaled(EnemyType.ELITE, engine.player.x + 300f, 1f, 1f, 1f, 1f)
        assertTrue(elite.elite)
        assertFalse(elite.isBoss)
        engine.enemies.clear()
        val boss = engine.spawnScaled(EnemyType.BOSS, engine.player.x + 300f, 1f, 1f, 1f, 1f, patrolMinOverride = 60f, patrolMaxOverride = 2000f)
        assertTrue(boss.isBoss)
        engine.enemies[0] = boss.copy(hp = boss.maxHp / 2)
        engine.update(dt, PlayerInput())
        assertTrue("Boss must enrage at half health", engine.enemies.first().enraged)
    }
}
