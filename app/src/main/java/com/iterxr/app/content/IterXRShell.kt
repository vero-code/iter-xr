package com.iterxr.app.content

import androidx.compose.runtime.Composable
import com.iterxr.app.state.IterXRAppState
import com.iterxr.app.state.IterXRTab
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.TabBar

@Composable
fun IterXRShell(state: IterXRAppState) {
    val reservationCount = state.reservations.size

    // Native spatial TabBar ornament attached above the primary WindowContainer
    TabBar {
        item(
            selected = state.activeTab == IterXRTab.EXPLORE,
            onClick = { state.activeTab = IterXRTab.EXPLORE },
            mainContent = { Text(IterXRTab.EXPLORE.label) },
        )
        item(
            selected = state.activeTab == IterXRTab.CONCIERGE,
            onClick = { state.activeTab = IterXRTab.CONCIERGE },
            mainContent = { Text(IterXRTab.CONCIERGE.label) },
        )
        item(
            selected = state.activeTab == IterXRTab.JOURNEYS,
            onClick = { state.activeTab = IterXRTab.JOURNEYS },
            mainContent = {
                Text(
                    if (reservationCount > 0) {
                        "${IterXRTab.JOURNEYS.label} ($reservationCount)"
                    } else {
                        IterXRTab.JOURNEYS.label
                    },
                )
            },
        )
    }

    when (state.activeTab) {
        IterXRTab.EXPLORE -> ExploreCastlesPage(state)
        IterXRTab.CONCIERGE -> ConciergePage(state)
        IterXRTab.JOURNEYS -> MyJourneysPage(state)
    }
}
