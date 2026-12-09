package com.iterxr.app.content

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iterxr.app.CASTLE_VOLUME_ID
import com.iterxr.app.CASTLE_VOLUME_TAG
import com.iterxr.app.data.CastleRegion
import com.iterxr.app.data.LightingMood
import com.iterxr.app.state.IterXRAppState
import com.iterxr.app.state.IterXRTab
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Chip
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.NumberField
import com.pico.spatial.ui.design.NumberFieldDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.design.containerCornerRadius
import com.pico.spatial.ui.design.itemContentPadding
import com.pico.spatial.ui.design.textStyle

@Composable
fun ExploreCastlesPage(state: IterXRAppState) {
    val navigator = LocalSpatialNavigator.current
    val castles = state.filteredCastles
    val selectedCastle = state.selectedCastle
    val selectedSuite = state.selectedSuite

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header + Search + Regional Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "IterXR",
                    style = PicoTheme.typography.headlineLarge,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = "Curated Historic Castle Stays · PICO OS 6",
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchField(
                    value = state.searchQuery,
                    onValueChange = { state.searchQuery = it },
                    onSearch = {},
                    modifier = Modifier.width(260.dp),
                    placeholder = {
                        Text(
                            text = "Search castle, region, hearth...",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                Button(
                    onClick = { state.toggleSound() },
                    size = ButtonDefaults.Small,
                ) {
                    Text(if (state.soundEnabled) "Audio On" else "Muted")
                }
                Button(
                    onClick = {
                        if (state.is3DShowcaseOpen) {
                            navigator.closeWindowContainer(CASTLE_VOLUME_ID, tag = CASTLE_VOLUME_TAG)
                        } else {
                            navigator.openWindowContainer(CASTLE_VOLUME_ID, tag = CASTLE_VOLUME_TAG)
                        }
                    },
                    size = ButtonDefaults.Regular,
                    colors = if (state.is3DShowcaseOpen) {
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
                    Text(if (state.is3DShowcaseOpen) "3D Showcase Active" else "Inspect in 3D")
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CastleRegion.entries.forEach { region ->
                ToggleableChip(
                    label = { Text(region.label) },
                    isToggleOn = state.selectedRegion == region,
                    onClick = { state.selectedRegion = region },
                )
            }
        }

        // Main Two-Column Studio
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Left Column: Castle Gallery
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PicoTheme.colorScheme.fillTertiary)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Collection (${castles.size})",
                    style = PicoTheme.typography.titleSmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )

                if (castles.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "No castles match your current filter.",
                            style = PicoTheme.typography.bodyMedium,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                        Button(
                            onClick = {
                                state.searchQuery = ""
                                state.selectedRegion = CastleRegion.ALL
                            },
                            size = ButtonDefaults.Small,
                        ) {
                            Text("Reset Filters")
                        }
                    }
                } else {
                    castles.forEach { castle ->
                        val isSelected = castle.id == selectedCastle.id
                        val reserved = state.isCastleReserved(castle.id)
                        Button(
                            onClick = { state.selectCastle(castle) },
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = castle.name,
                                        style = PicoTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${castle.region} · €${castle.basePricePerNightEur}/night",
                                        style = PicoTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "★ ${castle.rating}",
                                        style = PicoTheme.typography.labelSmall,
                                    )
                                    if (reserved) {
                                        Text(
                                            text = "Booked",
                                            style = PicoTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right Column: Selected Castle Detail, Mood, Suite & Booking Studio
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PicoTheme.colorScheme.fillSecondary)
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Castle Title + Rating
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${selectedCastle.century} · ${selectedCastle.region}",
                                style = PicoTheme.typography.labelMedium,
                                color = PicoTheme.colorScheme.labelSecondary,
                            )
                            Text(
                                text = selectedCastle.name,
                                style = PicoTheme.typography.headlineMedium,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                        }
                        Text(
                            text = "★ ${selectedCastle.rating}",
                            style = PicoTheme.typography.titleMedium,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                    }

                            CastleHeroArtwork(
                                castleId = selectedCastle.id,
                                castleName = selectedCastle.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(172.dp),
                            )

                    Text(
                        text = selectedCastle.description,
                        style = PicoTheme.typography.bodyMediumMultiline,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )

                    // Amenity chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        selectedCastle.amenities.forEach { amenity ->
                            Chip(label = { Text(amenity) }, onClick = null)
                        }
                    }

                    HorizontalDivider()

                    // Lighting Atmosphere Switch (synced with future 3D CastleVolume)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Spatial Atmosphere",
                                style = PicoTheme.typography.titleSmall,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                            Text(
                                text = state.selectedMood.ambientNote,
                                style = PicoTheme.typography.bodySmall,
                                color = PicoTheme.colorScheme.labelSecondary,
                            )
                        }
                        val segSize = SegmentControlDefaults.Small
                        SegmentControl(
                            modifier = Modifier
                                .width(270.dp)
                                .height(segSize.height),
                            cornerRadius = segSize.containerCornerRadius(),
                        ) {
                            LightingMood.entries.forEach { mood ->
                                SegmentItem(
                                    selected = state.selectedMood == mood,
                                    onClick = { state.setMood(mood) },
                                    title = { Text(mood.label) },
                                    contentPadding = segSize.itemContentPadding(),
                                    textStyle = segSize.textStyle(),
                                )
                            }
                        }
                    }

                    // Suite Selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Select Royal Suite",
                            style = PicoTheme.typography.titleSmall,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            selectedCastle.suites.forEach { suite ->
                                val activeSuite = suite.id == selectedSuite.id
                                Button(
                                    onClick = { state.selectSuite(suite) },
                                    modifier = Modifier.weight(1f),
                                    size = ButtonDefaults.Regular,
                                    colors = if (activeSuite) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = PicoTheme.colorScheme.interaction,
                                            contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                                        )
                                    } else {
                                        ButtonDefaults.buttonColors(
                                            containerColor = PicoTheme.colorScheme.fillTertiary,
                                            contentColor = PicoTheme.colorScheme.labelPrimary,
                                        )
                                    },
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        SuiteConceptArtwork(
                                            castleId = selectedCastle.id,
                                            suiteId = suite.id,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(72.dp),
                                        )
                                        Text(
                                            text = suite.name,
                                            style = PicoTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (suite.extraEurPerNight == 0) {
                                                "${suite.wing} · Included"
                                            } else {
                                                "${suite.wing} · +€${suite.extraEurPerNight}/n"
                                            },
                                            style = PicoTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${selectedSuite.name}: ${selectedSuite.perks} (up to ${selectedSuite.maxGuests} guests)",
                            style = PicoTheme.typography.bodySmall,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }

                    // Nights & Guests Steppers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(PicoTheme.colorScheme.fillTertiary)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Nights",
                                style = PicoTheme.typography.labelMedium,
                                color = PicoTheme.colorScheme.labelSecondary,
                            )
                            NumberField(
                                value = state.nights,
                                onValueChange = { state.nights = it.coerceIn(1, 14) },
                                valueRange = 1..14,
                                size = NumberFieldDefaults.smallSize(),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Guests",
                                style = PicoTheme.typography.labelMedium,
                                color = PicoTheme.colorScheme.labelSecondary,
                            )
                            NumberField(
                                value = state.guests,
                                onValueChange = { state.guests = it.coerceIn(1, selectedSuite.maxGuests) },
                                valueRange = 1..selectedSuite.maxGuests,
                                size = NumberFieldDefaults.smallSize(),
                            )
                        }
                    }

                    // Instant confirmation banner when booked
                    state.lastConfirmedPassCode?.let { passCode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PicoTheme.colorScheme.fillTertiary)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Royal Pass issued: $passCode",
                                style = PicoTheme.typography.labelLarge,
                                color = PicoTheme.colorScheme.passable,
                            )
                            Button(
                                onClick = { state.activeTab = IterXRTab.JOURNEYS },
                                size = ButtonDefaults.Small,
                            ) {
                                Text("View My Journeys")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Checkout Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "€${state.totalStayEur} total",
                            style = PicoTheme.typography.headlineSmall,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                        Text(
                            text = "€${state.nightlyRateEur}/night × ${state.nights} nights · ${state.guests} guests",
                            style = PicoTheme.typography.bodySmall,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }

                    Button(
                        onClick = { state.confirmCurrentReservation() },
                        size = ButtonDefaults.Max,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PicoTheme.colorScheme.interaction,
                            contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                        ),
                    ) {
                        Text(
                            text = "Issue Royal Pass",
                            style = PicoTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}
