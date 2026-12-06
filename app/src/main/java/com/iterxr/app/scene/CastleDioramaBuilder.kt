package com.iterxr.app.scene

import com.iterxr.app.data.CastleListing
import com.iterxr.app.data.LightingMood
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.PointLightComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

data class HotspotBinding(
    val suiteId: String,
    val entity: Entity,
    val orbMaterial: PhysicallyBasedMaterial,
    val ringEntity: Entity,
    val ringMaterial: PhysicallyBasedMaterial,
    val basePosition: Vector3,
)

class CastleDioramaRig(
    val root: Entity,
    val turntable: Entity,
    val keyLight: Entity,
    val fillLight: Entity,
    val hearthLight: Entity,
    val windowMaterials: List<PhysicallyBasedMaterial>,
    val hotspots: List<HotspotBinding>,
) {
    fun applyTransform(yawDegrees: Float, scaleFactor: Float) {
        turntable.components[TransformComponent::class.java]?.apply {
            setEulerAngles(EulerAngles(0f, yawDegrees, 0f))
            setScaleVector(Vector3(scaleFactor, scaleFactor, scaleFactor))
        }
    }

    fun applyMood(mood: LightingMood) {
        when (mood) {
            LightingMood.MORNING -> {
                keyLight.components.set(
                    DirectionalLightComponent(
                        Color4(1.0f, 0.98f, 0.93f, 1.0f),
                        3200f,
                        castsShadowEnabled = true,
                    ),
                )
                keyLight.components[TransformComponent::class.java]
                    ?.setQuaternion(EulerAngles(-52f, 35f, 0f).toQuat())

                fillLight.components.set(
                    PointLightComponent(Color4(0.75f, 0.88f, 1.0f, 1.0f), 1100f, 2.2f),
                )
                hearthLight.components.set(
                    PointLightComponent(Color4(1.0f, 0.85f, 0.65f, 1.0f), 180f, 0.6f),
                )
                windowMaterials.forEach { mat ->
                    mat.setBaseColor(Color4(0.32f, 0.42f, 0.56f, 1.0f))
                    mat.setEmissiveColor(Color4(0.08f, 0.09f, 0.12f, 1.0f))
                }
            }

            LightingMood.GOLDEN_SUNSET -> {
                keyLight.components.set(
                    DirectionalLightComponent(
                        Color4(1.0f, 0.58f, 0.28f, 1.0f),
                        2900f,
                        castsShadowEnabled = true,
                    ),
                )
                keyLight.components[TransformComponent::class.java]
                    ?.setQuaternion(EulerAngles(-24f, -48f, 0f).toQuat())

                fillLight.components.set(
                    PointLightComponent(Color4(0.72f, 0.46f, 0.78f, 1.0f), 900f, 2.2f),
                )
                hearthLight.components.set(
                    PointLightComponent(Color4(1.0f, 0.62f, 0.22f, 1.0f), 650f, 0.9f),
                )
                windowMaterials.forEach { mat ->
                    mat.setBaseColor(Color4(1.0f, 0.74f, 0.30f, 1.0f))
                    mat.setEmissiveColor(Color4(0.95f, 0.52f, 0.14f, 1.0f))
                }
            }

            LightingMood.TORCHLIT_NIGHT -> {
                keyLight.components.set(
                    DirectionalLightComponent(
                        Color4(0.34f, 0.48f, 0.86f, 1.0f),
                        1200f,
                        castsShadowEnabled = true,
                    ),
                )
                keyLight.components[TransformComponent::class.java]
                    ?.setQuaternion(EulerAngles(-42f, 145f, 0f).toQuat())

                fillLight.components.set(
                    PointLightComponent(Color4(0.24f, 0.34f, 0.68f, 1.0f), 600f, 2.2f),
                )
                hearthLight.components.set(
                    PointLightComponent(Color4(1.0f, 0.56f, 0.16f, 1.0f), 1450f, 1.2f),
                )
                windowMaterials.forEach { mat ->
                    mat.setBaseColor(Color4(1.0f, 0.82f, 0.36f, 1.0f))
                    mat.setEmissiveColor(Color4(1.0f, 0.68f, 0.18f, 1.0f))
                }
            }
        }
    }

    fun applySelectedSuite(selectedSuiteId: String) {
        hotspots.forEach { spot ->
            val isSelected = spot.suiteId == selectedSuiteId
            val scale = if (isSelected) 1.38f else 0.90f
            spot.entity.components[TransformComponent::class.java]?.setScaleVector(Vector3(scale, scale, scale))
            spot.ringEntity.components[TransformComponent::class.java]?.setScaleVector(
                if (isSelected) Vector3(1.25f, 1.25f, 1.25f) else Vector3(0.75f, 0.75f, 0.75f),
            )
            if (isSelected) {
                spot.orbMaterial.setBaseColor(Color4(0.24f, 0.74f, 1.0f, 1.0f))
                spot.orbMaterial.setEmissiveColor(Color4(0.18f, 0.66f, 1.0f, 1.0f))
                spot.ringMaterial.setBaseColor(Color4(1.0f, 0.82f, 0.30f, 1.0f))
                spot.ringMaterial.setEmissiveColor(Color4(1.0f, 0.72f, 0.22f, 1.0f))
            } else {
                spot.orbMaterial.setBaseColor(Color4(0.88f, 0.90f, 0.96f, 1.0f))
                spot.orbMaterial.setEmissiveColor(Color4(0.22f, 0.26f, 0.35f, 1.0f))
                spot.ringMaterial.setBaseColor(Color4(0.68f, 0.74f, 0.84f, 1.0f))
                spot.ringMaterial.setEmissiveColor(Color4(0.10f, 0.14f, 0.20f, 1.0f))
            }
        }
    }

    fun findSuiteIdForHit(hit: Entity?): String? {
        var current = hit
        while (current != null) {
            val match = hotspots.firstOrNull { it.entity.id == current.id || it.ringEntity.id == current.id }
            if (match != null) return match.suiteId
            current = current.getParent()
        }
        return null
    }

    fun ownsEntity(hit: Entity?): Boolean {
        var current = hit
        while (current != null) {
            if (current.id == root.id || current.id == turntable.id) return true
            current = current.getParent()
        }
        return false
    }

    fun destroy() {
        root.destroy(true)
    }
}

object CastleDioramaBuilder {

    fun build(castle: CastleListing, mood: LightingMood, selectedSuiteId: String): CastleDioramaRig {
        val root = Entity().apply {
            setName("castle_scene_root")
            components[TransformComponent::class.java]?.setPosition(Vector3(0f, -0.05f, 0f))
        }
        val turntable = Entity().apply {
            setName("castle_turntable")
        }
        root.addChild(turntable)

        // Scene Lights (parented to root so lighting stays fixed as turntable spins)
        val keyLight = Entity().apply {
            setName("castle_key_light")
            components[TransformComponent::class.java]?.setPosition(Vector3(0.4f, 0.55f, 0.45f))
        }
        val fillLight = Entity().apply {
            setName("castle_fill_light")
            components[TransformComponent::class.java]?.setPosition(Vector3(-0.45f, 0.35f, 0.35f))
        }
        val hearthLight = Entity().apply {
            setName("castle_hearth_light")
            components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.10f, 0.08f))
        }
        root.addChild(keyLight)
        root.addChild(fillLight)
        root.addChild(hearthLight)

        val windowMaterials = mutableListOf<PhysicallyBasedMaterial>()
        val hotspotPositions: List<Vector3> = when (castle.id) {
            "valombre" -> buildValombreChateau(turntable, windowMaterials)
            "eilean_dorn" -> buildEileanDornKeep(turntable, windowMaterials)
            "falkenstein" -> buildFalkensteinCitadel(turntable, windowMaterials)
            "solterra" -> buildSolterraCitadel(turntable, windowMaterials)
            else -> buildValombreChateau(turntable, windowMaterials)
        }

        // Attach broad drag collider on turntable base so user can drag anywhere on the diorama
        val baseCollider = Entity().apply {
            setName("castle_drag_collider")
            components[TransformComponent::class.java]?.setPosition(Vector3(0f, 0.06f, 0f))
            components.set(
                CollisionComponent(
                    collisionShape = listOf(ShapeResource.createBox(Vector3(0.32f, 0.16f, 0.32f))),
                    physicsMaterial = PhysicsMaterialResource(),
                ),
            )
            components.set(InteractableComponent())
        }
        turntable.addChild(baseCollider)

        // Create 3 interactive 3D Suite Hotspot Beacons mapped to castle.suites
        val hotspots = castle.suites.mapIndexed { index, suite ->
            val pos = hotspotPositions.getOrElse(index) { Vector3((index - 1) * 0.08f, 0.19f, 0f) }
            createHotspot(
                parent = turntable,
                index = index,
                suiteId = suite.id,
                position = pos,
            )
        }

        val rig = CastleDioramaRig(
            root = root,
            turntable = turntable,
            keyLight = keyLight,
            fillLight = fillLight,
            hearthLight = hearthLight,
            windowMaterials = windowMaterials,
            hotspots = hotspots,
        )
        rig.applyMood(mood)
        rig.applySelectedSuite(selectedSuiteId)
        return rig
    }

    // 1. Chateau de Valombre — French Renaissance Limestone Chateau with Moat & Twin Slate Turrets
    private fun buildValombreChateau(
        parent: Entity,
        windows: MutableList<PhysicallyBasedMaterial>,
    ): List<Vector3> {
        val moatMat = pbr(0.14f, 0.42f, 0.62f, roughness = 0.18f, metallic = 0.15f)
        val stoneBaseMat = pbr(0.54f, 0.52f, 0.48f, roughness = 0.85f)
        val limestoneMat = pbr(0.88f, 0.84f, 0.76f, roughness = 0.72f)
        val roofMat = pbr(0.20f, 0.26f, 0.38f, roughness = 0.48f, metallic = 0.15f)
        val goldMat = pbr(0.92f, 0.74f, 0.28f, roughness = 0.25f, metallic = 0.85f)
        val hedgeMat = pbr(0.16f, 0.44f, 0.24f, roughness = 0.88f)

        // Circular moat & stone island terrace
        addCylinder(parent, "moat_water", 0.165f, 0.014f, Vector3(0f, 0.0f, 0f), moatMat)
        addCylinder(parent, "moat_rim", 0.172f, 0.008f, Vector3(0f, -0.005f, 0f), stoneBaseMat)
        addBox(parent, "chateau_plaza", Vector3(0.22f, 0.022f, 0.16f), Vector3(0f, 0.015f, -0.01f), stoneBaseMat, 0.004f)
        addBox(parent, "entry_bridge", Vector3(0.044f, 0.012f, 0.09f), Vector3(0f, 0.012f, 0.105f), stoneBaseMat, 0.002f)

        // Symmetrical French Renaissance facade & wings
        addBox(parent, "main_hall", Vector3(0.15f, 0.072f, 0.068f), Vector3(0f, 0.060f, -0.02f), limestoneMat, 0.003f)
        addBox(parent, "main_roof", Vector3(0.156f, 0.026f, 0.056f), Vector3(0f, 0.108f, -0.02f), roofMat, 0.004f)

        addBox(parent, "east_wing", Vector3(0.050f, 0.058f, 0.084f), Vector3(0.075f, 0.053f, 0.012f), limestoneMat, 0.003f)
        addBox(parent, "east_roof", Vector3(0.054f, 0.022f, 0.088f), Vector3(0.075f, 0.092f, 0.012f), roofMat, 0.004f)

        addBox(parent, "west_wing", Vector3(0.050f, 0.058f, 0.084f), Vector3(-0.075f, 0.053f, 0.012f), limestoneMat, 0.003f)
        addBox(parent, "west_roof", Vector3(0.054f, 0.022f, 0.088f), Vector3(-0.075f, 0.092f, 0.012f), roofMat, 0.004f)

        // Twin tall corner turrets with conical slate spires & gold finials
        listOf(
            Triple("turret_nw", -0.078f, -0.045f),
            Triple("turret_ne", 0.078f, -0.045f),
            Triple("turret_sw", -0.086f, 0.052f),
            Triple("turret_se", 0.086f, 0.052f),
        ).forEach { (tag, x, z) ->
            val tall = z < 0f
            val h = if (tall) 0.125f else 0.092f
            val r = if (tall) 0.024f else 0.020f
            addCylinder(parent, tag, r, h, Vector3(x, 0.024f + h / 2f, z), limestoneMat)
            addCone(parent, "${tag}_spire", r * 1.18f, if (tall) 0.058f else 0.044f, Vector3(x, 0.024f + h + (if (tall) 0.028f else 0.021f), z), roofMat)
            addSphere(parent, "${tag}_finial", 0.005f, Vector3(x, 0.024f + h + (if (tall) 0.058f else 0.044f), z), goldMat)
        }

        // Central lantern spire
        addCylinder(parent, "central_lantern", 0.014f, 0.040f, Vector3(0f, 0.136f, -0.02f), limestoneMat)
        addCone(parent, "central_spire", 0.018f, 0.036f, Vector3(0f, 0.172f, -0.02f), roofMat)

        // Parterre moat garden hedges
        addBox(parent, "hedge_left", Vector3(0.042f, 0.010f, 0.024f), Vector3(-0.042f, 0.030f, 0.048f), hedgeMat, 0.003f)
        addBox(parent, "hedge_right", Vector3(0.042f, 0.010f, 0.024f), Vector3(0.042f, 0.030f, 0.048f), hedgeMat, 0.003f)

        // Glowing castle windows
        val winMat = createWindowMaterial(windows)
        listOf(-0.040f, -0.014f, 0.014f, 0.040f).forEachIndexed { idx, x ->
            addBox(parent, "win_front_$idx", Vector3(0.012f, 0.020f, 0.004f), Vector3(x, 0.068f, 0.016f), winMat)
        }
        addBox(parent, "win_east", Vector3(0.004f, 0.018f, 0.026f), Vector3(0.101f, 0.058f, 0.012f), winMat)
        addBox(parent, "win_west", Vector3(0.004f, 0.018f, 0.026f), Vector3(-0.101f, 0.058f, 0.012f), winMat)

        return listOf(
            Vector3(-0.078f, 0.228f, -0.045f), // Lantern Turret Suite (North Spire)
            Vector3(0.088f, 0.145f, 0.012f),   // Grand Tapestry Chamber (Royal East Wing)
            Vector3(0.0f, 0.082f, 0.102f),     // Moat Conservatory Loft (South Archway)
        )
    }

    // 2. Eilean Dorn Keep — Scottish Highland Loch Fortress with Stone Bridge & Watchtower
    private fun buildEileanDornKeep(
        parent: Entity,
        windows: MutableList<PhysicallyBasedMaterial>,
    ): List<Vector3> {
        val lochMat = pbr(0.08f, 0.22f, 0.34f, roughness = 0.20f, metallic = 0.22f)
        val rockMat = pbr(0.30f, 0.32f, 0.35f, roughness = 0.92f)
        val graniteMat = pbr(0.48f, 0.50f, 0.52f, roughness = 0.86f)
        val darkSlateMat = pbr(0.22f, 0.24f, 0.28f, roughness = 0.65f)
        val heatherMat = pbr(0.24f, 0.36f, 0.22f, roughness = 0.90f)
        val brassMat = pbr(0.82f, 0.64f, 0.28f, roughness = 0.28f, metallic = 0.85f)

        // Loch base & rocky peninsula crag
        addCylinder(parent, "loch_water", 0.168f, 0.012f, Vector3(0f, 0.0f, 0f), lochMat)
        addCylinder(parent, "island_crag", 0.118f, 0.032f, Vector3(-0.01f, 0.018f, -0.01f), rockMat)
        addCylinder(parent, "island_moss", 0.105f, 0.010f, Vector3(-0.01f, 0.036f, -0.01f), heatherMat)

        // Multi-arch stone causeway bridge across the loch
        addBox(parent, "causeway_deck", Vector3(0.030f, 0.010f, 0.115f), Vector3(0.03f, 0.022f, 0.095f), graniteMat, 0.002f)
        addBox(parent, "bridge_pier_1", Vector3(0.024f, 0.024f, 0.016f), Vector3(0.03f, 0.010f, 0.085f), rockMat)
        addBox(parent, "bridge_pier_2", Vector3(0.024f, 0.024f, 0.016f), Vector3(0.03f, 0.010f, 0.125f), rockMat)
        addBox(parent, "gatehouse", Vector3(0.048f, 0.052f, 0.034f), Vector3(0.03f, 0.056f, 0.042f), graniteMat, 0.002f)

        // Central massive Highland Great Keep
        addBox(parent, "great_keep", Vector3(0.096f, 0.096f, 0.084f), Vector3(-0.01f, 0.086f, -0.018f), graniteMat, 0.003f)
        addBox(parent, "keep_roof", Vector3(0.086f, 0.022f, 0.074f), Vector3(-0.01f, 0.140f, -0.018f), darkSlateMat, 0.003f)

        // Battlement merlons around the keep parapet
        listOf(-0.040f, -0.014f, 0.014f, 0.040f).forEachIndexed { i, x ->
            addBox(parent, "merlon_f_$i", Vector3(0.014f, 0.012f, 0.010f), Vector3(x - 0.01f, 0.138f, 0.022f), graniteMat)
            addBox(parent, "merlon_b_$i", Vector3(0.014f, 0.012f, 0.010f), Vector3(x - 0.01f, 0.138f, -0.058f), graniteMat)
        }

        // Tall Seaward Stargazing Watchtower with brass dome ring
        addCylinder(parent, "watchtower", 0.028f, 0.142f, Vector3(-0.068f, 0.104f, -0.032f), graniteMat)
        addSphere(parent, "observatory_dome", 0.025f, Vector3(-0.068f, 0.176f, -0.032f), brassMat)
        addBox(parent, "outer_curtain", Vector3(0.14f, 0.036f, 0.016f), Vector3(-0.01f, 0.052f, 0.036f), graniteMat)

        // Warm glowing hearth windows
        val winMat = createWindowMaterial(windows)
        addBox(parent, "keep_win_1", Vector3(0.018f, 0.024f, 0.004f), Vector3(-0.028f, 0.096f, 0.026f), winMat)
        addBox(parent, "keep_win_2", Vector3(0.018f, 0.024f, 0.004f), Vector3(0.010f, 0.096f, 0.026f), winMat)
        addBox(parent, "tower_win", Vector3(0.012f, 0.020f, 0.012f), Vector3(-0.068f, 0.140f, -0.005f), winMat)

        return listOf(
            Vector3(-0.068f, 0.222f, -0.032f), // Stargazing Watchtower
            Vector3(-0.010f, 0.178f, -0.018f), // Laird's Hearth Quarters
            Vector3(0.030f, 0.112f, 0.056f),   // Gatehouse Arch Suite
        )
    }

    // 3. Burg Falkenstein — Tyrolean Alpine Cliff Stronghold with Snow Peaks & Thermal Bath
    private fun buildFalkensteinCitadel(
        parent: Entity,
        windows: MutableList<PhysicallyBasedMaterial>,
    ): List<Vector3> {
        val alpineRockMat = pbr(0.38f, 0.40f, 0.45f, roughness = 0.88f)
        val snowMat = pbr(0.94f, 0.96f, 0.99f, roughness = 0.55f)
        val wallMat = pbr(0.76f, 0.74f, 0.70f, roughness = 0.78f)
        val redRoofMat = pbr(0.58f, 0.20f, 0.18f, roughness = 0.60f)
        val thermalWaterMat = pbr(0.18f, 0.78f, 0.86f, roughness = 0.14f, metallic = 0.10f).apply {
            setEmissiveColor(Color4(0.06f, 0.34f, 0.42f, 1.0f))
        }

        // Stepped alpine granite cliff pedestal
        addCylinder(parent, "cliff_base", 0.155f, 0.026f, Vector3(0f, 0.0f, 0f), alpineRockMat)
        addCylinder(parent, "cliff_mid", 0.120f, 0.038f, Vector3(0f, 0.030f, -0.008f), alpineRockMat)
        addCylinder(parent, "cliff_snow_cap", 0.116f, 0.008f, Vector3(0f, 0.050f, -0.008f), snowMat)

        // Dramatic flanking snow peaks behind the fortress
        addCone(parent, "peak_left", 0.055f, 0.120f, Vector3(-0.090f, 0.072f, -0.070f), alpineRockMat)
        addCone(parent, "peak_left_snow", 0.028f, 0.055f, Vector3(-0.090f, 0.108f, -0.070f), snowMat)
        addCone(parent, "peak_right", 0.048f, 0.100f, Vector3(0.092f, 0.062f, -0.065f), alpineRockMat)
        addCone(parent, "peak_right_snow", 0.024f, 0.048f, Vector3(0.092f, 0.092f, -0.065f), snowMat)

        // Central Alpine Citadel & steep Tyrolean roofs
        addBox(parent, "citadel_core", Vector3(0.104f, 0.074f, 0.072f), Vector3(0.005f, 0.088f, 0.0f), wallMat, 0.003f)
        addBox(parent, "citadel_roof", Vector3(0.112f, 0.028f, 0.078f), Vector3(0.005f, 0.136f, 0.0f), redRoofMat, 0.004f)

        // Soaring Eagle's Nest Summit Tower
        addBox(parent, "summit_tower", Vector3(0.038f, 0.128f, 0.038f), Vector3(0.045f, 0.116f, -0.018f), wallMat, 0.002f)
        addCone(parent, "summit_spire", 0.030f, 0.056f, Vector3(0.045f, 0.205f, -0.018f), redRoofMat)

        // Cantilevered West Cliff Thermal Sanctuary Terrace
        addBox(parent, "thermal_deck", Vector3(0.066f, 0.014f, 0.060f), Vector3(-0.072f, 0.060f, 0.022f), wallMat, 0.003f)
        addBox(parent, "thermal_pool", Vector3(0.050f, 0.008f, 0.044f), Vector3(-0.072f, 0.068f, 0.022f), thermalWaterMat, 0.003f)

        val winMat = createWindowMaterial(windows)
        listOf(-0.022f, 0.006f, 0.034f).forEachIndexed { idx, x ->
            addBox(parent, "falk_win_$idx", Vector3(0.014f, 0.020f, 0.004f), Vector3(x, 0.094f, 0.038f), winMat)
        }
        addBox(parent, "tower_clock_win", Vector3(0.016f, 0.016f, 0.004f), Vector3(0.045f, 0.156f, 0.003f), winMat)

        return listOf(
            Vector3(0.045f, 0.252f, -0.018f), // Eagle's Nest Observatory
            Vector3(-0.072f, 0.114f, 0.022f), // Vaulted Thermal Sanctuary
            Vector3(-0.005f, 0.172f, 0.024f), // Alpine Knight's Hall
        )
    }

    // 4. Castello di Solterra — Tuscan Hilltop Citadel with Campanile Bell Tower & Cypresses
    private fun buildSolterraCitadel(
        parent: Entity,
        windows: MutableList<PhysicallyBasedMaterial>,
    ): List<Vector3> {
        val hillMat = pbr(0.54f, 0.56f, 0.30f, roughness = 0.88f)
        val ochreMat = pbr(0.84f, 0.70f, 0.48f, roughness = 0.78f)
        val terracottaMat = pbr(0.72f, 0.34f, 0.22f, roughness = 0.68f)
        val cypressMat = pbr(0.12f, 0.34f, 0.18f, roughness = 0.86f)
        val trunkMat = pbr(0.36f, 0.24f, 0.16f, roughness = 0.90f)

        // Stepped Tuscan hilltop terrace
        addCylinder(parent, "tuscan_hill_base", 0.162f, 0.020f, Vector3(0f, 0.0f, 0f), hillMat)
        addCylinder(parent, "tuscan_hill_top", 0.128f, 0.022f, Vector3(0f, 0.020f, 0f), hillMat)

        // Sun Cloister Courtyard & Villa Wings
        addBox(parent, "cloister_main", Vector3(0.132f, 0.062f, 0.056f), Vector3(-0.010f, 0.060f, -0.025f), ochreMat, 0.003f)
        addBox(parent, "cloister_roof", Vector3(0.140f, 0.018f, 0.064f), Vector3(-0.010f, 0.098f, -0.025f), terracottaMat, 0.003f)

        addBox(parent, "cloister_loggia", Vector3(0.056f, 0.048f, 0.072f), Vector3(-0.058f, 0.052f, 0.028f), ochreMat, 0.003f)
        addBox(parent, "loggia_roof", Vector3(0.062f, 0.016f, 0.078f), Vector3(-0.058f, 0.082f, 0.028f), terracottaMat, 0.003f)

        addBox(parent, "courtyard_wall", Vector3(0.090f, 0.026f, 0.014f), Vector3(0.012f, 0.042f, 0.062f), ochreMat)

        // Tall Square Campanile Bell Tower
        addBox(parent, "campanile", Vector3(0.040f, 0.148f, 0.040f), Vector3(0.062f, 0.102f, -0.016f), ochreMat, 0.002f)
        addCone(parent, "campanile_cap", 0.032f, 0.036f, Vector3(0.062f, 0.194f, -0.016f), terracottaMat)

        // Slender Italian Cypress Trees along the courtyard drive
        listOf(
            Pair(-0.105f, 0.048f),
            Pair(-0.098f, -0.022f),
            Pair(0.104f, 0.044f),
            Pair(0.095f, 0.082f),
        ).forEachIndexed { idx, (x, z) ->
            addCylinder(parent, "cypress_trunk_$idx", 0.004f, 0.018f, Vector3(x, 0.032f, z), trunkMat)
            addCone(parent, "cypress_crown_$idx", 0.014f, 0.064f, Vector3(x, 0.068f, z), cypressMat)
        }

        val winMat = createWindowMaterial(windows)
        listOf(-0.044f, -0.012f, 0.020f).forEachIndexed { idx, x ->
            addBox(parent, "sol_win_$idx", Vector3(0.014f, 0.020f, 0.004f), Vector3(x, 0.064f, 0.005f), winMat)
        }
        addBox(parent, "bell_lantern", Vector3(0.022f, 0.022f, 0.042f), Vector3(0.062f, 0.156f, -0.016f), winMat)

        return listOf(
            Vector3(-0.058f, 0.126f, 0.028f), // Cypress Loggia Chamber
            Vector3(0.062f, 0.236f, -0.016f), // Campanile Bell Suite
            Vector3(0.012f, 0.086f, 0.062f),  // Vintner's Cloister Villa
        )
    }

    private fun createHotspot(
        parent: Entity,
        index: Int,
        suiteId: String,
        position: Vector3,
    ): HotspotBinding {
        val orbMat = pbr(0.24f, 0.74f, 1.0f, roughness = 0.22f, metallic = 0.25f)
        val ringMat = pbr(1.0f, 0.82f, 0.30f, roughness = 0.28f, metallic = 0.70f)

        val orb = ModelEntity(
            mesh = MeshResource.createSphere(radius = 0.014f),
            material = orbMat,
        ).apply {
            setName("suite_hotspot_$index")
            components[TransformComponent::class.java]?.setPosition(position)
            components.set(
                CollisionComponent(
                    collisionShape = listOf(ShapeResource.createSphere(radius = 0.028f)),
                    physicsMaterial = PhysicsMaterialResource(),
                ),
            )
            components.set(InteractableComponent())
            components.set(HoverEffectComponent())
        }

        val ring = ModelEntity(
            mesh = MeshResource.createTorus(outerRingRadius = 0.022f, innerRingRadius = 0.017f),
            material = ringMat,
        ).apply {
            setName("suite_hotspot_ring_$index")
            components[TransformComponent::class.java]?.setEulerAngles(EulerAngles(68f, 0f, 0f))
        }
        orb.addChild(ring)
        parent.addChild(orb)

        return HotspotBinding(
            suiteId = suiteId,
            entity = orb,
            orbMaterial = orbMat,
            ringEntity = ring,
            ringMaterial = ringMat,
            basePosition = position,
        )
    }

    private fun createWindowMaterial(windows: MutableList<PhysicallyBasedMaterial>): PhysicallyBasedMaterial {
        val mat = pbr(1.0f, 0.78f, 0.34f, roughness = 0.20f, metallic = 0.10f)
        windows.add(mat)
        return mat
    }

    private fun pbr(
        r: Float,
        g: Float,
        b: Float,
        roughness: Float = 0.75f,
        metallic: Float = 0.0f,
    ): PhysicallyBasedMaterial =
        PhysicallyBasedMaterial.create(BlendingMode.OPAQUE).apply {
            setBaseColor(Color4(r, g, b, 1.0f))
            setRoughness(roughness)
            setMetallic(metallic)
        }

    private fun addBox(
        parent: Entity,
        name: String,
        size: Vector3,
        position: Vector3,
        material: PhysicallyBasedMaterial,
        cornerRadius: Float = 0f,
    ): Entity {
        val entity = ModelEntity(
            mesh = MeshResource.createBox(size = size, cornerRadius = cornerRadius),
            material = material,
        ).apply {
            setName(name)
            components[TransformComponent::class.java]?.setPosition(position)
        }
        parent.addChild(entity)
        return entity
    }

    private fun addCylinder(
        parent: Entity,
        name: String,
        radius: Float,
        height: Float,
        position: Vector3,
        material: PhysicallyBasedMaterial,
    ): Entity {
        val entity = ModelEntity(
            mesh = MeshResource.createCylinder(radius = radius, height = height),
            material = material,
        ).apply {
            setName(name)
            components[TransformComponent::class.java]?.setPosition(position)
        }
        parent.addChild(entity)
        return entity
    }

    private fun addCone(
        parent: Entity,
        name: String,
        radius: Float,
        height: Float,
        position: Vector3,
        material: PhysicallyBasedMaterial,
    ): Entity {
        val entity = ModelEntity(
            mesh = MeshResource.createCone(radius = radius, height = height),
            material = material,
        ).apply {
            setName(name)
            components[TransformComponent::class.java]?.setPosition(position)
        }
        parent.addChild(entity)
        return entity
    }

    private fun addSphere(
        parent: Entity,
        name: String,
        radius: Float,
        position: Vector3,
        material: PhysicallyBasedMaterial,
    ): Entity {
        val entity = ModelEntity(
            mesh = MeshResource.createSphere(radius = radius),
            material = material,
        ).apply {
            setName(name)
            components[TransformComponent::class.java]?.setPosition(position)
        }
        parent.addChild(entity)
        return entity
    }
}
