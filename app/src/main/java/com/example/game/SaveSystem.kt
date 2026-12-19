package com.example.game

import java.io.File
import java.io.FileOutputStream

/** Persistent campaign state. Kept separate from Endless Survival records. */
data class CampaignSave(
    val started: Boolean = false,
    val chapter: Int = 1,
    val checkpointX: Float = 150f,
    val checkpointHp: Int = GameConstants.PLAYER_MAX_HP,
    val checkpointScore: Int = 0,
    val checkpointKills: Int = 0,
    val completedChapters: Set<Int> = emptySet(),
    val unlockedChapters: Set<Int> = setOf(1),
    val decisions: Map<String, String> = emptyMap(),
    val rescued: Set<String> = emptySet(),
    val evidence: Set<String> = emptySet(),
    val soldier: SoldierProgress = SoldierProgress(),
    val endingId: String = "",
    val endingTitle: String = "",
    val missionsCompleted: Int = 0,
    val enemiesDefeated: Int = 0,
    val campaignDeaths: Int = 0,
    val perfectExtractions: Int = 0,
    val totalScore: Int = 0,
    val achievements: Set<String> = emptySet(),
    val aftertraceEvents: Set<String> = emptySet(),
    val realityScars: Set<String> = emptySet(),
    val consequenceEvents: Set<String> = emptySet(),
    val relationshipStates: Set<String> = emptySet(),
    val companionStates: Set<String> = emptySet(),
    val explorationDiscoveries: Set<String> = emptySet(),
    val horrorEvents: Set<String> = emptySet(),
    val livingWorldChanges: Set<String> = emptySet(),
    val inventoryItems: Set<String> = emptySet(),
    val weaponAttachments: Set<String> = emptySet(),
    val cosmetics: Set<String> = emptySet(),
) {
    val hasProgress: Boolean get() = started
    val completedCount: Int get() = completedChapters.size
    val allComplete: Boolean get() = completedChapters.size >= RiftCampaign.CHAPTER_COUNT

    /** Restores an HP value that cannot exceed the upgraded maximum. */
    fun clampedCheckpointHp(): Int {
        val maxHp = GameConstants.PLAYER_MAX_HP + soldier.vitalityBonusHp
        return checkpointHp.coerceIn(1, maxHp)
    }

    fun sanitized(): CampaignSave {
        val safeChapter = chapter.coerceIn(1, RiftCampaign.CHAPTER_COUNT)
        val safeCompleted = completedChapters.filter { it in 1..RiftCampaign.CHAPTER_COUNT }.toSet()
        val safeUnlocked = (unlockedChapters + safeCompleted + 1 + (safeCompleted.map { it + 1 }))
            .filter { it in 1..RiftCampaign.CHAPTER_COUNT }
            .toSet()
        val safeSoldier = soldier.sanitized()
        return copy(
            chapter = safeChapter,
            checkpointX = checkpointX.coerceIn(20f, 20_000f),
            checkpointHp = checkpointHp.coerceIn(1, 999),
            checkpointScore = checkpointScore.coerceAtLeast(0),
            checkpointKills = checkpointKills.coerceAtLeast(0),
            completedChapters = safeCompleted,
            unlockedChapters = safeUnlocked,
            soldier = safeSoldier,
            missionsCompleted = missionsCompleted.coerceAtLeast(0),
            enemiesDefeated = enemiesDefeated.coerceAtLeast(0),
            campaignDeaths = campaignDeaths.coerceAtLeast(0),
            perfectExtractions = perfectExtractions.coerceAtLeast(0),
            totalScore = totalScore.coerceAtLeast(0),
        )
    }
}

/** Endless Survival records and lifetime survival statistics. Never touches campaign data. */
data class EndlessSave(
    val highScore: Int = 0,
    val bestWave: Int = 0,
    val bestTimeSeconds: Float = 0f,
    val bestKills: Int = 0,
    val totalRuns: Int = 0,
    val totalKills: Int = 0,
    val totalTimeSeconds: Float = 0f,
) {
    fun recordRun(score: Int, wave: Int, timeSeconds: Float, kills: Int): EndlessSave {
        val safeScore = score.coerceAtLeast(0)
        val safeWave = wave.coerceAtLeast(0)
        val safeTime = timeSeconds.coerceAtLeast(0f)
        val safeKills = kills.coerceAtLeast(0)
        return copy(
            highScore = maxOf(highScore, safeScore),
            bestWave = maxOf(bestWave, safeWave),
            bestTimeSeconds = maxOf(bestTimeSeconds, safeTime),
            bestKills = maxOf(bestKills, safeKills),
            totalRuns = totalRuns + 1,
            totalKills = totalKills + safeKills,
            totalTimeSeconds = totalTimeSeconds + safeTime,
        )
    }

    fun sanitized(): EndlessSave = copy(
        highScore = highScore.coerceAtLeast(0),
        bestWave = bestWave.coerceAtLeast(0),
        bestTimeSeconds = bestTimeSeconds.coerceIn(0f, 10_000_000f),
        bestKills = bestKills.coerceAtLeast(0),
        totalRuns = totalRuns.coerceAtLeast(0),
        totalKills = totalKills.coerceAtLeast(0),
        totalTimeSeconds = totalTimeSeconds.coerceIn(0f, 1_000_000_000f),
    )
}

/** User-facing settings. Every value here changes real behaviour. */
data class GameSettings(
    val musicVolume: Int = 70,
    val sfxVolume: Int = 80,
    val muted: Boolean = false,
    val haptics: Boolean = true,
    val highQuality: Boolean = true,
    val controlScalePercent: Int = 100,
    val controlAlphaPercent: Int = 75,
    val screenShake: Boolean = true,
    val tutorialSeen: Boolean = false,
    val introSeen: Boolean = false,
    val subtitleSizePercent: Int = 100,
    val subtitleBackground: Boolean = true,
    val graphicsQuality: Int = 2,
) {
    val sfxGain: Float get() = if (muted) 0f else sfxVolume / 100f
    val musicGain: Float get() = if (muted) 0f else musicVolume / 100f
    val controlScale: Float get() = controlScalePercent / 100f
    val controlAlpha: Float get() = controlAlphaPercent / 100f

    fun sanitized(): GameSettings = copy(
        musicVolume = musicVolume.coerceIn(0, 100),
        sfxVolume = sfxVolume.coerceIn(0, 100),
        controlScalePercent = controlScalePercent.coerceIn(75, 130),
        controlAlphaPercent = controlAlphaPercent.coerceIn(30, 100),
        subtitleSizePercent = subtitleSizePercent.coerceIn(80, 140),
        graphicsQuality = graphicsQuality.coerceIn(0, 2),
    )
}

/** A checkpoint emitted by the engine. It is a real safe point, not a fake mid-combat snapshot. */
data class CheckpointSnapshot(
    val chapter: Int,
    val x: Float,
    val hp: Int,
    val score: Int,
    val kills: Int,
    val timestamp: Long = 0L,
)

data class MissionReward(
    val chapter: Int,
    val xpAwarded: Int,
    val evidenceFound: Int,
    val evidenceTotal: Int,
    val bonusPoints: Int,
    val xpBonus: Int,
    val perfect: Boolean,
    val newLevel: Int,
    val pointsAfter: Int,
)

/**
 * Versioned, checksummed text codec for local save files.
 * Format:
 *   RRS1
 *   key=value
 *   ...
 *   checksum=<fnv1a-64 hex>
 */
object SaveCodec {
    private const val HEADER = "RRS1"
    private const val CHECKSUM_PREFIX = "checksum="

    fun encode(values: Map<String, String>): String {
        val body = buildString {
            append(HEADER).append('\n')
            for ((k, v) in values.toSortedMap()) {
                append(escape(k)).append('=').append(escape(v)).append('\n')
            }
        }
        return body + CHECKSUM_PREFIX + fnv1a64Hex(body) + "\n"
    }

    /** Returns null when the text is malformed or the checksum does not match. */
    fun decode(text: String): Map<String, String>? {
        if (!text.endsWith("\n")) return null
        val lines = text.split('\n')
        // split() on a string ending in '\n' leaves a trailing empty element.
        if (lines.isEmpty() || lines[0] != HEADER) return null
        if (lines.size < 3) return null
        var checksumLine: String? = null
        val bodyBuilder = StringBuilder()
        bodyBuilder.append(lines[0]).append('\n')
        val out = LinkedHashMap<String, String>()
        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.isEmpty() && i == lines.size - 1) continue
            if (line.startsWith(CHECKSUM_PREFIX) && i == lines.size - 2) {
                checksumLine = line.substring(CHECKSUM_PREFIX.length)
                break
            }
            bodyBuilder.append(line).append('\n')
            val sep = line.indexOf('=')
            if (sep <= 0) return null
            out[unescape(line.substring(0, sep))] = unescape(line.substring(sep + 1))
        }
        if (checksumLine == null) return null
        if (fnv1a64Hex(bodyBuilder.toString()) != checksumLine) return null
        return out
    }

    private fun escape(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (ch in s) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun unescape(s: String): String {
        if ('\\' !in s) return s
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    '\\' -> sb.append('\\')
                    else -> sb.append(s[i + 1])
                }
                i += 2
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    fun fnv1a64Hex(input: String): String {
        var hash = -0x340d631b7bdddcdbL // FNV offset basis 0xcbf29ce484222325
        for (b in input.toByteArray(Charsets.UTF_8)) {
            hash = hash xor (b.toLong() and 0xffL)
            hash *= 0x100000001b3L
        }
        return java.lang.Long.toHexString(hash)
    }
}

/**
 * File-based local save repository with atomic writes, a backup copy, and corrupt-save detection.
 * All files live in the app's private storage directory; nothing leaves the device.
 */
class SaveRepository(private val dir: File) {
    data class LoadResult<T>(val data: T, val recoveredFromBackup: Boolean = false, val usedDefaults: Boolean = false)

    fun loadCampaign(): LoadResult<CampaignSave> {
        val map = loadMap(FILE_CAMPAIGN)
        if (map == null) {
            return LoadResult(CampaignSave(), usedDefaults = true, recoveredFromBackup = false)
        }
        val save = try {
            campaignFromMap(map).sanitized()
        } catch (_: Exception) {
            return LoadResult(CampaignSave(), usedDefaults = true)
        }
        return LoadResult(save, recoveredFromBackup = map[KEY_SOURCE] == "bak")
    }

    fun saveCampaign(save: CampaignSave) {
        val clean = save.sanitized()
        writeAtomic(FILE_CAMPAIGN, SaveCodec.encode(campaignToMap(clean)))
    }

    fun loadEndless(): LoadResult<EndlessSave> {
        val map = loadMap(FILE_ENDLESS) ?: return LoadResult(EndlessSave(), usedDefaults = true)
        return try {
            LoadResult(endlessFromMap(map).sanitized(), recoveredFromBackup = map[KEY_SOURCE] == "bak")
        } catch (_: Exception) {
            LoadResult(EndlessSave(), usedDefaults = true)
        }
    }

    fun saveEndless(save: EndlessSave) {
        writeAtomic(FILE_ENDLESS, SaveCodec.encode(endlessToMap(save.sanitized())))
    }

    fun loadSettings(): LoadResult<GameSettings> {
        val map = loadMap(FILE_SETTINGS) ?: return LoadResult(GameSettings(), usedDefaults = true)
        return try {
            LoadResult(settingsFromMap(map).sanitized(), recoveredFromBackup = map[KEY_SOURCE] == "bak")
        } catch (_: Exception) {
            LoadResult(GameSettings(), usedDefaults = true)
        }
    }

    fun saveSettings(settings: GameSettings) {
        writeAtomic(FILE_SETTINGS, SaveCodec.encode(settingsToMap(settings.sanitized())))
    }

    fun campaignFile(): File = File(dir, FILE_CAMPAIGN)

    // ---- encoding ----

    private fun campaignToMap(s: CampaignSave): Map<String, String> = linkedMapOf(
        "v" to "1",
        "started" to s.started.toString(),
        "chapter" to s.chapter.toString(),
        "cx" to s.checkpointX.toString(),
        "chp" to s.checkpointHp.toString(),
        "cscore" to s.checkpointScore.toString(),
        "ckills" to s.checkpointKills.toString(),
        "completed" to csvInts(s.completedChapters),
        "unlocked" to csvInts(s.unlockedChapters),
        "decisions" to s.decisions.entries.joinToString(",") { "${it.key}:${it.value}" },
        "rescued" to s.rescued.joinToString(","),
        "evidence" to s.evidence.joinToString(","),
        "xp" to s.soldier.xp.toString(),
        "level" to s.soldier.level.toString(),
        "points" to s.soldier.points.toString(),
        "vitality" to s.soldier.vitality.toString(),
        "weapon" to s.soldier.weapon.toString(),
        "tactics" to s.soldier.tactics.toString(),
        "endingId" to s.endingId,
        "endingTitle" to s.endingTitle,
        "missions" to s.missionsCompleted.toString(),
        "kills" to s.enemiesDefeated.toString(),
        "deaths" to s.campaignDeaths.toString(),
        "perfect" to s.perfectExtractions.toString(),
        "totalScore" to s.totalScore.toString(),
        "achievements" to s.achievements.joinToString(","),
        "aftertrace" to s.aftertraceEvents.joinToString(","),
        "scars" to s.realityScars.joinToString(","),
        "consequences" to s.consequenceEvents.joinToString(","),
        "relationships" to s.relationshipStates.joinToString(","),
        "companions" to s.companionStates.joinToString(","),
        "discoveries" to s.explorationDiscoveries.joinToString(","),
        "horror" to s.horrorEvents.joinToString(","),
        "world" to s.livingWorldChanges.joinToString(","),
        "inventory" to s.inventoryItems.joinToString(","),
        "attachments" to s.weaponAttachments.joinToString(","),
        "cosmetics" to s.cosmetics.joinToString(","),
    )

    private fun campaignFromMap(m: Map<String, String>): CampaignSave {
        val decisions = LinkedHashMap<String, String>()
        m["decisions"]?.split(',')?.forEach { entry ->
            val sep = entry.indexOf(':')
            if (sep > 0) decisions[entry.substring(0, sep)] = entry.substring(sep + 1)
        }
        return CampaignSave(
            started = m["started"]?.toBooleanStrictOrNull() ?: false,
            chapter = m["chapter"]?.toIntOrNull() ?: 1,
            checkpointX = m["cx"]?.toFloatOrNull() ?: 150f,
            checkpointHp = m["chp"]?.toIntOrNull() ?: GameConstants.PLAYER_MAX_HP,
            checkpointScore = m["cscore"]?.toIntOrNull() ?: 0,
            checkpointKills = m["ckills"]?.toIntOrNull() ?: 0,
            completedChapters = parseIntSet(m["completed"]),
            unlockedChapters = parseIntSet(m["unlocked"]).ifEmpty { setOf(1) },
            decisions = decisions,
            rescued = parseStringSet(m["rescued"]),
            evidence = parseStringSet(m["evidence"]),
            soldier = SoldierProgress(
                xp = m["xp"]?.toIntOrNull() ?: 0,
                level = m["level"]?.toIntOrNull() ?: 1,
                points = m["points"]?.toIntOrNull() ?: 0,
                vitality = m["vitality"]?.toIntOrNull() ?: 0,
                weapon = m["weapon"]?.toIntOrNull() ?: 0,
                tactics = m["tactics"]?.toIntOrNull() ?: 0,
            ),
            endingId = m["endingId"] ?: "",
            endingTitle = m["endingTitle"] ?: "",
            missionsCompleted = m["missions"]?.toIntOrNull() ?: 0,
            enemiesDefeated = m["kills"]?.toIntOrNull() ?: 0,
            campaignDeaths = m["deaths"]?.toIntOrNull() ?: 0,
            perfectExtractions = m["perfect"]?.toIntOrNull() ?: 0,
            totalScore = m["totalScore"]?.toIntOrNull() ?: 0,
            achievements = parseStringSet(m["achievements"]),
            aftertraceEvents = parseStringSet(m["aftertrace"]),
            realityScars = parseStringSet(m["scars"]),
            consequenceEvents = parseStringSet(m["consequences"]),
            relationshipStates = parseStringSet(m["relationships"]),
            companionStates = parseStringSet(m["companions"]),
            explorationDiscoveries = parseStringSet(m["discoveries"]),
            horrorEvents = parseStringSet(m["horror"]),
            livingWorldChanges = parseStringSet(m["world"]),
            inventoryItems = parseStringSet(m["inventory"]),
            weaponAttachments = parseStringSet(m["attachments"]),
            cosmetics = parseStringSet(m["cosmetics"]),
        )
    }

    private fun endlessToMap(s: EndlessSave): Map<String, String> = linkedMapOf(
        "v" to "1",
        "highScore" to s.highScore.toString(),
        "bestWave" to s.bestWave.toString(),
        "bestTime" to s.bestTimeSeconds.toString(),
        "bestKills" to s.bestKills.toString(),
        "totalRuns" to s.totalRuns.toString(),
        "totalKills" to s.totalKills.toString(),
        "totalTime" to s.totalTimeSeconds.toString(),
    )

    private fun endlessFromMap(m: Map<String, String>): EndlessSave = EndlessSave(
        highScore = m["highScore"]?.toIntOrNull() ?: 0,
        bestWave = m["bestWave"]?.toIntOrNull() ?: 0,
        bestTimeSeconds = m["bestTime"]?.toFloatOrNull() ?: 0f,
        bestKills = m["bestKills"]?.toIntOrNull() ?: 0,
        totalRuns = m["totalRuns"]?.toIntOrNull() ?: 0,
        totalKills = m["totalKills"]?.toIntOrNull() ?: 0,
        totalTimeSeconds = m["totalTime"]?.toFloatOrNull() ?: 0f,
    )

    private fun settingsToMap(s: GameSettings): Map<String, String> = linkedMapOf(
        "v" to "1",
        "music" to s.musicVolume.toString(),
        "sfx" to s.sfxVolume.toString(),
        "muted" to s.muted.toString(),
        "haptics" to s.haptics.toString(),
        "hq" to s.highQuality.toString(),
        "scale" to s.controlScalePercent.toString(),
        "alpha" to s.controlAlphaPercent.toString(),
        "shake" to s.screenShake.toString(),
        "tutorial" to s.tutorialSeen.toString(),
        "intro" to s.introSeen.toString(),
        "subSize" to s.subtitleSizePercent.toString(),
        "subBg" to s.subtitleBackground.toString(),
        "gfx" to s.graphicsQuality.toString(),
    )

    private fun settingsFromMap(m: Map<String, String>): GameSettings = GameSettings(
        musicVolume = m["music"]?.toIntOrNull() ?: 70,
        sfxVolume = m["sfx"]?.toIntOrNull() ?: 80,
        muted = m["muted"]?.toBooleanStrictOrNull() ?: false,
        haptics = m["haptics"]?.toBooleanStrictOrNull() ?: true,
        highQuality = m["hq"]?.toBooleanStrictOrNull() ?: true,
        controlScalePercent = m["scale"]?.toIntOrNull() ?: 100,
        controlAlphaPercent = m["alpha"]?.toIntOrNull() ?: 75,
        screenShake = m["shake"]?.toBooleanStrictOrNull() ?: true,
        tutorialSeen = m["tutorial"]?.toBooleanStrictOrNull() ?: false,
        introSeen = m["intro"]?.toBooleanStrictOrNull() ?: false,
        subtitleSizePercent = m["subSize"]?.toIntOrNull() ?: 100,
        subtitleBackground = m["subBg"]?.toBooleanStrictOrNull() ?: true,
        graphicsQuality = m["gfx"]?.toIntOrNull() ?: 2,
    )

    // ---- low-level IO ----

    /** Reads the main file, then the backup if the main file is corrupt or missing. */
    private fun loadMap(fileName: String): Map<String, String>? {
        val main = File(dir, fileName)
        val validMain = readValid(main)
        if (validMain != null) return validMain
        val bak = File(dir, "$fileName.bak")
        val validBak = readValid(bak)
        if (validBak != null) {
            val restored = LinkedHashMap(validBak)
            restored[KEY_SOURCE] = "bak"
            return restored
        }
        return null
    }

    private fun readValid(file: File): Map<String, String>? {
        if (!file.isFile) return null
        return try {
            val text = file.readText(Charsets.UTF_8)
            SaveCodec.decode(text)
        } catch (_: Exception) {
            null
        }
    }

    private fun writeAtomic(fileName: String, content: String) {
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, fileName)
        val tmp = File(dir, "$fileName.tmp")
        val bak = File(dir, "$fileName.bak")
        try {
            FileOutputStream(tmp).use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
                out.fd.sync()
            }
            if (target.isFile && readValid(target) != null) {
                val backupTmp = File(dir, "$fileName.bak.tmp")
                target.copyTo(backupTmp, overwrite = true)
                if (!backupTmp.renameTo(bak)) {
                    target.copyTo(bak, overwrite = true)
                    backupTmp.delete()
                }
            }
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
        } catch (_: Exception) {
            // Storage failure must never crash gameplay. In-memory state stays valid.
            tmp.delete()
        }
    }

    private fun csvInts(set: Set<Int>): String = set.sorted().joinToString(",")
    private fun parseIntSet(raw: String?): Set<Int> =
        raw?.split(',')?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
    private fun parseStringSet(raw: String?): Set<String> =
        raw?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()

    companion object {
        const val FILE_CAMPAIGN = "campaign.sav"
        const val FILE_ENDLESS = "endless.sav"
        const val FILE_SETTINGS = "settings.sav"
        private const val KEY_SOURCE = "__source"
    }
}
