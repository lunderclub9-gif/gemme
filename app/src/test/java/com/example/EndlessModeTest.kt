package com.example

import com.example.game.EnemyType
import com.example.game.GameConstants
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.GameScene
import com.example.game.PlayerInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EndlessModeTest {
    private val dt = 1f / 60f

    private fun step(engine: GameEngine, seconds: Float, input: PlayerInput = PlayerInput(), beforeUpdate: (GameEngine) -> Unit = {}) {
        var t = 0f
        while (t < seconds) {
            beforeUpdate(engine)
            engine.update(dt, input)
            t += dt
        }
    }

    @Test
    fun endlessStartsAsSeparateArenaModeWithWaveCounter() {
        val engine = GameEngine(random = Random(7))
        engine.startEndless()
        assertEquals(GameMode.ENDLESS, engine.mode)
        assertEquals(GameScene.DESERT_LEVEL, engine.scene)
        assertEquals(0, engine.wave)
        assertEquals(0, engine.score)
        assertEquals(GameConstants.WORLD_WIDTH, engine.levelLength, 0.01f)

        step(engine, 5f)
        assertTrue("First wave must start automatically", engine.wave >= 1)
        assertTrue("Wave must spawn enemies", engine.enemies.isNotEmpty())
        assertTrue(engine.survivalSeconds > 4f)
    }

    @Test
    fun endlessNeverTriggersVictoryAndKeepsEscalatingWaves() {
        val engine = GameEngine(random = Random(11))
        engine.startEndless()
        // Clear enemies every frame so each wave completes and the next one starts.
        step(engine, 45f, beforeUpdate = { it.enemies.clear(); it.enemyProjectiles.clear() })
        assertTrue("Waves must keep escalating", engine.wave >= 8)
        assertEquals("Endless must never enter campaign victory", GameScene.DESERT_LEVEL, engine.scene)
        assertTrue(engine.waveBreakTimer >= 0f)
    }

    @Test
    fun endlessBossWaveAppearsEveryFiveWaves() {
        val engine = GameEngine(random = Random(13))
        engine.startEndless()
        var sawBoss = false
        var t = 0f
        while (t < 90f && !sawBoss && engine.scene == GameScene.DESERT_LEVEL) {
            engine.update(dt, PlayerInput())
            if (engine.enemies.any { it.isBoss }) sawBoss = true
            engine.enemies.clear()
            engine.enemyProjectiles.clear()
            t += dt
        }
        assertTrue("Endless must reach the wave 5 boss", engine.wave >= 5)
        assertTrue("A boss must spawn on wave 5", sawBoss)
    }

    @Test
    fun endlessEndsOnlyOnDefeatAndReportsStats() {
        val engine = GameEngine(random = Random(17))
        engine.startEndless()
        step(engine, 3f)
        var guard = 0
        while (engine.scene == GameScene.DESERT_LEVEL && guard < 60 * 30) {
            engine.applyDamageToPlayer(50, knockRight = false)
            engine.update(dt, PlayerInput())
            guard++
        }
        assertEquals(GameScene.GAME_OVER, engine.scene)
        assertEquals(GameMode.ENDLESS, engine.mode)
        assertTrue(engine.survivalSeconds > 2f)
        assertTrue(engine.wave >= 1)
    }

    @Test
    fun endlessSpawnsProgressivelyMoreEnemyTypes() {
        val later = GameEngine(random = Random(23))
        later.startEndless()
        val seen = mutableSetOf<EnemyType>()
        var t = 0f
        while (t < 120f && later.scene == GameScene.DESERT_LEVEL && later.wave < 9) {
            later.update(dt, PlayerInput())
            later.enemies.forEach { seen.add(it.type) }
            // Clear after observing so spawned creatures cannot end the run and waves advance.
            later.enemies.clear()
            later.enemyProjectiles.clear()
            t += dt
        }
        assertTrue("Endless must reach later waves", later.wave >= 8)
        assertTrue("Later waves must include new enemy types: $seen", seen.size >= 4)
        assertTrue(EnemyType.STALKER in seen)
        assertFalse(later.scene == GameScene.VICTORY)
    }
}
