package com.iterxr.app.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.iterxr.app.data.CastleCatalog
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

@Composable
fun HomePage() {
    val castles = CastleCatalog.featured
    var selectedIndex by remember { mutableIntStateOf(0) }
    var bookedCastleIds by remember { mutableStateOf(setOf<String>()) }

    val selectedCastle = castles[selectedIndex]
    val isBooked = selectedCastle.id in bookedCastleIds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "IterXR",
                    style = PicoTheme.typography.displaySmall,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = "Spatial Castle Journeys · PICO OS 6",
                    style = PicoTheme.typography.bodyMedium,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(PicoTheme.colorScheme.fillTertiary)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Booked Stays: ${bookedCastleIds.size}",
                    style = PicoTheme.typography.labelLarge,
                    color = PicoTheme.colorScheme.labelPrimary,
                )
            }
        }

        // Main two-column workspace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Left column: Curated Castle Selector
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PicoTheme.colorScheme.fillTertiary)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Curated European Castles",
                    style = PicoTheme.typography.titleMedium,
                    color = PicoTheme.colorScheme.labelPrimary,
                )

                castles.forEachIndexed { index, castle ->
                    val isSelected = index == selectedIndex
                    val castleBooked = castle.id in bookedCastleIds
                    Button(
                        onClick = { selectedIndex = index },
                        modifier = Modifier.fillMaxWidth(),
                        size = ButtonDefaults.Regular,
                        colors = if (isSelected) {
                            ButtonDefaults.buttonColors(
                                containerColor = PicoTheme.colorScheme.interaction,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            )
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = PicoTheme.colorScheme.fillSecondary,
                                contentColor = PicoTheme.colorScheme.labelPrimary,
                            )
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = castle.name,
                                    style = PicoTheme.typography.labelLarge,
                                )
                                Text(
                                    text = "${castle.region} · €${castle.pricePerNightEur}/night",
                                    style = PicoTheme.typography.bodySmall,
                                )
                            }
                            if (castleBooked) {
                                Text(
                                    text = "Reserved",
                                    style = PicoTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            // Right column: Selected Castle Spotlight
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PicoTheme.colorScheme.fillSecondary)
                    .padding(28.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${selectedCastle.century} · ${selectedCastle.region}",
                            style = PicoTheme.typography.labelMedium,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                        Text(
                            text = "★ ${selectedCastle.rating}",
                            style = PicoTheme.typography.titleMedium,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                    }

                    Text(
                        text = selectedCastle.name,
                        style = PicoTheme.typography.headlineLarge,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )

                    Text(
                        text = selectedCastle.description,
                        style = PicoTheme.typography.bodyLargeMultiline,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Info Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CastleMetaPill(
                            label = "Signature Suite",
                            value = selectedCastle.signatureSuite,
                            modifier = Modifier.weight(1f),
                        )
                        CastleMetaPill(
                            label = "Atmosphere",
                            value = selectedCastle.atmosphere,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    CastleMetaPill(
                        label = "Highlight",
                        value = selectedCastle.highlight,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Bottom Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "€${selectedCastle.pricePerNightEur} / night",
                            style = PicoTheme.typography.headlineSmall,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                        Text(
                            text = if (isBooked) "Royal Pass reserved for this stay" else "Instant spatial reservation",
                            style = PicoTheme.typography.bodySmall,
                            color = if (isBooked) PicoTheme.colorScheme.passable else PicoTheme.colorScheme.labelSecondary,
                        )
                    }

                    Button(
                        onClick = {
                            bookedCastleIds = if (isBooked) {
                                bookedCastleIds - selectedCastle.id
                            } else {
                                bookedCastleIds + selectedCastle.id
                            }
                        },
                        size = ButtonDefaults.Max,
                        colors = if (isBooked) {
                            ButtonDefaults.buttonColors(
                                containerColor = PicoTheme.colorScheme.passable,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            )
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = PicoTheme.colorScheme.interaction,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            )
                        },
                    ) {
                        Text(
                            text = if (isBooked) "Reservation Confirmed" else "Reserve Castle Stay",
                            style = PicoTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastleMetaPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PicoTheme.colorScheme.fillTertiary)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = PicoTheme.typography.labelSmall,
            color = PicoTheme.colorScheme.labelTertiary,
        )
        Text(
            text = value,
            style = PicoTheme.typography.titleSmall,
            color = PicoTheme.colorScheme.labelPrimary,
        )
    }
}
