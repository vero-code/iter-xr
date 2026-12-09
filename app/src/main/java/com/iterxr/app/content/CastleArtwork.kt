package com.iterxr.app.content

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

private data class CastleArtworkPalette(
    val skyTop: Color,
    val skyBottom: Color,
    val distant: Color,
    val landscape: Color,
    val stone: Color,
    val stoneLight: Color,
    val roof: Color,
    val accent: Color,
    val water: Color,
)

private fun paletteFor(castleId: String) = when (castleId) {
    "eilean_dorn" -> CastleArtworkPalette(
        skyTop = Color(0xFF233B4A),
        skyBottom = Color(0xFF9BB2AE),
        distant = Color(0xFF42585B),
        landscape = Color(0xFF586F65),
        stone = Color(0xFF858C83),
        stoneLight = Color(0xFFB7B6A8),
        roof = Color(0xFF39464A),
        accent = Color(0xFFF0C27B),
        water = Color(0xFF426873),
    )
    "falkenstein" -> CastleArtworkPalette(
        skyTop = Color(0xFF8CBBCB),
        skyBottom = Color(0xFFE8E8D9),
        distant = Color(0xFF718B98),
        landscape = Color(0xFF5C7470),
        stone = Color(0xFFB8B8A8),
        stoneLight = Color(0xFFD8D5C5),
        roof = Color(0xFF795C51),
        accent = Color(0xFF72D2C7),
        water = Color(0xFF4FABB0),
    )
    "solterra" -> CastleArtworkPalette(
        skyTop = Color(0xFFE99C61),
        skyBottom = Color(0xFFF3D39A),
        distant = Color(0xFFB77C4C),
        landscape = Color(0xFF7F8355),
        stone = Color(0xFFD6B47A),
        stoneLight = Color(0xFFF0D7A5),
        roof = Color(0xFF9F5140),
        accent = Color(0xFFFFE1A1),
        water = Color(0xFF6D8574),
    )
    else -> CastleArtworkPalette(
        skyTop = Color(0xFFCC8D79),
        skyBottom = Color(0xFFE8C99D),
        distant = Color(0xFF917664),
        landscape = Color(0xFF728061),
        stone = Color(0xFFD9C49C),
        stoneLight = Color(0xFFF0DFBD),
        roof = Color(0xFF46505A),
        accent = Color(0xFFF6D18A),
        water = Color(0xFF527C7C),
    )
}

@Composable
fun CastleHeroArtwork(
    castleId: String,
    castleName: String,
    modifier: Modifier = Modifier,
) {
    val palette = paletteFor(castleId)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .semantics {
                contentDescription =
                    "Original concept illustration of $castleName, a fictional castle destination."
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCastleLandscape(castleId, palette)
        }
        Text(
            text = "Concept art · fictional destination",
            style = PicoTheme.typography.labelSmall,
            color = PicoTheme.colorScheme.labelPrimary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(12.dp))
                .background(PicoTheme.colorScheme.fillSecondary)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun SuiteConceptArtwork(
    castleId: String,
    suiteId: String,
    modifier: Modifier = Modifier,
) {
    val palette = paletteFor(castleId)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Illustrated preview of this fictional castle suite."
            },
    ) {
        drawSuiteScene(suiteId, palette)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCastleLandscape(
    castleId: String,
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.skyTop, palette.skyBottom),
            endY = h,
        ),
    )
    drawCircle(
        color = palette.accent.copy(alpha = 0.88f),
        radius = h * 0.12f,
        center = Offset(w * 0.81f, h * 0.24f),
    )

    when (castleId) {
        "eilean_dorn" -> drawHighlandLandscape(palette)
        "falkenstein" -> drawAlpineLandscape(palette)
        "solterra" -> drawTuscanLandscape(palette)
        else -> drawLoireLandscape(palette)
    }

    when (castleId) {
        "eilean_dorn" -> drawHighlandKeep(palette)
        "falkenstein" -> drawAlpineCastle(palette)
        "solterra" -> drawTuscanCastle(palette)
        else -> drawLoireChateau(palette)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLoireLandscape(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    polygon(
        palette.distant,
        listOf(
        Offset(0f, h * 0.65f),
        Offset(w * 0.17f, h * 0.50f),
        Offset(w * 0.38f, h * 0.62f),
        Offset(w * 0.62f, h * 0.47f),
        Offset(w * 0.82f, h * 0.61f),
        Offset(w, h * 0.51f),
        Offset(w, h * 0.84f),
        Offset(0f, h * 0.84f),
        ),
    )
    drawRect(
        color = palette.landscape,
        topLeft = Offset(0f, h * 0.69f),
        size = Size(w, h * 0.17f),
    )
    drawRect(
        color = palette.water,
        topLeft = Offset(0f, h * 0.84f),
        size = Size(w, h * 0.16f),
    )
    repeat(8) { index ->
        val x = w * (0.06f + index * 0.12f)
        drawLine(
            color = palette.accent.copy(alpha = 0.34f),
            start = Offset(x, h * 0.89f),
            end = Offset(x + w * 0.06f, h * 0.89f),
            strokeWidth = h * 0.008f,
        )
    }
    repeat(6) { index ->
        val x = w * (0.04f + index * 0.17f)
        drawLine(
            color = palette.distant.copy(alpha = 0.72f),
            start = Offset(x, h * 0.70f),
            end = Offset(x + w * 0.09f, h * 0.70f),
            strokeWidth = h * 0.007f,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHighlandLandscape(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    polygon(
        palette.distant,
        listOf(
        Offset(0f, h * 0.70f),
        Offset(w * 0.16f, h * 0.36f),
        Offset(w * 0.30f, h * 0.62f),
        Offset(w * 0.46f, h * 0.27f),
        Offset(w * 0.67f, h * 0.66f),
        Offset(w * 0.84f, h * 0.40f),
        Offset(w, h * 0.63f),
        Offset(w, h * 0.82f),
        Offset(0f, h * 0.82f),
        ),
    )
    drawRect(
        color = palette.water,
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f),
    )
    polygon(
        palette.landscape,
        listOf(
        Offset(w * 0.23f, h * 0.83f),
        Offset(w * 0.35f, h * 0.58f),
        Offset(w * 0.68f, h * 0.60f),
        Offset(w * 0.81f, h * 0.83f),
        ),
    )
    repeat(7) { index ->
        val x = w * (0.08f + index * 0.13f)
        drawLine(
            color = palette.skyBottom.copy(alpha = 0.52f),
            start = Offset(x, h * (0.79f + (index % 2) * 0.08f)),
            end = Offset(x + w * 0.075f, h * (0.79f + (index % 2) * 0.08f)),
            strokeWidth = h * 0.009f,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAlpineLandscape(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    polygon(
        palette.distant,
        listOf(
        Offset(0f, h * 0.72f),
        Offset(w * 0.18f, h * 0.22f),
        Offset(w * 0.32f, h * 0.48f),
        Offset(w * 0.52f, h * 0.11f),
        Offset(w * 0.70f, h * 0.48f),
        Offset(w * 0.86f, h * 0.18f),
        Offset(w, h * 0.56f),
        Offset(w, h * 0.85f),
        Offset(0f, h * 0.85f),
        ),
    )
    polygon(
        palette.stoneLight.copy(alpha = 0.95f),
        listOf(
        Offset(w * 0.12f, h * 0.39f),
        Offset(w * 0.18f, h * 0.22f),
        Offset(w * 0.25f, h * 0.39f),
        Offset(w * 0.20f, h * 0.35f),
        Offset(w * 0.17f, h * 0.38f),
        ),
    )
    polygon(
        palette.stoneLight.copy(alpha = 0.95f),
        listOf(
        Offset(w * 0.44f, h * 0.27f),
        Offset(w * 0.52f, h * 0.11f),
        Offset(w * 0.62f, h * 0.31f),
        Offset(w * 0.55f, h * 0.26f),
        Offset(w * 0.50f, h * 0.30f),
        ),
    )
    polygon(
        palette.landscape,
        listOf(
        Offset(0f, h * 0.73f),
        Offset(w * 0.21f, h * 0.61f),
        Offset(w * 0.40f, h * 0.76f),
        Offset(w * 0.62f, h * 0.63f),
        Offset(w, h * 0.73f),
        Offset(w, h),
        Offset(0f, h),
        ),
    )
    drawRect(
        color = palette.water,
        topLeft = Offset(w * 0.68f, h * 0.79f),
        size = Size(w * 0.23f, h * 0.08f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTuscanLandscape(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    polygon(
        palette.distant,
        listOf(
        Offset(0f, h * 0.64f),
        Offset(w * 0.22f, h * 0.49f),
        Offset(w * 0.43f, h * 0.60f),
        Offset(w * 0.63f, h * 0.45f),
        Offset(w * 0.82f, h * 0.57f),
        Offset(w, h * 0.46f),
        Offset(w, h),
        Offset(0f, h),
        ),
    )
    polygon(
        palette.landscape,
        listOf(
        Offset(0f, h * 0.75f),
        Offset(w * 0.25f, h * 0.61f),
        Offset(w * 0.50f, h * 0.74f),
        Offset(w * 0.73f, h * 0.60f),
        Offset(w, h * 0.74f),
        Offset(w, h),
        Offset(0f, h),
        ),
    )
    repeat(7) { index ->
        val x = w * (0.06f + index * 0.15f)
        drawLine(
            color = palette.accent.copy(alpha = 0.48f),
            start = Offset(x, h * 0.80f),
            end = Offset(x + w * 0.11f, h * 0.80f),
            strokeWidth = h * 0.008f,
        )
    }
    drawCypress(w * 0.13f, h * 0.82f, h * 0.35f, palette.roof)
    drawCypress(w * 0.87f, h * 0.81f, h * 0.30f, palette.roof)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLoireChateau(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    val base = h * 0.81f
    drawRect(palette.stone, Offset(w * 0.34f, h * 0.43f), Size(w * 0.34f, base - h * 0.43f))
    drawRect(palette.stoneLight, Offset(w * 0.40f, h * 0.35f), Size(w * 0.20f, h * 0.46f))
    drawTower(w * 0.34f, base, w * 0.075f, h * 0.48f, palette)
    drawTower(w * 0.64f, base, w * 0.075f, h * 0.50f, palette)
    drawRect(palette.roof, Offset(w * 0.38f, h * 0.39f), Size(w * 0.26f, h * 0.035f))
    drawWindows(w * 0.44f, h * 0.55f, 4, palette)
    drawRect(palette.roof, Offset(w * 0.48f, h * 0.70f), Size(w * 0.065f, h * 0.11f))
    drawLine(
        color = palette.stoneLight,
        start = Offset(w * 0.49f, base),
        end = Offset(w * 0.32f, h * 0.88f),
        strokeWidth = h * 0.018f,
    )
    drawLine(
        color = palette.stoneLight,
        start = Offset(w * 0.53f, base),
        end = Offset(w * 0.69f, h * 0.88f),
        strokeWidth = h * 0.018f,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHighlandKeep(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    val base = h * 0.70f
    polygon(
        palette.roof,
        listOf(
        Offset(w * 0.30f, h * 0.60f),
        Offset(w * 0.39f, h * 0.51f),
        Offset(w * 0.70f, h * 0.53f),
        Offset(w * 0.78f, h * 0.69f),
        Offset(w * 0.26f, h * 0.69f),
        ),
    )
    drawRect(palette.stone, Offset(w * 0.37f, h * 0.34f), Size(w * 0.34f, base - h * 0.34f))
    drawTower(w * 0.39f, base, w * 0.09f, h * 0.46f, palette, pointedRoof = false)
    drawTower(w * 0.66f, base, w * 0.085f, h * 0.52f, palette, pointedRoof = false)
    drawRect(palette.stoneLight, Offset(w * 0.49f, h * 0.28f), Size(w * 0.12f, h * 0.42f))
    drawRect(palette.roof, Offset(w * 0.47f, h * 0.26f), Size(w * 0.16f, h * 0.035f))
    drawWindows(w * 0.46f, h * 0.43f, 4, palette)
    drawRect(palette.roof, Offset(w * 0.51f, h * 0.59f), Size(w * 0.07f, h * 0.11f))
    repeat(5) { index ->
        drawRect(
            palette.stoneLight,
            Offset(w * (0.39f + index * 0.063f), h * 0.32f),
            Size(w * 0.035f, h * 0.035f),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAlpineCastle(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    val base = h * 0.70f
    polygon(
        palette.roof,
        listOf(
        Offset(w * 0.32f, h * 0.48f),
        Offset(w * 0.43f, h * 0.34f),
        Offset(w * 0.55f, h * 0.48f),
        Offset(w * 0.66f, h * 0.34f),
        Offset(w * 0.76f, h * 0.48f),
        Offset(w * 0.76f, base),
        Offset(w * 0.30f, base),
        ),
    )
    drawRect(palette.stone, Offset(w * 0.35f, h * 0.48f), Size(w * 0.38f, base - h * 0.48f))
    drawTower(w * 0.38f, base, w * 0.075f, h * 0.35f, palette)
    drawTower(w * 0.66f, base, w * 0.075f, h * 0.39f, palette)
    drawRect(palette.stoneLight, Offset(w * 0.51f, h * 0.28f), Size(w * 0.105f, h * 0.42f))
    drawRect(palette.roof, Offset(w * 0.49f, h * 0.26f), Size(w * 0.145f, h * 0.035f))
    drawWindows(w * 0.46f, h * 0.53f, 4, palette)
    drawRect(palette.accent, Offset(w * 0.68f, h * 0.75f), Size(w * 0.16f, h * 0.05f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTuscanCastle(
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    val base = h * 0.78f
    drawRect(palette.stone, Offset(w * 0.31f, h * 0.48f), Size(w * 0.39f, base - h * 0.48f))
    polygon(
        palette.roof,
        listOf(
        Offset(w * 0.29f, h * 0.49f),
        Offset(w * 0.50f, h * 0.34f),
        Offset(w * 0.72f, h * 0.49f),
        ),
    )
    drawRect(palette.stoneLight, Offset(w * 0.58f, h * 0.20f), Size(w * 0.105f, h * 0.58f))
    drawRect(palette.roof, Offset(w * 0.56f, h * 0.17f), Size(w * 0.145f, h * 0.035f))
    drawRect(palette.stoneLight, Offset(w * 0.605f, h * 0.25f), Size(w * 0.02f, h * 0.09f))
    drawWindows(w * 0.38f, h * 0.56f, 4, palette)
    drawRect(palette.roof, Offset(w * 0.46f, h * 0.66f), Size(w * 0.065f, h * 0.12f))
    drawRect(palette.accent.copy(alpha = 0.8f), Offset(w * 0.34f, h * 0.73f), Size(w * 0.32f, h * 0.045f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTower(
    centerX: Float,
    baseY: Float,
    width: Float,
    height: Float,
    palette: CastleArtworkPalette,
    pointedRoof: Boolean = true,
) {
    val left = centerX - width / 2f
    val top = baseY - height
    drawRect(palette.stoneLight, Offset(left, top), Size(width, height))
    if (pointedRoof) {
        polygon(
            palette.roof,
            listOf(
            Offset(left - width * 0.12f, top + height * 0.18f),
            Offset(centerX, top),
            Offset(left + width * 1.12f, top + height * 0.18f),
            ),
        )
        drawCircle(palette.accent, radius = width * 0.045f, center = Offset(centerX, top - height * 0.015f))
    } else {
        drawRect(palette.roof, Offset(left - width * 0.08f, top), Size(width * 1.16f, height * 0.12f))
    }
    drawRect(
        color = palette.accent,
        topLeft = Offset(centerX - width * 0.09f, top + height * 0.38f),
        size = Size(width * 0.18f, height * 0.19f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWindows(
    startX: Float,
    topY: Float,
    count: Int,
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    repeat(count) { index ->
        drawRect(
            color = palette.accent,
            topLeft = Offset(startX + index * w * 0.035f, topY + (index % 2) * h * 0.09f),
            size = Size(w * 0.016f, h * 0.07f),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCypress(
    centerX: Float,
    baseY: Float,
    height: Float,
    color: Color,
) {
    val w = size.width
    drawRect(
        color = color,
        topLeft = Offset(centerX - w * 0.006f, baseY - height * 0.12f),
        size = Size(w * 0.012f, height * 0.12f),
    )
    polygon(
        color,
        listOf(
        Offset(centerX, baseY - height),
        Offset(centerX - w * 0.026f, baseY - height * 0.11f),
        Offset(centerX + w * 0.026f, baseY - height * 0.11f),
        ),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSuiteScene(
    suiteId: String,
    palette: CastleArtworkPalette,
) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.skyTop, palette.skyBottom),
            endY = h,
        ),
    )

    when {
        suiteId.contains("turret") || suiteId.contains("watchtower") ||
            suiteId.contains("observatory") || suiteId.contains("bell") -> {
            drawCircle(
                color = palette.accent,
                radius = h * 0.13f,
                center = Offset(w * 0.78f, h * 0.25f),
            )
            drawRect(palette.landscape, Offset(0f, h * 0.78f), Size(w, h * 0.22f))
            drawRect(palette.stoneLight, Offset(w * 0.38f, h * 0.28f), Size(w * 0.25f, h * 0.72f))
            polygon(
                palette.roof,
                listOf(
                Offset(w * 0.34f, h * 0.31f),
                Offset(w * 0.505f, h * 0.08f),
                Offset(w * 0.67f, h * 0.31f),
                ),
            )
            drawRect(palette.accent, Offset(w * 0.47f, h * 0.48f), Size(w * 0.07f, h * 0.18f))
            drawRect(palette.roof, Offset(w * 0.47f, h * 0.78f), Size(w * 0.07f, h * 0.22f))
        }
        suiteId.contains("hearth") || suiteId.contains("hall") ||
            suiteId.contains("tapestry") || suiteId.contains("knight") -> {
            drawRect(palette.landscape, Offset(0f, h * 0.79f), Size(w, h * 0.21f))
            drawRect(palette.stone, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.68f))
            drawRoundRect(
                color = palette.roof,
                topLeft = Offset(w * 0.38f, h * 0.29f),
                size = Size(w * 0.24f, h * 0.52f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f, w * 0.12f),
            )
            drawRect(palette.accent, Offset(w * 0.44f, h * 0.56f), Size(w * 0.12f, h * 0.17f))
            drawRect(palette.roof, Offset(w * 0.46f, h * 0.69f), Size(w * 0.08f, h * 0.12f))
            drawRect(palette.stoneLight, Offset(w * 0.20f, h * 0.28f), Size(w * 0.07f, h * 0.21f))
            drawRect(palette.stoneLight, Offset(w * 0.73f, h * 0.28f), Size(w * 0.07f, h * 0.21f))
        }
        else -> {
            drawRect(palette.water, Offset(0f, h * 0.68f), Size(w, h * 0.32f))
            polygon(
                palette.landscape,
                listOf(
                Offset(0f, h * 0.67f),
                Offset(w * 0.24f, h * 0.43f),
                Offset(w * 0.48f, h * 0.62f),
                Offset(w * 0.72f, h * 0.40f),
                Offset(w, h * 0.61f),
                Offset(w, h),
                Offset(0f, h),
                ),
            )
            drawRect(palette.stoneLight, Offset(w * 0.26f, h * 0.38f), Size(w * 0.49f, h * 0.24f))
            drawRoundRect(
                color = palette.water,
                topLeft = Offset(w * 0.39f, h * 0.48f),
                size = Size(w * 0.24f, h * 0.17f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.08f, h * 0.08f),
            )
            drawLine(
                color = palette.accent,
                start = Offset(w * 0.13f, h * 0.82f),
                end = Offset(w * 0.87f, h * 0.82f),
                strokeWidth = h * 0.025f,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.polygon(
    color: Color,
    points: List<Offset>,
) {
    if (points.size < 3) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(path, color)
}
