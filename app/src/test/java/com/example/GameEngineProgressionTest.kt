package com.example

import com.example.game.GameEngine
import com.example.game.PlayerInput
import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Test

class GameEngineProgressionTest {
    @Test fun vitalityUpgradeIncreasesPlayerMaximumHealth() {
        val engine = GameEngine()
        engine.setSoldierProgress(SoldierProgress(vitality = 2))
        engine.startNewGame()
        assertEquals(130, engine.player.maxHp)
        assertEquals(130, engine.player.hp)
    }

    @Test fun weaponUpgradeIncreasesBulletDamage() {
        val engine = GameEngine()
        engine.setSoldierProgress(SoldierProgress(weapon = 2))
        engine.startNewGame()
        engine.update(1f / 60f, PlayerInput(shootHeld = true))
        assertEquals(3, engine.bullets.single().damage)
    }

    @Test fun tacticsUpgradeReducesWeaponCooldown() {
        val engine = GameEngine()
        engine.setSoldierProgress(SoldierProgress(tactics = 3))
        engine.startNewGame()
        engine.update(1f / 60f, PlayerInput(shootHeld = true))
        assertEquals(0.1596f, engine.player.shootCooldown, 0.0001f)
    }
}
