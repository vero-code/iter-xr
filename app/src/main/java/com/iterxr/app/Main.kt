package com.iterxr.app

import androidx.compose.ui.unit.dp
import com.iterxr.app.content.CastleVolumePage
import com.iterxr.app.content.IterXRShell
import com.iterxr.app.state.IterXRAppState
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize

const val MAIN_WINDOW_ID = "IterXRMainWindow"
const val CASTLE_VOLUME_ID = "CastleVolume"
const val CASTLE_VOLUME_TAG = "showcase"

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        val appState = IterXRAppState().apply {
            loadPersistedApiKey(scope.context)
        }

        DefaultWindowContainer {
            PicoTheme {
                IterXRShell(state = appState)
            }
        }

        WindowContainer(
            id = CASTLE_VOLUME_ID,
            form = Form.Volumetric,
            defaultSize = WindowContainerSize(
                width = 960.dp,
                height = 840.dp,
                depth = 680.dp,
            ),
            enableMaterialBackground = false,
            placement = {
                val main = containers.firstOrNull { it.id == MAIN_WINDOW_ID }
                if (main != null) {
                    Placement.right(main, offset = 24.dp)
                } else {
                    Placement.none()
                }
            },
        ) {
            PicoTheme {
                CastleVolumePage(state = appState)
            }
        }
    }
