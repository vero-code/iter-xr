package com.iterxr.app.data

enum class CastleRegion(val label: String) {
    ALL("All Regions"),
    FRANCE("France"),
    SCOTLAND("Scotland"),
    AUSTRIA("Austria"),
    ITALY("Italy"),
}

enum class LightingMood(val label: String, val ambientNote: String) {
    MORNING("Morning", "Crisp dawn light across stone battlements"),
    GOLDEN_SUNSET("Sunset", "Warm amber dusk & glowing stained glass"),
    TORCHLIT_NIGHT("Night", "Starlit sky, hearth fire & courtyard torches"),
}

data class CastleSuite(
    val id: String,
    val name: String,
    val wing: String,
    val maxGuests: Int,
    val extraEurPerNight: Int,
    val perks: String,
)

data class CastleListing(
    val id: String,
    val name: String,
    val region: String,
    val regionFilter: CastleRegion,
    val century: String,
    val basePricePerNightEur: Int,
    val rating: String,
    val highlight: String,
    val description: String,
    val defaultMood: LightingMood,
    val amenities: List<String>,
    val suites: List<CastleSuite>,
    val itineraryDays: List<String>,
)

data class RoyalReservation(
    val passCode: String,
    val castleId: String,
    val castleName: String,
    val region: String,
    val suiteName: String,
    val wing: String,
    val nights: Int,
    val guests: Int,
    val mood: LightingMood,
    val totalEur: Int,
)

data class ConciergeSuggestion(
    val prompt: String,
    val castleId: String,
    val suiteId: String,
    val recommendedMood: LightingMood,
    val recommendedNights: Int,
    val recommendedGuests: Int = 2,
    val rationale: String,
    val customItineraryDays: List<String> = emptyList(),
    val spatialHighlightNote: String = "",
    val sourceLabel: String = "Offline Demo Mode",
)

object CastleCatalog {
    val featured: List<CastleListing> = listOf(
        CastleListing(
            id = "valombre",
            name = "Chateau de Valombre",
            region = "Loire Valley, France",
            regionFilter = CastleRegion.FRANCE,
            century = "15th Century",
            basePricePerNightEur = 420,
            rating = "4.9",
            highlight = "Candlelit Great Hall & Moat Gardens",
            description = "Renaissance limestone chateau rising above terraced vineyards with private hearth fireplaces, spiral stone staircases, and lantern-lit moat walks.",
            defaultMood = LightingMood.GOLDEN_SUNSET,
            amenities = listOf("Private Vineyard", "Grand Fireplace", "Moat Gardens", "Cellar Tasting"),
            suites = listOf(
                CastleSuite(
                    id = "valombre_turret",
                    name = "Lantern Turret Suite",
                    wing = "North Spire",
                    maxGuests = 2,
                    extraEurPerNight = 0,
                    perks = "360° vineyard parapet & four-poster canopy",
                ),
                CastleSuite(
                    id = "valombre_tapestry",
                    name = "Grand Tapestry Chamber",
                    wing = "Royal East Wing",
                    maxGuests = 4,
                    extraEurPerNight = 95,
                    perks = "16th-century hearth & carved oak library",
                ),
                CastleSuite(
                    id = "valombre_moat",
                    name = "Moat Conservatory Loft",
                    wing = "South Archway",
                    maxGuests = 2,
                    extraEurPerNight = 55,
                    perks = "Glass-vaulted terrace overlooking reflection pond",
                ),
            ),
            itineraryDays = listOf(
                "Day 1: Sunset arrival across the limestone drawbridge, private Loire vintage tasting in the vaulted cellar, candlelit dinner in the Great Hall.",
                "Day 2: Morning mist stroll through the moat parterre gardens, spiral turret climb for valley panoramas, private harp recital by the hearth.",
            ),
        ),
        CastleListing(
            id = "eilean_dorn",
            name = "Eilean Dorn Keep",
            region = "Scottish Highlands, UK",
            regionFilter = CastleRegion.SCOTLAND,
            century = "13th Century",
            basePricePerNightEur = 360,
            rating = "4.9",
            highlight = "Lochside Bridge & Peat Hearth",
            description = "Dramatic highland stone fortress perched on a misty peninsula where tidal waters reflect northern skies and crackling timber fires warm every hall.",
            defaultMood = LightingMood.TORCHLIT_NIGHT,
            amenities = listOf("Loch Panorama", "Peat Fireplace", "Stargazing Deck", "Whisky Vault"),
            suites = listOf(
                CastleSuite(
                    id = "dorn_watchtower",
                    name = "Stargazing Watchtower",
                    wing = "Seaward Keep",
                    maxGuests = 2,
                    extraEurPerNight = 0,
                    perks = "Skylight observatory & brass telescope",
                ),
                CastleSuite(
                    id = "dorn_laird",
                    name = "Laird's Hearth Quarters",
                    wing = "Great Keep",
                    maxGuests = 4,
                    extraEurPerNight = 80,
                    perks = "Stone hearth, tartan salon & loch balcony",
                ),
                CastleSuite(
                    id = "dorn_bridge",
                    name = "Gatehouse Arch Suite",
                    wing = "Bridge Bastion",
                    maxGuests = 2,
                    extraEurPerNight = 45,
                    perks = "Private walkway over the tidal stone bridge",
                ),
            ),
            itineraryDays = listOf(
                "Day 1: Twilight crossing over the arched stone causeway, single-malt tasting by the Great Keep peat fire, night aurora watch from the turret.",
                "Day 2: Morning rowboat excursion along the misty loch, guided clan-history walk through the battlements, fireside Highland feast.",
            ),
        ),
        CastleListing(
            id = "falkenstein",
            name = "Burg Falkenstein",
            region = "Tyrolean Alps, Austria",
            regionFilter = CastleRegion.AUSTRIA,
            century = "14th Century",
            basePricePerNightEur = 490,
            rating = "5.0",
            highlight = "Cliffside Thermal Bath & Snow Peaks",
            description = "Alpine stronghold carved into dramatic mountain granite with heated vaulted terraces, snow-dusted ramparts, and panoramic ridge views.",
            defaultMood = LightingMood.MORNING,
            amenities = listOf("Thermal Stone Bath", "Alpine Terrace", "Clocktower Lounge", "Private Sauna"),
            suites = listOf(
                CastleSuite(
                    id = "falk_eagle",
                    name = "Eagle's Nest Observatory",
                    wing = "Summit Tower",
                    maxGuests = 2,
                    extraEurPerNight = 0,
                    perks = "Floor-to-ceiling alpine arch & heated stone loggia",
                ),
                CastleSuite(
                    id = "falk_thermal",
                    name = "Vaulted Thermal Sanctuary",
                    wing = "West Cliff Wing",
                    maxGuests = 3,
                    extraEurPerNight = 110,
                    perks = "In-suite mineral soaking pool overlooking the gorge",
                ),
                CastleSuite(
                    id = "falk_knight",
                    name = "Alpine Knight's Hall",
                    wing = "Central Citadel",
                    maxGuests = 4,
                    extraEurPerNight = 75,
                    perks = "Timbered ceilings, alpine stove & mountain balcony",
                ),
            ),
            itineraryDays = listOf(
                "Day 1: Crisp mountain ascent to the cliffside gate, sunset soak in the mineral stone bath overlooking snow peaks, Tyrolean hearth supper.",
                "Day 2: Dawn alpine coffee on the Eagle's Nest parapet, private castle armory & clocktower tour, afternoon sauna above the valley clouds.",
            ),
        ),
        CastleListing(
            id = "solterra",
            name = "Castello di Solterra",
            region = "Tuscany, Italy",
            regionFilter = CastleRegion.ITALY,
            century = "12th Century",
            basePricePerNightEur = 385,
            rating = "4.8",
            highlight = "Underground Wine Vault & Bell Tower",
            description = "Sun-drenched medieval hilltop citadel framed by cypress avenues, Romanesque stone cloisters, and centuries-old subterranean wine cellars.",
            defaultMood = LightingMood.GOLDEN_SUNSET,
            amenities = listOf("Tuscan Wine Vault", "Cypress Cloister", "Bell Tower View", "Olive Grove Pool"),
            suites = listOf(
                CastleSuite(
                    id = "sol_loggia",
                    name = "Cypress Loggia Chamber",
                    wing = "Sun Cloister",
                    maxGuests = 2,
                    extraEurPerNight = 0,
                    perks = "Arched terracotta loggia & golden hill views",
                ),
                CastleSuite(
                    id = "sol_bell",
                    name = "Campanile Bell Suite",
                    wing = "Old Bell Tower",
                    maxGuests = 2,
                    extraEurPerNight = 65,
                    perks = "Duplex stone tower with panoramic sunset terrace",
                ),
                CastleSuite(
                    id = "sol_cellar",
                    name = "Vintner's Cloister Villa",
                    wing = "Lower Courtyard",
                    maxGuests = 4,
                    extraEurPerNight = 90,
                    perks = "Direct archway to the historic olive grove & vault",
                ),
            ),
            itineraryDays = listOf(
                "Day 1: Golden-hour arrival along the cypress drive, subterranean cellar tasting with local pecorino & olive oil, courtyard dinner under lanterns.",
                "Day 2: Morning espresso on the terracotta loggia, private bell-tower climb over rolling Tuscan hills, leisurely afternoon by the stone cloister.",
            ),
        ),
    )

    val conciergePresets: List<ConciergeSuggestion> = listOf(
        ConciergeSuggestion(
            prompt = "Cozy winter highland fortress with a fireplace and stargazing",
            castleId = "eilean_dorn",
            suiteId = "dorn_watchtower",
            recommendedMood = LightingMood.TORCHLIT_NIGHT,
            recommendedNights = 2,
            recommendedGuests = 2,
            rationale = "Eilean Dorn Keep pairs 13th-century Scottish stone walls with crackling peat hearths and clear northern skies from the Stargazing Watchtower.",
            spatialHighlightNote = "Inspect the brass observatory dome on the Seaward Keep under Torchlit Night lighting.",
        ),
        ConciergeSuggestion(
            prompt = "Dramatic alpine castle with snow peaks and thermal spa",
            castleId = "falkenstein",
            suiteId = "falk_thermal",
            recommendedMood = LightingMood.MORNING,
            recommendedNights = 3,
            recommendedGuests = 2,
            rationale = "Burg Falkenstein perches directly on a Tyrolean cliffside, and the Vaulted Thermal Sanctuary lets you soak in warm mineral water facing alpine peaks.",
            spatialHighlightNote = "Rotate to the West Cliff Wing to see the glowing turquoise mineral thermal terrace.",
        ),
        ConciergeSuggestion(
            prompt = "Romantic French Renaissance chateau for wine & gardens",
            castleId = "valombre",
            suiteId = "valombre_turret",
            recommendedMood = LightingMood.GOLDEN_SUNSET,
            recommendedNights = 2,
            recommendedGuests = 2,
            rationale = "Chateau de Valombre shines at Golden Sunset—complete with moat gardens, private Loire cellar tastings, and the 360° Lantern Turret Suite.",
            spatialHighlightNote = "Tap the North Spire beacon above the twin slate turrets overlooking the blue moat.",
        ),
        ConciergeSuggestion(
            prompt = "Sun-drenched Italian medieval hilltop escape with wine vault",
            castleId = "solterra",
            suiteId = "sol_bell",
            recommendedMood = LightingMood.GOLDEN_SUNSET,
            recommendedNights = 3,
            recommendedGuests = 2,
            rationale = "Castello di Solterra crowns a cypress-lined Tuscan ridge with a 12th-century underground wine vault and a duplex Campanile Bell Suite.",
            spatialHighlightNote = "Inspect the tall Campanile Bell Tower glowing above the terracotta cloister and cypress drive.",
        ),
    )

    fun findById(id: String): CastleListing =
        featured.firstOrNull { it.id == id } ?: featured.first()
}
