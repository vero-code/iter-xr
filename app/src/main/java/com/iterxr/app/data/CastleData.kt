package com.iterxr.app.data

data class CastleListing(
    val id: String,
    val name: String,
    val region: String,
    val century: String,
    val pricePerNightEur: Int,
    val rating: String,
    val signatureSuite: String,
    val highlight: String,
    val description: String,
    val atmosphere: String,
)

object CastleCatalog {
    val featured: List<CastleListing> = listOf(
        CastleListing(
            id = "valombre",
            name = "Chateau de Valombre",
            region = "Loire Valley, France",
            century = "15th Century",
            pricePerNightEur = 420,
            rating = "4.9",
            signatureSuite = "Lantern Turret Suite",
            highlight = "Candlelit Great Hall & Moat Gardens",
            description = "Renaissance limestone chateau rising above terraced vineyards with private hearth fireplaces and spiral stone staircases.",
            atmosphere = "Golden Sunset",
        ),
        CastleListing(
            id = "eilean_dorn",
            name = "Eilean Dorn Keep",
            region = "Scottish Highlands, UK",
            century = "13th Century",
            pricePerNightEur = 360,
            rating = "4.9",
            signatureSuite = "Stargazing Watchtower",
            highlight = "Lochside Bridge & Peat Hearth",
            description = "Dramatic highland stone fortress perched on a misty peninsula with panoramic loch views and crackling timber fires.",
            atmosphere = "Aurora Night",
        ),
        CastleListing(
            id = "falkenstein",
            name = "Burg Falkenstein",
            region = "Tyrolean Alps, Austria",
            century = "14th Century",
            pricePerNightEur = 490,
            rating = "5.0",
            signatureSuite = "Eagle's Nest Observatory",
            highlight = "Cliffside Thermal Bath & Snow Peaks",
            description = "Alpine stronghold carved into mountain stone with heated vaulted terraces overlooking dramatic snow-covered ridges.",
            atmosphere = "Crisp Morning",
        ),
        CastleListing(
            id = "solterra",
            name = "Castello di Solterra",
            region = "Tuscany, Italy",
            century = "12th Century",
            pricePerNightEur = 385,
            rating = "4.8",
            signatureSuite = "Cypress Loggia Chamber",
            highlight = "Underground Wine Vault & Bell Tower",
            description = "Sun-drenched medieval hilltop citadel surrounded by olive groves, stone cloisters, and centuries-old cellars.",
            atmosphere = "Warm Dusk",
        ),
    )
}
