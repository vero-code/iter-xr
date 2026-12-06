package com.iterxr.app.state

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iterxr.app.BuildConfig
import com.iterxr.app.ai.ConciergeResult
import com.iterxr.app.ai.GeminiConciergeClient
import com.iterxr.app.audio.RoyalAudioEngine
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
class IterXRAppState(initialApiKey: String = BuildConfig.GEMINI_API_KEY) {
    var activeTab by mutableStateOf(IterXRTab.EXPLORE)
    var selectedRegion by mutableStateOf(CastleRegion.ALL)
    var searchQuery by mutableStateOf("")

    var selectedCastleId by mutableStateOf(CastleCatalog.featured.first().id)
    var selectedSuiteId by mutableStateOf(CastleCatalog.featured.first().suites.first().id)
    var selectedMood by mutableStateOf(CastleCatalog.featured.first().defaultMood)

    var nights by mutableIntStateOf(2)
    var guests by mutableIntStateOf(2)
    var is3DShowcaseOpen by mutableStateOf(false)
    var activeSpatialNote by mutableStateOf<String?>(null)
    var soundEnabled by mutableStateOf(true)

    var lastConfirmedPassCode by mutableStateOf<String?>(null)

    var conciergeQuery by mutableStateOf("")
    var activeSuggestion by mutableStateOf<ConciergeSuggestion>(CastleCatalog.conciergePresets.first())
    var isCurating by mutableStateOf(false)
    var conciergeNotice by mutableStateOf<String?>(null)
    var geminiApiKey by mutableStateOf(initialApiKey.trim())

    val hasLiveApiKey: Boolean
        get() = geminiApiKey.isNotBlank()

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

    fun loadPersistedApiKey(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GEMINI_API, null)?.trim()
        if (!saved.isNullOrEmpty()) {
            geminiApiKey = saved
        }
    }

    fun saveApiKey(context: Context, key: String) {
        val cleaned = key.trim()
        geminiApiKey = cleaned
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_GEMINI_API, cleaned).apply()
        conciergeNotice = if (cleaned.isNotEmpty()) {
            "Gemini API key saved — Live Frontier AI mode enabled."
        } else {
            "API key cleared — using instant Offline Demo Mode."
        }
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        RoyalAudioEngine.isEnabled = soundEnabled
        if (soundEnabled) {
            RoyalAudioEngine.playBeaconSelectPing()
        }
    }

    fun setMood(mood: LightingMood) {
        if (selectedMood != mood) {
            selectedMood = mood
            RoyalAudioEngine.playMoodShiftCue(mood)
        }
    }

    fun selectCastle(castle: CastleListing) {
        selectedCastleId = castle.id
        selectedSuiteId = castle.suites.first().id
        selectedMood = castle.defaultMood
        activeSpatialNote = null
        lastConfirmedPassCode = null
        if (guests > selectedSuite.maxGuests) {
            guests = selectedSuite.maxGuests
        }
        RoyalAudioEngine.playBeaconSelectPing()
    }

    fun selectSuite(suite: CastleSuite) {
        selectedSuiteId = suite.id
        lastConfirmedPassCode = null
        if (guests > suite.maxGuests) {
            guests = suite.maxGuests
        }
        RoyalAudioEngine.playBeaconSelectPing()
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
        RoyalAudioEngine.playRoyalPassChime()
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
        conciergeNotice = null
        activeSuggestion = GeminiConciergeClient.buildSmartOfflineSuggestion(text)
    }

    suspend fun requestConciergeCuration(rawPrompt: String) {
        val text = rawPrompt.trim()
        if (text.isEmpty()) return
        isCurating = true
        conciergeNotice = null
        try {
            when (val result = GeminiConciergeClient.curateStay(text, geminiApiKey)) {
                is ConciergeResult.LiveSuccess -> {
                    activeSuggestion = result.suggestion
                    conciergeNotice = null
                }
                is ConciergeResult.OfflineFallback -> {
                    activeSuggestion = result.suggestion
                    conciergeNotice = result.fallbackNotice
                }
            }
        } finally {
            isCurating = false
        }
    }

    fun applySuggestionAndExplore(suggestion: ConciergeSuggestion) {
        val castle = CastleCatalog.findById(suggestion.castleId)
        val suite = castle.suites.firstOrNull { it.id == suggestion.suiteId } ?: castle.suites.first()
        selectedRegion = CastleRegion.ALL
        searchQuery = ""
        selectedCastleId = castle.id
        selectedSuiteId = suite.id
        selectedMood = suggestion.recommendedMood
        nights = suggestion.recommendedNights.coerceIn(1, 14)
        guests = suggestion.recommendedGuests.coerceIn(1, suite.maxGuests)
        activeSpatialNote = suggestion.spatialHighlightNote.takeIf { it.isNotBlank() }
        lastConfirmedPassCode = null
        activeTab = IterXRTab.EXPLORE
    }

    companion object {
        private const val PREFS_NAME = "iterxr_ai_prefs"
        private const val KEY_GEMINI_API = "gemini_api_key"
    }
}
