package com.iterxr.app

import com.iterxr.app.content.IterXRShell
import com.iterxr.app.state.IterXRAppState
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        val appState = IterXRAppState()

        DefaultWindowContainer {
            PicoTheme {
                IterXRShell(state = appState)
            }
        }
    }
