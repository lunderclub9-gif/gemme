package com.example

import com.example.game.CinematicAudioEngine
import com.example.game.CinematicCueStyle
import com.example.game.CinematicScene
import com.example.game.CinematicScore
import com.example.game.CinematicScript
import com.example.game.GameSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class CinematicTest {

    @Test
    fun timelineIsBetween60And90SecondsWithAllSixScenes() {
        val total = CinematicScript.TOTAL_DURATION
        assertTrue("Opening must be 60-90 seconds", total in 60f..90f)
        assertEquals(CinematicScene.DARKNESS, CinematicScript.sceneAt(0f))
        assertEquals(CinematicScene.FALL, CinematicScript.sceneAt(5f))
        assertEquals(CinematicScene.NIGHTMARE, CinematicScript.sceneAt(20f))
        assertEquals(CinematicScene.ELIAS, CinematicScript.sceneAt(30f))
        assertEquals(CinematicScene.SIGNAL, CinematicScript.sceneAt(45f))
        assertEquals(CinematicScene.TITLE, CinematicScript.sceneAt(66f))
        // Scene lengths: 5 / 15 / 10 / 15 / 21 / 7 = 73 seconds.
        assertEquals(5f, CinematicScript.DARKNESS_END, 0.001f)
        assertEquals(15f, CinematicScript.FALL_END - CinematicScript.DARKNESS_END, 0.001f)
        assertEquals(10f, CinematicScript.NIGHTMARE_END - CinematicScript.FALL_END, 0.001f)
        assertEquals(15f, CinematicScript.ELIAS_END - CinematicScript.NIGHTMARE_END, 0.001f)
        assertEquals(21f, CinematicScript.SIGNAL_END - CinematicScript.ELIAS_END, 0.001f)
        val titleDur = CinematicScript.TOTAL_DURATION - CinematicScript.SIGNAL_END
        assertTrue("Title card must last 5-10 seconds", titleDur in 5f..10f)
        assertFalse(CinematicScript.isFinished(72.9f))
        assertTrue(CinematicScript.isFinished(CinematicScript.TOTAL_DURATION))
    }

    @Test
    fun subtitlesAreReadableNonOverlappingAndContainRequiredDialogue() {
        val cues = CinematicScript.cues
        assertTrue(cues.size >= 12)
        for (i in cues.indices) {
            val c = cues[i]
            assertTrue("Cue ${c.text} needs at least 1.5s", c.end - c.start >= 1.5f)
            assertTrue("Cue must stay readable: ${c.text}", c.text.length <= 85)
            assertTrue(c.text.isNotBlank() && c.speaker.isNotBlank())
            if (i > 0) assertTrue("Cues must not overlap", c.start >= cues[i - 1].end)
        }
        val signal = cues.filter { it.start >= 45f }
        assertEquals(6, signal.size)
        assertTrue(signal.any { it.style == CinematicCueStyle.RADIO && it.text.contains("unidentified transmission from Sector 09") })
        assertTrue(signal.any { it.text == "Repeat the source." && it.style == CinematicCueStyle.ELIAS })
        assertTrue(signal.any { it.text.contains("Lena Voss") })
        assertTrue(signal.any { it.text.contains("missing since the breach") })
        assertTrue(signal.any { it.text.contains("immediate deployment") })
        assertTrue(signal.any { it.text == "I'm going in." })

        val at = CinematicScript.cueAt(48f)
        assertNotNull(at)
        assertEquals(CinematicCueStyle.RADIO, at!!.style)
        assertNull("Dramatic pause before Elias answers", CinematicScript.cueAt(56.2f))
        assertEquals("I'm going in.", CinematicScript.cueAt(64f)?.text)
        assertNull(CinematicScript.cueAt(74f))
    }

    @Test
    fun platesAndTaglinesCoverOpeningCharacterAndTitle() {
        val ids = CinematicScript.plates.map { it.id }
        assertTrue(ids.containsAll(listOf("year", "location", "name", "callsign")))
        assertEquals("YEAR 2049", CinematicScript.plates.first { it.id == "year" }.title)
        val loc = CinematicScript.plates.first { it.id == "location" }
        assertTrue(loc.title.contains("KESTREL CITY") && loc.title.contains("SECTOR 09"))
        val name = CinematicScript.plates.first { it.id == "name" }
        assertEquals("ELIAS VOSS", name.title)
        assertTrue(name.start >= 30f && name.end <= 45f)
        assertEquals("CALLSIGN: WRAITH", CinematicScript.plates.first { it.id == "callsign" }.title)
        assertEquals(listOf("ONE SIGNAL.", "ONE MISSION.", "NO WAY BACK."), CinematicScript.taglines.map { it.second })
        assertTrue(CinematicScript.taglines.all { it.first > 66f && it.first < CinematicScript.TOTAL_DURATION })
    }

    @Test
    fun cinematicAudioRespectsMuteAndVolumeSettings() {
        assertEquals(0f, CinematicAudioEngine.gainFor(GameSettings(muted = true, musicVolume = 100, sfxVolume = 100)), 0.0001f)
        assertEquals(0f, CinematicAudioEngine.gainFor(GameSettings(musicVolume = 0, sfxVolume = 0)), 0.0001f)
        assertEquals(1f, CinematicAudioEngine.gainFor(GameSettings(musicVolume = 100, sfxVolume = 100)), 0.0001f)
        assertEquals(0.5f, CinematicAudioEngine.gainFor(GameSettings(musicVolume = 50, sfxVolume = 50)), 0.0001f)
        val louder = CinematicAudioEngine.gainFor(GameSettings(musicVolume = 20, sfxVolume = 80))
        val quieter = CinematicAudioEngine.gainFor(GameSettings(musicVolume = 0, sfxVolume = 20))
        assertTrue(louder > quieter)
    }

    @Test
    fun synthesizedScoreCoversTheWholeFilmAndIsAudible() {
        val pcm = CinematicScore.build()
        val expected = (CinematicScript.TOTAL_DURATION * CinematicScore.SAMPLE_RATE).toInt()
        assertEquals(expected, pcm.size)
        var peak = 0
        for (i in pcm.indices) {
            val v = abs(pcm[i].toInt())
            if (v > peak) peak = v
        }
        assertTrue("Score must be audible", peak > 8000)
        assertTrue("Score must not clip", peak <= 32767)
        var openPeak = 0
        for (i in CinematicScore.SAMPLE_RATE until CinematicScore.SAMPLE_RATE * 4) {
            openPeak = maxOf(openPeak, abs(pcm[i].toInt()))
        }
        var endPeak = 0
        for (i in CinematicScore.SAMPLE_RATE * 66 until CinematicScore.SAMPLE_RATE * 70) {
            endPeak = maxOf(endPeak, abs(pcm[i].toInt()))
        }
        assertTrue("Opening ambience must be present", openPeak > 1500)
        assertTrue("Title theme must be present", endPeak > 4000)
    }
}
