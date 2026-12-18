package com.example

import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SoldierProgressTest {
    @Test
    fun missionRewardGrantsXpAndUpgradePoint() {
        val result = SoldierProgress().addMissionReward()
        assertEquals(100, result.xp)
        assertEquals(1, result.points)
        assertEquals(1, result.level)
    }

    @Test
    fun levelRisesWithXpAndGrantsExtraPointPerLevel() {
        val result = SoldierProgress(xp = 250, level = 1).addMissionReward(100)
        assertEquals(350, result.xp)
        assertEquals(2, result.level)
        assertEquals(2, result.points)
    }

    @Test
    fun upgradeConsumesOnePointAndRaisesOnlySelectedStat() {
        val result = SoldierProgress(points = 1).upgrade("WEAPON")
        assertEquals(0, result.points)
        assertEquals(1, result.weapon)
        assertEquals(0, result.vitality)
        assertEquals(0, result.tactics)
    }

    @Test
    fun statsCannotExceedThreeOrSpendWithoutPoints() {
        val maxed = SoldierProgress(points = 1, vitality = 3)
        assertSame(maxed, maxed.upgrade("VITALITY"))
        assertEquals(SoldierProgress(), SoldierProgress().upgrade("WEAPON"))
        val invalid = SoldierProgress(points = 2).upgrade("UNKNOWN")
        assertEquals(2, invalid.points)
    }

    @Test
    fun upgradeBonusesMatchGameplayFormula() {
        val soldier = SoldierProgress(points = 9).upgrade("VITALITY").upgrade("VITALITY").upgrade("WEAPON").upgrade("TACTICS")
        assertEquals(30, soldier.vitalityBonusHp)
        assertEquals(1, soldier.weaponDamageBonus)
        assertEquals(0.92f, soldier.cooldownMultiplier, 0.0001f)
        assertEquals(2, soldier.vitality)
        assertEquals(5, soldier.points)
    }

    @Test
    fun sanitizeClampsCorruptValues() {
        val corrupt = SoldierProgress(xp = -50, level = 99, points = -4, vitality = 99, weapon = -3, tactics = 12).sanitized()
        assertTrue(corrupt.xp >= 0)
        assertTrue(corrupt.points in 0..SoldierProgress.MAX_POINTS)
        assertEquals(3, corrupt.vitality)
        assertEquals(0, corrupt.weapon)
        assertEquals(3, corrupt.tactics)
        assertTrue(corrupt.level >= 1)
    }
}
