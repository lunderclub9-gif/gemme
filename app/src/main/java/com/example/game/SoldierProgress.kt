package com.example.game

data class SoldierProgress(
    val xp: Int = 0,
    val level: Int = 1,
    val points: Int = 0,
    val vitality: Int = 0,
    val weapon: Int = 0,
    val tactics: Int = 0,
) {
    val maxRank: Int get() = MAX_RANK
    val vitalityBonusHp: Int get() = vitality * VITALITY_HP_PER_RANK
    val weaponDamageBonus: Int get() = weapon
    val cooldownMultiplier: Float get() = (1f - tactics * TACTICS_COOLDOWN_PER_RANK).coerceAtLeast(0.7f)

    fun xpForNextLevel(): Int = LEVEL_XP_STEP
    fun xpIntoLevel(): Int = xp % LEVEL_XP_STEP
    fun levelProgress(): Float = (xp % LEVEL_XP_STEP) / LEVEL_XP_STEP.toFloat()

    /** Grants XP for a campaign mission. Endless Survival must not call this. */
    fun addMissionReward(xpReward: Int = 100, bonusPoints: Int = 0): SoldierProgress {
        val safeXp = xpReward.coerceAtLeast(0)
        val safeBonus = bonusPoints.coerceAtLeast(0)
        val totalXp = xp + safeXp
        val newLevel = 1 + totalXp / LEVEL_XP_STEP
        val earnedLevels = (newLevel - level).coerceAtLeast(0)
        return copy(xp = totalXp, level = newLevel, points = points + earnedLevels + 1 + safeBonus)
    }

    fun upgrade(stat: String): SoldierProgress {
        if (points <= 0) return this
        return when (stat) {
            "VITALITY" -> if (vitality < MAX_RANK) copy(points = points - 1, vitality = vitality + 1) else this
            "WEAPON" -> if (weapon < MAX_RANK) copy(points = points - 1, weapon = weapon + 1) else this
            "TACTICS" -> if (tactics < MAX_RANK) copy(points = points - 1, tactics = tactics + 1) else this
            else -> this
        }
    }

    fun sanitized(): SoldierProgress {
        val safeXp = xp.coerceIn(0, MAX_XP)
        return copy(
            xp = safeXp,
            level = (1 + safeXp / LEVEL_XP_STEP).coerceAtLeast(level.coerceIn(1, MAX_LEVEL)),
            points = points.coerceIn(0, MAX_POINTS),
            vitality = vitality.coerceIn(0, MAX_RANK),
            weapon = weapon.coerceIn(0, MAX_RANK),
            tactics = tactics.coerceIn(0, MAX_RANK),
        )
    }

    companion object {
        const val MAX_RANK = 3
        const val LEVEL_XP_STEP = 300
        const val VITALITY_HP_PER_RANK = 15
        const val TACTICS_COOLDOWN_PER_RANK = 0.08f
        const val MAX_XP = 100_000
        const val MAX_LEVEL = 1 + MAX_XP / LEVEL_XP_STEP
        const val MAX_POINTS = 60
    }
}
