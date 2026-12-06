package com.iterxr.app.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iterxr.app.data.CastleCatalog
import com.iterxr.app.data.CastleListing
import com.iterxr.app.data.CastleRegion
import com.iterxr.app.data.CastleSuite
import com.iterxr.app.data.ConciergeSuggestion
import com.iterxr.app.data.LightingMood
import com.iterxr.app.data.RoyalReservation

enum class IterXRTab(val label: String) {
    EXPLORE("Explore"),
    CONCIERGE("AI Concierge"),
    JOURNEYS("My Journeys"),
}

@Stable
class IterXRAppState {
    var activeTab by mutableStateOf(IterXRTab.EXPLORE)
    var selectedRegion by mutableStateOf(CastleRegion.ALL)
    var searchQuery by mutableStateOf("")

    var selectedCastleId by mutableStateOf(CastleCatalog.featured.first().id)
    var selectedSuiteId by mutableStateOf(CastleCatalog.featured.first().suites.first().id)
    var selectedMood by mutableStateOf(CastleCatalog.featured.first().defaultMood)

    var nights by mutableIntStateOf(2)
    var guests by mutableIntStateOf(2)
    var is3DShowcaseOpen by mutableStateOf(false)

    var lastConfirmedPassCode by mutableStateOf<String?>(null)

    var conciergeQuery by mutableStateOf("")
    var activeSuggestion by mutableStateOf<ConciergeSuggestion>(CastleCatalog.conciergePresets.first())

    val reservations = mutableStateListOf<RoyalReservation>()
    private var passCounter = 4820

    val filteredCastles: List<CastleListing>
        get() {
            val q = searchQuery.trim().lowercase()
            return CastleCatalog.featured.filter { castle ->
                val matchesRegion = selectedRegion == CastleRegion.ALL || castle.regionFilter == selectedRegion
                val matchesQuery = q.isEmpty() ||
                    castle.name.lowercase().contains(q) ||
                    castle.region.lowercase().contains(q) ||
                    castle.highlight.lowercase().contains(q) ||
                    castle.amenities.any { it.lowercase().contains(q) }
                matchesRegion && matchesQuery
            }
        }

    val selectedCastle: CastleListing
        get() = CastleCatalog.findById(selectedCastleId)

    val selectedSuite: CastleSuite
        get() = selectedCastle.suites.firstOrNull { it.id == selectedSuiteId }
            ?: selectedCastle.suites.first()

    val nightlyRateEur: Int
        get() = selectedCastle.basePricePerNightEur + selectedSuite.extraEurPerNight

    val totalStayEur: Int
        get() = nightlyRateEur * nights

    fun selectCastle(castle: CastleListing) {
        selectedCastleId = castle.id
        selectedSuiteId = castle.suites.first().id
        selectedMood = castle.defaultMood
        lastConfirmedPassCode = null
        if (guests > selectedSuite.maxGuests) {
            guests = selectedSuite.maxGuests
        }
    }

    fun selectSuite(suite: CastleSuite) {
        selectedSuiteId = suite.id
        lastConfirmedPassCode = null
        if (guests > suite.maxGuests) {
            guests = suite.maxGuests
        }
    }

    fun isCastleReserved(castleId: String): Boolean =
        reservations.any { it.castleId == castleId }

    fun confirmCurrentReservation(): RoyalReservation {
        passCounter += 1
        val castle = selectedCastle
        val suite = selectedSuite
        val prefix = castle.id.take(3).uppercase()
        val code = "ITER-$prefix-$passCounter"
        val booking = RoyalReservation(
            passCode = code,
            castleId = castle.id,
            castleName = castle.name,
            region = castle.region,
            suiteName = suite.name,
            wing = suite.wing,
            nights = nights,
            guests = guests,
            mood = selectedMood,
            totalEur = totalStayEur,
        )
        reservations.add(0, booking)
        lastConfirmedPassCode = code
        return booking
    }

    fun cancelReservation(passCode: String) {
        reservations.removeAll { it.passCode == passCode }
        if (lastConfirmedPassCode == passCode) {
            lastConfirmedPassCode = null
        }
    }

    fun submitConciergePrompt(rawPrompt: String) {
        val text = rawPrompt.trim()
        if (text.isEmpty()) return
        val lower = text.lowercase()
        val matched = when {
            lower.contains("scot") || lower.contains("loch") || lower.contains("star") || lower.contains("hearth") || lower.contains("winter") || lower.contains("highland") ->
                CastleCatalog.conciergePresets[0]
            lower.contains("alp") || lower.contains("austria") || lower.contains("snow") || lower.contains("spa") || lower.contains("mountain") || lower.contains("thermal") ->
                CastleCatalog.conciergePresets[1]
            lower.contains("france") || lower.contains("loire") || lower.contains("garden") || lower.contains("renaissance") || lower.contains("moat") ->
                CastleCatalog.conciergePresets[2]
            lower.contains("italy") || lower.contains("tuscan") || lower.contains("olive") || lower.contains("bell") || lower.contains("sun") || lower.contains("wine") ->
                CastleCatalog.conciergePresets[3]
            else -> CastleCatalog.conciergePresets.first()
        }
        activeSuggestion = matched.copy(prompt = text)
    }

    fun applySuggestionAndExplore(suggestion: ConciergeSuggestion) {
        val castle = CastleCatalog.findById(suggestion.castleId)
        selectedRegion = CastleRegion.ALL
        searchQuery = ""
        selectedCastleId = castle.id
        selectedSuiteId = suggestion.suiteId
        selectedMood = suggestion.recommendedMood
        nights = suggestion.recommendedNights
        lastConfirmedPassCode = null
        activeTab = IterXRTab.EXPLORE
    }
}
