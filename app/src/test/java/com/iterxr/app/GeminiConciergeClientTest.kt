package com.iterxr.app

import com.iterxr.app.ai.GeminiConciergeClient
import com.iterxr.app.data.LightingMood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiConciergeClientTest {

    @Test
    fun parsesGeminiEnvelopeAndStructuredJson() {
        val innerJson = """
            {
              "castleId": "falkenstein",
              "suiteId": "falk_thermal",
              "recommendedMood": "TORCHLIT_NIGHT",
              "recommendedNights": 4,
              "recommendedGuests": 3,
              "rationale": "Snowy alpine stronghold with a private glowing mineral soaking pool.",
              "spatialHighlightNote": "Inspect the turquoise thermal terrace on the West Cliff Wing.",
              "itineraryDays": [
                "Day 1: Alpine sunset arrival and thermal bath soak.",
                "Day 2: Summit tower breakfast and ridge panorama."
              ]
            }
        """.trimIndent()

        val escapedInner = com.iterxr.app.ai.SimpleJson.escapeString(innerJson)
        val envelope = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": $escapedInner }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val extracted = GeminiConciergeClient.extractGeminiTextPayload(envelope)
        assertNotNull(extracted)

        val suggestion = GeminiConciergeClient.parseStructuredSuggestion(
            rawModelJson = extracted!!,
            originalPrompt = "Snowy alpine thermal retreat",
        )
        assertEquals("falkenstein", suggestion.castleId)
        assertEquals("falk_thermal", suggestion.suiteId)
        assertEquals(LightingMood.TORCHLIT_NIGHT, suggestion.recommendedMood)
        assertEquals(4, suggestion.recommendedNights)
        assertEquals(3, suggestion.recommendedGuests)
        assertEquals(2, suggestion.customItineraryDays.size)
        assertTrue(suggestion.spatialHighlightNote.contains("West Cliff Wing"))
        assertEquals("Live · Gemini AI", suggestion.sourceLabel)
    }

    @Test
    fun selectsNewestGenerateContentModelDynamically() {
        val modelsResponse = """
            {
              "models": [
                {"name": "models/gemini-2.0-flash", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-3.8-flash", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-embedding-001", "supportedGenerationMethods": ["embedContent"]}
              ]
            }
        """.trimIndent()
        assertEquals("gemini-3.8-flash", GeminiConciergeClient.pickBestModelFromListJson(modelsResponse))
    }

    @Test
    fun stripsMarkdownCodeFencesAndClampsInvalidValues() {
        val fenced = """
            ```json
            {
              "castleId": "unknown_castle",
              "suiteId": "nonexistent_suite",
              "recommendedMood": "SUNSET",
              "recommendedNights": 99,
              "recommendedGuests": 12,
              "rationale": "Fallback test"
            }
            ```
        """.trimIndent()

        val parsed = GeminiConciergeClient.parseStructuredSuggestion(fenced, "test")
        assertEquals("valombre", parsed.castleId)
        assertEquals("valombre_turret", parsed.suiteId)
        assertEquals(LightingMood.GOLDEN_SUNSET, parsed.recommendedMood)
        assertEquals(14, parsed.recommendedNights)
        assertEquals(2, parsed.recommendedGuests) // clamped to valombre_turret maxGuests = 2
    }

    @Test
    fun smartOfflineParserExtractsNightsGuestsMoodAndFamilySuite() {
        val suggestion = GeminiConciergeClient.buildSmartOfflineSuggestion(
            "Family castle in Tuscany with wine vault for 4 guests and 5 nights in the morning",
        )
        assertEquals("solterra", suggestion.castleId)
        assertEquals("sol_cellar", suggestion.suiteId) // fits 4 guests
        assertEquals(LightingMood.MORNING, suggestion.recommendedMood)
        assertEquals(5, suggestion.recommendedNights)
        assertEquals(4, suggestion.recommendedGuests)
        assertEquals("Offline Demo Mode", suggestion.sourceLabel)
    }
}
