package com.iterxr.app.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iterxr.app.data.LightingMood
import com.iterxr.app.scene.CastleDioramaBuilder
import com.iterxr.app.scene.CastleDioramaRig
import com.iterxr.app.state.IterXRAppState
import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.containerCornerRadius
import com.pico.spatial.ui.design.itemContentPadding
import com.pico.spatial.ui.design.textStyle
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.panelSize
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import kotlinx.coroutines.delay

@Composable
fun CastleVolumePage(state: IterXRAppState) {
    val navigator = LocalSpatialNavigator.current
    val context = LocalContext.current
    val castle = state.selectedCastle
    val selectedSuite = state.selectedSuite
    val mood = state.selectedMood

    var yawDegrees by remember { mutableFloatStateOf(-24f) }
    var scaleFactor by remember { mutableFloatStateOf(1.65f) }
    var autoSpin by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        state.is3DShowcaseOpen = true
        onDispose {
            state.is3DShowcaseOpen = false
        }
    }

    LaunchedEffect(autoSpin) {
        while (autoSpin) {
            delay(33L)
            yawDegrees = (yawDegrees + 0.55f) % 360f
        }
    }

    val hudPanelSize = panelSize(620.dp, Dp.Unspecified)

    key(castle.id) {
        var rig by remember { mutableStateOf<CastleDioramaRig?>(null) }

        DisposableEffect(castle.id) {
            onDispose {
                rig?.destroy()
                rig = null
            }
        }

        SpatialView(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(context, castle.id) {
                    detectSpatialTapGesture(
                        context = context,
                        targetedToEntity = TargetEntity.any { hit ->
                            rig?.findSuiteIdForHit(hit) != null
                        },
                    ) { event ->
                        val hitSuiteId = rig?.findSuiteIdForHit(event.targetEntity)
                        if (hitSuiteId != null) {
                            castle.suites.firstOrNull { it.id == hitSuiteId }?.let { suite ->
                                state.selectSuite(suite)
                            }
                        }
                    }
                }
                .pointerInput(context, castle.id) {
                    detectSpatialDragGesture(
                        context = context,
                        targetedToEntity = TargetEntity.any { hit ->
                            rig?.ownsEntity(hit) == true
                        },
                    ) { event ->
                        autoSpin = false
                        yawDegrees = (yawDegrees + event.dragAmount.x * 0.35f) % 360f
                    }
                },
            attachments = {
                AttachmentPanel(
                    id = "castle_hud_panel",
                    size = hudPanelSize,
                    alignment = AttachmentPanelComponent.Alignment.CENTER,
                ) {
                    PicoTheme {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .backgroundMaterial(enable = true, style = Material.Regular)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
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
                                        text = castle.name,
                                        style = PicoTheme.typography.titleMedium,
                                        color = PicoTheme.colorScheme.labelPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Active Beacon: ${selectedSuite.name} (${selectedSuite.wing})",
                                        style = PicoTheme.typography.bodySmall,
                                        color = PicoTheme.colorScheme.labelSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    state.activeSpatialNote?.let { note ->
                                        Text(
                                            text = "AI Tip: $note",
                                            style = PicoTheme.typography.bodySmall,
                                            color = PicoTheme.colorScheme.interaction,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Button(
                                    onClick = { navigator.closeWindowContainer() },
                                    size = ButtonDefaults.Small,
                                ) {
                                    Text("Close 3D")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Button(
                                        onClick = {
                                            autoSpin = false
                                            yawDegrees = (yawDegrees - 35f) % 360f
                                        },
                                        size = ButtonDefaults.Small,
                                    ) {
                                        Text("◀")
                                    }
                                    Button(
                                        onClick = { autoSpin = !autoSpin },
                                        size = ButtonDefaults.Small,
                                    ) {
                                        Text(if (autoSpin) "Pause" else "Spin")
                                    }
                                    Button(
                                        onClick = {
                                            autoSpin = false
                                            yawDegrees = (yawDegrees + 35f) % 360f
                                        },
                                        size = ButtonDefaults.Small,
                                    ) {
                                        Text("▶")
                                    }
                                    Button(
                                        onClick = {
                                            scaleFactor = if (scaleFactor < 1.85f) 1.95f else 1.45f
                                        },
                                        size = ButtonDefaults.Small,
                                    ) {
                                        Text(if (scaleFactor < 1.85f) "Zoom +" else "Zoom -")
                                    }
                                }

                                val segSize = SegmentControlDefaults.Small
                                SegmentControl(
                                    modifier = Modifier
                                        .width(230.dp)
                                        .height(segSize.height),
                                    cornerRadius = segSize.containerCornerRadius(),
                                ) {
                                    LightingMood.entries.forEach { itemMood ->
                                        SegmentItem(
                                            selected = mood == itemMood,
                                            onClick = { state.setMood(itemMood) },
                                            title = { Text(itemMood.label) },
                                            contentPadding = segSize.itemContentPadding(),
                                            textStyle = segSize.textStyle(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            initial = { content, attachments ->
                val built = CastleDioramaBuilder.build(
                    castle = castle,
                    mood = mood,
                    selectedSuiteId = selectedSuite.id,
                )
                built.applyTransform(yawDegrees = yawDegrees, scaleFactor = scaleFactor)
                rig = built
                content.addEntity(built.root)

                val dioramaHandle = Entity()
                dioramaHandle.setName("castle_drag_collider")
                dioramaHandle.components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.06f, 0f))
                dioramaHandle.components.set(
                    CollisionComponent(
                        collisionShape = listOf(ShapeResource.createBox(Vector3(0.32f, 0.16f, 0.32f))),
                        physicsMaterial = PhysicsMaterialResource(),
                    ),
                )
                dioramaHandle.components.set(InteractableComponent())
                dioramaHandle.components.set(
                    AccessibilityComponent(
                        label = "3D Castle Diorama",
                        value = "${castle.name} · ${mood.label}",
                    ).apply {
                        isAccessibilityElement = true
                    },
                )
                built.turntable.addChild(dioramaHandle)
                content.setAccessibilityActions(
                    entity = dioramaHandle,
                    semanticId = "castle.diorama",
                ) {
                    onClick(label = "Rotate 3D Castle") {
                        autoSpin = false
                        yawDegrees = (yawDegrees + 45f) % 360f
                        true
                    }
                    customActions = listOf(
                        CustomAccessibilityAction("Toggle Auto-Spin") {
                            autoSpin = !autoSpin
                            true
                        },
                        CustomAccessibilityAction("Toggle Zoom") {
                            scaleFactor = if (scaleFactor < 1.85f) 1.95f else 1.45f
                            true
                        },
                    )
                }

                attachments.entity("castle_hud_panel")?.let { panel ->
                    panel.components[TransformComponent::class.java]?.setPosition(
                        Vector3(0f, -0.22f, 0.14f),
                    )
                    panel.components.set(
                        AccessibilityComponent(
                            label = "Castle 3D Controls",
                            value = castle.name,
                        ).apply {
                            isAccessibilityElement = true
                        },
                    )
                    content.setAccessibilityActions(
                        entity = panel,
                        semanticId = "castle.hud_controls",
                    ) {
                        customActions = listOf(
                            CustomAccessibilityAction("Reset 3D View") {
                                autoSpin = true
                                yawDegrees = -24f
                                scaleFactor = 1.65f
                                true
                            },
                        )
                    }
                    built.root.addChild(panel)
                }
            },
            update = { _, _ ->
                rig?.applyTransform(yawDegrees = yawDegrees, scaleFactor = scaleFactor)
                rig?.applyMood(mood)
                rig?.applySelectedSuite(selectedSuite.id)
            },
        )
    }
}
