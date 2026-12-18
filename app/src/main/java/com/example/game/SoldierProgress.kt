package com.example.game

data class SoldierProgress(
    val xp: Int = 0,
    val level: Int = 1,
    val points: Int = 0,
    val vitality: Int = 0,
    val weapon: Int = 0,
    val tactics: Int = 0,
) {
    fun addMissionReward(xpReward: Int = 100): SoldierProgress {
        val totalXp = xp + xpReward
        val newLevel = 1 + totalXp / 300
        val earnedLevels = (newLevel - level).coerceAtLeast(0)
        return copy(xp = totalXp, level = newLevel, points = points + earnedLevels + 1)
    }

    fun upgrade(stat: String): SoldierProgress {
        if (points <= 0) return this
        return when (stat) {
            "VITALITY" -> if (vitality < 3) copy(points = points - 1, vitality = vitality + 1) else this
            "WEAPON" -> if (weapon < 3) copy(points = points - 1, weapon = weapon + 1) else this
            "TACTICS" -> if (tactics < 3) copy(points = points - 1, tactics = tactics + 1) else this
            else -> this
        }
    }
}
