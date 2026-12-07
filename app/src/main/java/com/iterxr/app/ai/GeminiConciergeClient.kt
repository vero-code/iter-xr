package com.iterxr.app.ai

import com.iterxr.app.data.CastleCatalog
import com.iterxr.app.data.ConciergeSuggestion
import com.iterxr.app.data.LightingMood
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

sealed class ConciergeResult {
    data class LiveSuccess(val suggestion: ConciergeSuggestion) : ConciergeResult()
    data class OfflineFallback(
        val suggestion: ConciergeSuggestion,
        val fallbackNotice: String?,
    ) : ConciergeResult()
}

object GeminiConciergeClient {
    private const val MODELS_LIST_URL =
        "https://generativelanguage.googleapis.com/v1beta/models?key=%s"
    private const val ENDPOINT_TEMPLATE =
        "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s"
    private const val FALLBACK_MODEL_ALIAS = "gemini-flash-latest"

    @Volatile
    private var cachedLiveModel: String? = null

    suspend fun curateStay(
        userPrompt: String,
        apiKey: String,
        model: String? = null,
    ): ConciergeResult {
        val trimmedPrompt = userPrompt.trim()
        if (trimmedPrompt.isEmpty()) {
            return ConciergeResult.OfflineFallback(
                suggestion = CastleCatalog.conciergePresets.first(),
                fallbackNotice = null,
            )
        }

        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return ConciergeResult.OfflineFallback(
                suggestion = buildSmartOfflineSuggestion(trimmedPrompt),
                fallbackNotice = null,
            )
        }

        return withContext(Dispatchers.IO) {
            try {
                val targetModel = model?.trim()?.takeIf { it.isNotEmpty() }
                    ?: cachedLiveModel
                    ?: resolveLatestAvailableModel(cleanKey)?.also { cachedLiveModel = it }
                    ?: FALLBACK_MODEL_ALIAS

                val requestBody = buildGeminiRequestJson(trimmedPrompt)
                val url = URL(String.format(ENDPOINT_TEMPLATE, targetModel, cleanKey))
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 12_000
                    readTimeout = 20_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }

                conn.outputStream.use { os ->
                    os.write(requestBody.toByteArray(Charsets.UTF_8))
                }

                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val rawResponse = stream?.use { input ->
                    BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
                }.orEmpty()
                conn.disconnect()

                if (status !in 200..299) {
                    cachedLiveModel = null
                    val errMsg = extractApiError(rawResponse) ?: "HTTP $status"
                    return@withContext ConciergeResult.OfflineFallback(
                        suggestion = buildSmartOfflineSuggestion(trimmedPrompt),
                        fallbackNotice = "Live Gemini unavailable ($errMsg) — served smart offline recommendation.",
                    )
                }

                val contentText = extractGeminiTextPayload(rawResponse)
                    ?: error("Empty candidate text from Gemini response")
                val parsed = parseStructuredSuggestion(
                    rawModelJson = contentText,
                    originalPrompt = trimmedPrompt,
                    sourceLabel = "Live · Gemini AI",
                )
                ConciergeResult.LiveSuccess(parsed)
            } catch (e: Exception) {
                ConciergeResult.OfflineFallback(
                    suggestion = buildSmartOfflineSuggestion(trimmedPrompt),
                    fallbackNotice = "Offline fallback (${e.message ?: "network unreachable"}) — smart demo itinerary ready.",
                )
            }
        }
    }

    private fun resolveLatestAvailableModel(apiKey: String): String? {
        return try {
            val url = URL(String.format(MODELS_LIST_URL, apiKey))
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
            }
            val status = conn.responseCode
            val body = if (status in 200..299) {
                conn.inputStream.use { input ->
                    BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
                }
            } else {
                ""
            }
            conn.disconnect()
            if (body.isEmpty()) return null
            pickBestModelFromListJson(body)
        } catch (_: Exception) {
            null
        }
    }

    internal fun pickBestModelFromListJson(listJson: String): String? {
        val root = SimpleJson.asObject(SimpleJson.parse(listJson)) ?: return null
        val models = SimpleJson.asArray(root["models"]) ?: return null
        val candidates = models.mapNotNull { item ->
            val obj = SimpleJson.asObject(item) ?: return@mapNotNull null
            val rawName = SimpleJson.asString(obj["name"]) ?: return@mapNotNull null
            val shortName = rawName.removePrefix("models/")
            val methods = SimpleJson.asArray(obj["supportedGenerationMethods"])
                ?.mapNotNull { SimpleJson.asString(it) }
                .orEmpty()
            val supportsGenerate = "generateContent" in methods
            val lower = shortName.lowercase()
            val isTextGemini = lower.startsWith("gemini-") &&
                !lower.contains("embedding") &&
                !lower.contains("imagen") &&
                !lower.contains("veo") &&
                !lower.contains("tts") &&
                !lower.contains("audio") &&
                !lower.contains("live")
            if (supportsGenerate && isTextGemini) shortName else null
        }
        if (candidates.isEmpty()) return null

        // Prefer the highest-version general Flash model, otherwise highest-version Gemini model
        val versionRegex = Regex("""gemini-(\d+)(?:\.(\d+))?""")
        fun score(name: String): Triple<Int, Int, Int> {
            val lower = name.lowercase()
            val m = versionRegex.find(lower)
            val major = m?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val minor = m?.groupValues?.get(2)?.toIntOrNull() ?: 0
            val tierBonus = when {
                lower.contains("flash") && !lower.contains("lite") -> 3
                lower.contains("pro") -> 2
                else -> 1
            }
            val stableBonus = if (!lower.contains("exp") && !lower.contains("preview")) 1 else 0
            return Triple(major * 100 + minor, tierBonus, stableBonus)
        }

        return candidates.maxWithOrNull(
            compareBy<String>({ score(it).first }, { score(it).second }, { score(it).third }),
        )
    }

    internal fun buildGeminiRequestJson(userPrompt: String): String {
        val catalogSummary = CastleCatalog.featured.joinToString("\n") { castle ->
            val suitesText = castle.suites.joinToString("; ") { s ->
                "${s.id} (${s.name}, wing=${s.wing}, maxGuests=${s.maxGuests}, +€${s.extraEurPerNight}/n, perks=${s.perks})"
            }
            "- id=${castle.id} | name=${castle.name} | region=${castle.region} | century=${castle.century} | base=€${castle.basePricePerNightEur}/n | highlight=${castle.highlight} | suites=[$suitesText]"
        }

        val systemInstruction = """
            You are the IterXR AI Royal Concierge for a PICO OS 6 spatial castle booking app.
            Given a traveler's request, choose the BEST matching castle, suite, and spatial 3D lighting mood from the catalog below, and craft a vivid, concise 2-to-3 day itinerary plus a 3D spatial inspection tip.

            CATALOG:
            $catalogSummary

            ALLOWED lighting moods: MORNING, GOLDEN_SUNSET, TORCHLIT_NIGHT.

            Respond ONLY with valid JSON matching this exact object shape:
            {
              "castleId": "<one of: valombre, eilean_dorn, falkenstein, solterra>",
              "suiteId": "<exact suite id belonging to that castle>",
              "recommendedMood": "<MORNING | GOLDEN_SUNSET | TORCHLIT_NIGHT>",
              "recommendedNights": <integer 1..7>,
              "recommendedGuests": <integer 1..4>,
              "rationale": "<2 crisp sentences explaining why this castle & suite match the request>",
              "spatialHighlightNote": "<1 short sentence guiding the user what to inspect on the 3D castle diorama>",
              "itineraryDays": ["Day 1: ...", "Day 2: ..."]
            }
        """.trimIndent()

        return """
            {
              "system_instruction": {
                "parts": [{"text": ${SimpleJson.escapeString(systemInstruction)}}]
              },
              "contents": [
                {
                  "role": "user",
                  "parts": [{"text": ${SimpleJson.escapeString(userPrompt)}}]
                }
              ],
              "generationConfig": {
                "temperature": 0.4,
                "responseMimeType": "application/json"
              }
            }
        """.trimIndent()
    }

    internal fun extractGeminiTextPayload(envelopeJson: String): String? {
        val root = SimpleJson.asObject(SimpleJson.parse(envelopeJson)) ?: return null
        val candidates = SimpleJson.asArray(root["candidates"]) ?: return null
        val firstCandidate = SimpleJson.asObject(candidates.firstOrNull()) ?: return null
        val content = SimpleJson.asObject(firstCandidate["content"]) ?: return null
        val parts = SimpleJson.asArray(content["parts"]) ?: return null
        val firstPart = SimpleJson.asObject(parts.firstOrNull()) ?: return null
        return SimpleJson.asString(firstPart["text"])
    }

    private fun extractApiError(errorJson: String): String? {
        return try {
            val root = SimpleJson.asObject(SimpleJson.parse(errorJson)) ?: return null
            val errorObj = SimpleJson.asObject(root["error"]) ?: return null
            SimpleJson.asString(errorObj["message"])?.take(90)
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseStructuredSuggestion(
        rawModelJson: String,
        originalPrompt: String,
        sourceLabel: String = "Live · Gemini AI",
    ): ConciergeSuggestion {
        val cleaned = stripMarkdownCodeFence(rawModelJson)
        val obj = SimpleJson.asObject(SimpleJson.parse(cleaned))
            ?: error("Model output was not a JSON object")

        val requestedCastleId = SimpleJson.asString(obj["castleId"]).orEmpty()
        val castle = CastleCatalog.featured.firstOrNull { it.id == requestedCastleId }
            ?: CastleCatalog.featured.first()

        val requestedSuiteId = SimpleJson.asString(obj["suiteId"]).orEmpty()
        val suite = castle.suites.firstOrNull { it.id == requestedSuiteId }
            ?: castle.suites.first()

        val moodStr = SimpleJson.asString(obj["recommendedMood"]).orEmpty().uppercase()
        val mood = when {
            moodStr.contains("MORNING") -> LightingMood.MORNING
            moodStr.contains("NIGHT") || moodStr.contains("TORCH") -> LightingMood.TORCHLIT_NIGHT
            moodStr.contains("SUNSET") || moodStr.contains("GOLDEN") -> LightingMood.GOLDEN_SUNSET
            else -> castle.defaultMood
        }

        val nights = (SimpleJson.asInt(obj["recommendedNights"]) ?: 2).coerceIn(1, 14)
        val guests = (SimpleJson.asInt(obj["recommendedGuests"]) ?: 2).coerceIn(1, suite.maxGuests)

        val rationale = SimpleJson.asString(obj["rationale"])?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "Curated ${castle.name} and ${suite.name} tailored to your spatial travel request."

        val spatialNote = SimpleJson.asString(obj["spatialHighlightNote"])?.trim().orEmpty()

        val days = SimpleJson.asArray(obj["itineraryDays"])
            ?.mapNotNull { SimpleJson.asString(it)?.trim() }
            ?.filter { it.isNotEmpty() }
            ?.take(4)
            .orEmpty()

        return ConciergeSuggestion(
            prompt = originalPrompt,
            castleId = castle.id,
            suiteId = suite.id,
            recommendedMood = mood,
            recommendedNights = nights,
            recommendedGuests = guests,
            rationale = rationale,
            customItineraryDays = days,
            spatialHighlightNote = spatialNote,
            sourceLabel = sourceLabel,
        )
    }

    internal fun buildSmartOfflineSuggestion(rawPrompt: String): ConciergeSuggestion {
        val text = rawPrompt.trim()
        val lower = text.lowercase()

        val base = when {
            lower.contains("scot") || lower.contains("loch") || lower.contains("star") ||
                lower.contains("hearth") || lower.contains("winter") || lower.contains("highland") ||
                lower.contains("whisky") || lower.contains("aurora") ->
                CastleCatalog.conciergePresets[0]

            lower.contains("alp") || lower.contains("austria") || lower.contains("snow") ||
                lower.contains("spa") || lower.contains("mountain") || lower.contains("thermal") ||
                lower.contains("peak") || lower.contains("sauna") ->
                CastleCatalog.conciergePresets[1]

            lower.contains("france") || lower.contains("loire") || lower.contains("garden") ||
                lower.contains("renaissance") || lower.contains("moat") || lower.contains("romantic") ->
                CastleCatalog.conciergePresets[2]

            lower.contains("italy") || lower.contains("tuscan") || lower.contains("olive") ||
                lower.contains("bell") || lower.contains("sun") || lower.contains("wine") ||
                lower.contains("cypress") ->
                CastleCatalog.conciergePresets[3]

            else -> CastleCatalog.conciergePresets.first()
        }

        val castle = CastleCatalog.findById(base.castleId)

        // Extract optional mood override from user prompt (strip "N nights" duration first)
        val moodText = lower.replace(Regex("""\d{1,2}\s*-?\s*nights?"""), " ")
        val parsedMood = when {
            moodText.contains("morning") || moodText.contains("dawn") || moodText.contains("crisp") || moodText.contains("sunrise") ->
                LightingMood.MORNING
            moodText.contains("sunset") || moodText.contains("dusk") || moodText.contains("golden") ->
                LightingMood.GOLDEN_SUNSET
            moodText.contains("night") || moodText.contains("torch") || moodText.contains("star") || moodText.contains("aurora") || moodText.contains("midnight") ->
                LightingMood.TORCHLIT_NIGHT
            else -> base.recommendedMood
        }

        // Extract optional nights ("3 nights", "5-night") and guests ("4 guests", "family")
        val nightsMatch = Regex("""(\d{1,2})\s*-?\s*night""").find(lower)
        val parsedNights = nightsMatch?.groupValues?.get(1)?.toIntOrNull()?.coerceIn(1, 14)
            ?: base.recommendedNights

        val guestsMatch = Regex("""(\d)\s*(?:guest|people|person|traveler)""").find(lower)
        val requestedGuests = guestsMatch?.groupValues?.get(1)?.toIntOrNull()
            ?: if (lower.contains("family") || lower.contains("group")) 4 else base.recommendedGuests

        // Pick a suite that comfortably fits requestedGuests when larger party is asked
        val matchedSuite = if (requestedGuests > 2) {
            castle.suites.firstOrNull { it.maxGuests >= requestedGuests }
                ?: castle.suites.maxBy { it.maxGuests }
        } else {
            castle.suites.firstOrNull { it.id == base.suiteId } ?: castle.suites.first()
        }

        return base.copy(
            prompt = text,
            suiteId = matchedSuite.id,
            recommendedMood = parsedMood,
            recommendedNights = parsedNights,
            recommendedGuests = requestedGuests.coerceIn(1, matchedSuite.maxGuests),
            sourceLabel = "Offline Demo Mode",
        )
    }

    private fun stripMarkdownCodeFence(text: String): String {
        val trimmed = text.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val closing = trimmed.lastIndexOf("```")
        if (firstNewline == -1 || closing <= firstNewline) return trimmed
        return trimmed.substring(firstNewline + 1, closing).trim()
    }
}
