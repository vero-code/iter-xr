package com.iterxr.app

import com.iterxr.app.data.CastleCatalog
import com.iterxr.app.data.CastleRegion
import com.iterxr.app.data.LightingMood
import com.iterxr.app.state.IterXRAppState
import com.iterxr.app.state.IterXRTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IterXRStateTest {

    @Test
    fun regionAndSearchFilterWorks() {
        val state = IterXRAppState()
        assertEquals(4, state.filteredCastles.size)

        state.selectedRegion = CastleRegion.SCOTLAND
        assertEquals(1, state.filteredCastles.size)
        assertEquals("eilean_dorn", state.filteredCastles.first().id)

        state.selectedRegion = CastleRegion.ALL
        state.searchQuery = "thermal"
        assertEquals(1, state.filteredCastles.size)
        assertEquals("falkenstein", state.filteredCastles.first().id)
    }

    @Test
    fun suiteSelectionUpdatesRateAndTotal() {
        val state = IterXRAppState()
        val valombre = CastleCatalog.findById("valombre")
        state.selectCastle(valombre)
        state.nights = 3
        assertEquals(420, state.nightlyRateEur)
        assertEquals(1260, state.totalStayEur)

        val tapestrySuite = valombre.suites[1] // +95/night
        state.selectSuite(tapestrySuite)
        assertEquals(515, state.nightlyRateEur)
        assertEquals(1545, state.totalStayEur)
    }

    @Test
    fun confirmAndCancelReservationUpdatesState() {
        val state = IterXRAppState()
        val pass = state.confirmCurrentReservation()
        assertTrue(pass.passCode.startsWith("ITER-"))
        assertEquals(1, state.reservations.size)
        assertTrue(state.isCastleReserved(state.selectedCastleId))

        state.cancelReservation(pass.passCode)
        assertTrue(state.reservations.isEmpty())
        assertFalse(state.isCastleReserved(state.selectedCastleId))
    }

    @Test
    fun conciergePromptAppliesMatchingCastleAndSwitchesTab() {
        val state = IterXRAppState()
        state.activeTab = IterXRTab.CONCIERGE
        state.submitConciergePrompt("Looking for an alpine castle with thermal spa and snow")
        assertEquals("falkenstein", state.activeSuggestion.castleId)
        assertEquals(LightingMood.MORNING, state.activeSuggestion.recommendedMood)

        state.applySuggestionAndExplore(state.activeSuggestion)
        assertEquals(IterXRTab.EXPLORE, state.activeTab)
        assertEquals("falkenstein", state.selectedCastleId)
        assertEquals("falk_thermal", state.selectedSuiteId)
    }
}
