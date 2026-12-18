package com.example

import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SoldierProgressTest {
    @Test fun missionRewardGrantsXpAndUpgradePoint() {
        val result = SoldierProgress().addMissionReward()
        assertEquals(100, result.xp)
        assertEquals(2, result.points)
    }

    @Test fun upgradeConsumesOnePointAndRaisesOnlySelectedStat() {
        val result = SoldierProgress(points = 1).upgrade("WEAPON")
        assertEquals(0, result.points)
        assertEquals(1, result.weapon)
        assertEquals(0, result.vitality)
    }

    @Test fun statsCannotExceedThreeOrSpendWithoutPoints() {
        val maxed = SoldierProgress(points = 1, vitality = 3)
        assertSame(maxed, maxed.upgrade("VITALITY"))
        assertEquals(SoldierProgress(), SoldierProgress().upgrade("WEAPON"))
    }
}
