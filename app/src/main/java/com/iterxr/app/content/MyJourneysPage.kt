package com.iterxr.app.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.iterxr.app.CASTLE_VOLUME_ID
import com.iterxr.app.CASTLE_VOLUME_TAG
import com.iterxr.app.data.CastleCatalog
import com.iterxr.app.state.IterXRAppState
import com.iterxr.app.state.IterXRTab
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Chip
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

@Composable
fun MyJourneysPage(state: IterXRAppState) {
    val navigator = LocalSpatialNavigator.current
    val reservations = state.reservations

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "My Journeys & Royal Passes",
                    style = PicoTheme.typography.headlineLarge,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = "Your confirmed European castle stays and spatial key passes",
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }
            Chip(
                label = { Text("${reservations.size} Active") },
                onClick = null,
            )
        }

        if (reservations.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PicoTheme.colorScheme.fillSecondary)
                    .padding(36.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "No Royal Passes Issued Yet",
                        style = PicoTheme.typography.headlineSmall,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                    Text(
                        text = "Explore historic castles or ask the AI Royal Concierge to craft your first European stay.",
                        style = PicoTheme.typography.bodyMediumMultiline,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { state.activeTab = IterXRTab.EXPLORE },
                            size = ButtonDefaults.Regular,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PicoTheme.colorScheme.interaction,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            ),
                        ) {
                            Text("Explore Castles")
                        }
                        Button(
                            onClick = { state.activeTab = IterXRTab.CONCIERGE },
                            size = ButtonDefaults.Regular,
                        ) {
                            Text("Ask AI Concierge")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                reservations.forEach { booking ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(PicoTheme.colorScheme.fillSecondary)
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "ROYAL PASS · ${booking.passCode}",
                                    style = PicoTheme.typography.labelMedium,
                                    color = PicoTheme.colorScheme.passable,
                                )
                                Text(
                                    text = booking.castleName,
                                    style = PicoTheme.typography.headlineSmall,
                                    color = PicoTheme.colorScheme.labelPrimary,
                                )
                                Text(
                                    text = "${booking.region} · ${booking.suiteName} (${booking.wing})",
                                    style = PicoTheme.typography.bodyMedium,
                                    color = PicoTheme.colorScheme.labelSecondary,
                                )
                            }
                            Text(
                                text = "€${booking.totalEur}",
                                style = PicoTheme.typography.headlineSmall,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Chip(label = { Text("${booking.nights} Nights") }, onClick = null)
                                Chip(label = { Text("${booking.guests} Guests") }, onClick = null)
                                Chip(label = { Text("Mood: ${booking.mood.label}") }, onClick = null)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        val castle = CastleCatalog.findById(booking.castleId)
                                        state.selectCastle(castle)
                                        state.selectedMood = booking.mood
                                        state.activeTab = IterXRTab.EXPLORE
                                        if (!state.is3DShowcaseOpen) {
                                            navigator.openWindowContainer(CASTLE_VOLUME_ID, tag = CASTLE_VOLUME_TAG)
                                        }
                                    },
                                    size = ButtonDefaults.Small,
                                ) {
                                    Text("Inspect in 3D")
                                }
                                Button(
                                    onClick = { state.cancelReservation(booking.passCode) },
                                    size = ButtonDefaults.Small,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PicoTheme.colorScheme.fillTertiary,
                                        contentColor = PicoTheme.colorScheme.error,
                                    ),
                                ) {
                                    Text("Cancel")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
