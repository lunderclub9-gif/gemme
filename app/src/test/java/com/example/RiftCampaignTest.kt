package com.example

import com.example.game.RiftCampaign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RiftCampaignTest {
    @Test
    fun campaignHasFiveOrderedMissions() {
        assertEquals(5, RiftCampaign.missions.size)
        assertEquals((1..5).toList(), RiftCampaign.missions.map { it.number })
        assertEquals(5, RiftCampaign.missions.map { it.id }.distinct().size)
    }

    @Test
    fun customProtagonistAndSquadHaveDistinctCallsigns() {
        assertEquals("Elias Voss", RiftCampaign.protagonist.name)
        assertEquals("WRAITH", RiftCampaign.protagonist.callsign)
        val callsigns = (RiftCampaign.squad + RiftCampaign.protagonist).map { it.callsign }
        assertEquals(callsigns.size, callsigns.distinct().size)
    }

    @Test
    fun openingMissionContainsPlayableBriefingAndRadioDialogue() {
        val first = RiftCampaign.mission(1)
        assertNotNull(first)
        assertEquals("THE LAST SIGNAL", first!!.title)
        assertTrue(first.objective.isNotBlank())
        assertTrue(first.dialogue.size >= 4)
        assertTrue(first.dialogue.all { it.speaker.isNotBlank() && it.text.isNotBlank() })
    }

    @Test
    fun missionLookupReturnsNullForUnknownChapter() {
        assertEquals(null, RiftCampaign.mission(99))
    }
}
