package com.iterxr.app.content

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iterxr.app.CASTLE_VOLUME_ID
import com.iterxr.app.CASTLE_VOLUME_TAG
import com.iterxr.app.data.CastleCatalog
import com.iterxr.app.state.IterXRAppState
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Chip
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import kotlinx.coroutines.launch

@Composable
fun ConciergePage(state: IterXRAppState) {
    val context = LocalContext.current
    val navigator = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()

    var showApiKeyConfig by remember { mutableStateOf(false) }
    var keyDraft by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }

    val suggestion = state.activeSuggestion
    val matchedCastle = CastleCatalog.findById(suggestion.castleId)
    val matchedSuite = matchedCastle.suites.firstOrNull { it.id == suggestion.suiteId }
        ?: matchedCastle.suites.first()
    val itineraryDays = suggestion.customItineraryDays.ifEmpty { matchedCastle.itineraryDays }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + Frontier AI Status + BYOK Settings toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "AI Royal Concierge",
                    style = PicoTheme.typography.headlineLarge,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = if (state.hasLiveApiKey) {
                        "Frontier Gemini 2.5 Flash connected — structured JSON drives the 3D castle diorama"
                    } else {
                        "Instant Offline Demo Mode active — add a Gemini API key anytime for live Frontier AI"
                    },
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Chip(
                    label = {
                        Text(if (state.hasLiveApiKey) "Live · Gemini 2.5 Flash" else "Offline Demo Mode")
                    },
                    onClick = null,
                )
                Button(
                    onClick = { showApiKeyConfig = !showApiKeyConfig },
                    size = ButtonDefaults.Small,
                ) {
                    Text(if (showApiKeyConfig) "Hide Key" else "API Key")
                }
            }
        }

        // Collapsible BYOK Gemini API Key Panel
        if (showApiKeyConfig) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PicoTheme.colorScheme.fillTertiary)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = keyDraft,
                    onValueChange = { keyDraft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "Paste Gemini API key (AIza...) for live Frontier AI",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                Button(
                    onClick = {
                        state.saveApiKey(context, keyDraft)
                        showApiKeyConfig = false
                    },
                    size = ButtonDefaults.Small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PicoTheme.colorScheme.interaction,
                        contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                    ),
                ) {
                    Text("Save Key")
                }
                if (state.hasLiveApiKey) {
                    Button(
                        onClick = {
                            keyDraft = ""
                            state.saveApiKey(context, "")
                        },
                        size = ButtonDefaults.Small,
                    ) {
                        Text("Clear")
                    }
                }
            }
        }

        // Custom Prompt Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchField(
                value = state.conciergeQuery,
                onValueChange = { state.conciergeQuery = it },
                onSearch = {
                    if (!state.isCurating) {
                        scope.launch { state.requestConciergeCuration(state.conciergeQuery) }
                    }
                },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "e.g. Alpine castle with thermal bath for 3 nights and 4 guests at night...",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
            Button(
                onClick = {
                    scope.launch { state.requestConciergeCuration(state.conciergeQuery) }
                },
                enabled = !state.isCurating,
                size = ButtonDefaults.Regular,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PicoTheme.colorScheme.interaction,
                    contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                ),
            ) {
                Text(if (state.isCurating) "Curating..." else "Curate Stay")
            }
        }

        // Main Split: Quick Royal Prompts (left) + Curated Spatial Itinerary (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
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
                    text = "Quick Royal Requests",
                    style = PicoTheme.typography.titleSmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
                CastleCatalog.conciergePresets.forEach { preset ->
                    val isCurrent = suggestion.castleId == preset.castleId
                    Button(
                        onClick = {
                            state.conciergeQuery = preset.prompt
                            if (state.hasLiveApiKey) {
                                scope.launch { state.requestConciergeCuration(preset.prompt) }
                            } else {
                                state.conciergeNotice = null
                                state.activeSuggestion = preset
                            }
                        },
                        enabled = !state.isCurating,
                        modifier = Modifier.fillMaxWidth(),
                        size = ButtonDefaults.Regular,
                        colors = if (isCurrent) {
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
                        Text(
                            text = preset.prompt,
                            style = PicoTheme.typography.bodySmall,
                        )
                    }
                }
            }

            // Right: AI Curated Recommendation + Spatial 3D Action + Itinerary
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(PicoTheme.colorScheme.fillSecondary)
                    .padding(22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${suggestion.sourceLabel} · ${matchedCastle.region}",
                            style = PicoTheme.typography.labelMedium,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                        Text(
                            text = "${suggestion.recommendedGuests} Guests · ${suggestion.recommendedNights} Nights",
                            style = PicoTheme.typography.labelMedium,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }

                    Text(
                        text = matchedCastle.name,
                        style = PicoTheme.typography.headlineMedium,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )

                    Text(
                        text = suggestion.rationale,
                        style = PicoTheme.typography.bodyMediumMultiline,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )

                    state.conciergeNotice?.let { notice ->
                        Text(
                            text = notice,
                            style = PicoTheme.typography.bodySmall,
                            color = PicoTheme.colorScheme.alert,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ConciergePill("Recommended Suite", matchedSuite.name, Modifier.weight(1f))
                        ConciergePill("3D Atmosphere", suggestion.recommendedMood.label, Modifier.weight(1f))
                        ConciergePill("Wing Beacon", matchedSuite.wing, Modifier.weight(1f))
                    }

                    if (suggestion.spatialHighlightNote.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PicoTheme.colorScheme.fillTertiary)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "3D Spatial Spotlight",
                                style = PicoTheme.typography.labelSmall,
                                color = PicoTheme.colorScheme.interaction,
                            )
                            Text(
                                text = suggestion.spatialHighlightNote,
                                style = PicoTheme.typography.bodySmall,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Bespoke Journey Itinerary",
                        style = PicoTheme.typography.titleSmall,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                    itineraryDays.forEach { dayPlan ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PicoTheme.colorScheme.fillTertiary)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = dayPlan,
                                style = PicoTheme.typography.bodySmall,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Est. €${(matchedCastle.basePricePerNightEur + matchedSuite.extraEurPerNight) * suggestion.recommendedNights} for ${suggestion.recommendedNights} nights",
                        style = PicoTheme.typography.titleMedium,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                    Button(
                        onClick = {
                            state.applySuggestionAndExplore(suggestion)
                            if (!state.is3DShowcaseOpen) {
                                navigator.openWindowContainer(CASTLE_VOLUME_ID, tag = CASTLE_VOLUME_TAG)
                            }
                        },
                        size = ButtonDefaults.Max,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PicoTheme.colorScheme.interaction,
                            contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                        ),
                    ) {
                        Text(
                            text = "Launch in 3D & Studio",
                            style = PicoTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConciergePill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PicoTheme.colorScheme.fillTertiary)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = PicoTheme.typography.labelSmall,
            color = PicoTheme.colorScheme.labelTertiary,
        )
        Text(
            text = value,
            style = PicoTheme.typography.labelLarge,
            color = PicoTheme.colorScheme.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
