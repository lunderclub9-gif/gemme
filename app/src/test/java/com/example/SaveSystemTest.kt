package com.example

import com.example.game.CampaignSave
import com.example.game.EndlessSave
import com.example.game.GameSettings
import com.example.game.SaveCodec
import com.example.game.SaveRepository
import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SaveSystemTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun repo(): SaveRepository = SaveRepository(temp.root)

    @Test
    fun codecRoundTripsValuesAndRejectsTampering() {
        val encoded = SaveCodec.encode(mapOf("name" to "Elias Voss", "note" to "line1\nline2=weird\\value", "chapter" to "4"))
        val decoded = SaveCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals("Elias Voss", decoded!!["name"])
        assertEquals("line1\nline2=weird\\value", decoded["note"])
        assertEquals("4", decoded["chapter"])

        val tampered = encoded.replace("chapter=4", "chapter=12")
        assertNull("Tampered data must fail the checksum", SaveCodec.decode(tampered))
        assertNull(SaveCodec.decode("not a save file"))
    }

    @Test
    fun campaignSaveRoundTripsAllProgressFields() {
        val save = CampaignSave(
            started = true,
            chapter = 5,
            checkpointX = 1520f,
            checkpointHp = 70,
            checkpointScore = 1240,
            checkpointKills = 12,
            completedChapters = setOf(1, 2, 3, 4),
            unlockedChapters = setOf(1, 2, 3, 4, 5),
            decisions = mapOf("ch2_evac" to "evac_families", "ch4_gate" to "open_gate"),
            rescued = setOf("specter", "ash_families"),
            evidence = setOf("ch1_log", "ch3_zero", "ch3_memo"),
            soldier = SoldierProgress(xp = 640, level = 3, points = 2, vitality = 1, weapon = 2, tactics = 0),
            missionsCompleted = 4,
            enemiesDefeated = 88,
            campaignDeaths = 2,
            perfectExtractions = 1,
            totalScore = 9800,
            achievements = setOf("first_deployment", "first_victory"),
        )
        val repository = repo()
        repository.saveCampaign(save)
        val loaded = repository.loadCampaign()
        assertFalse(loaded.usedDefaults)
        assertEquals(save, loaded.data)
    }

    @Test
    fun endlessAndSettingsPersistSeparatelyFromCampaign() {
        val repository = repo()
        val campaign = CampaignSave(started = true, chapter = 3, checkpointX = 900f, checkpointScore = 400, checkpointKills = 6)
        repository.saveCampaign(campaign)
        val campaignFileBefore = repository.campaignFile().readText()

        val endless = EndlessSave().recordRun(score = 1500, wave = 4, timeSeconds = 61.5f, kills = 22)
        repository.saveEndless(endless)
        val loadedEndless = repository.loadEndless()
        assertEquals(1500, loadedEndless.data.highScore)
        assertEquals(4, loadedEndless.data.bestWave)
        assertEquals(61.5f, loadedEndless.data.bestTimeSeconds, 0.01f)
        assertEquals(22, loadedEndless.data.bestKills)
        assertEquals(1, loadedEndless.data.totalRuns)

        val second = loadedEndless.data.recordRun(score = 900, wave = 6, timeSeconds = 45f, kills = 10)
        assertEquals(1500, second.highScore)
        assertEquals(6, second.bestWave)
        assertEquals(2, second.totalRuns)
        assertEquals(32, second.totalKills)

        assertEquals("Endless must not touch campaign data", campaignFileBefore, repository.campaignFile().readText())
        assertEquals(campaign, repository.loadCampaign().data)

        val settings = GameSettings(musicVolume = 35, sfxVolume = 55, muted = true, haptics = false, highQuality = false, controlScalePercent = 120, controlAlphaPercent = 45, screenShake = false, tutorialSeen = true)
        repository.saveSettings(settings)
        assertEquals(settings, repository.loadSettings().data)
    }

    @Test
    fun corruptMainFileRecoversFromBackup() {
        val repository = repo()
        val v1 = CampaignSave(started = true, chapter = 2, checkpointX = 760f, checkpointScore = 300, checkpointKills = 3)
        val v2 = v1.copy(chapter = 3, checkpointX = 1520f, checkpointScore = 700, checkpointKills = 7)
        repository.saveCampaign(v1)
        repository.saveCampaign(v2)
        repository.campaignFile().writeText("RRS1\nchapter=99\ngarbage without checksum\n")
        val loaded = repository.loadCampaign()
        assertTrue(loaded.recoveredFromBackup)
        assertEquals(v1, loaded.data)
    }

    @Test
    fun fullyCorruptSaveFallsBackToSensibleDefaultsWithoutCrashing() {
        val repository = repo()
        repository.saveSettings(GameSettings(musicVolume = 20, muted = true))
        val settingsFile = File(temp.root, SaveRepository.FILE_SETTINGS)
        settingsFile.writeText("corrupted binary junk")
        File(temp.root, SaveRepository.FILE_SETTINGS + ".bak").writeText("also broken")
        val loadedSettings = repository.loadSettings()
        assertTrue(loadedSettings.usedDefaults)
        assertEquals(GameSettings(), loadedSettings.data)

        val loadedCampaign = repository.loadCampaign()
        assertTrue(loadedCampaign.usedDefaults)
        assertFalse(loadedCampaign.data.started)
        assertEquals(1, loadedCampaign.data.chapter)
    }

    @Test
    fun sanitizeClampsInvalidCampaignFields() {
        val corrupt = CampaignSave(
            chapter = 99,
            checkpointX = -500f,
            checkpointHp = 5000,
            completedChapters = setOf(0, 3, 99),
            soldier = SoldierProgress(points = -3, weapon = 12),
        ).sanitized()
        assertEquals(12, corrupt.chapter)
        assertTrue(corrupt.checkpointX >= 20f)
        assertEquals(999, corrupt.checkpointHp)
        assertEquals(setOf(3), corrupt.completedChapters)
        assertEquals(0, corrupt.soldier.points)
        assertEquals(3, corrupt.soldier.weapon)
        assertTrue(corrupt.unlockedChapters.contains(1))
        assertTrue(corrupt.unlockedChapters.contains(4))
    }
}
