package com.xiaoxuansu.massingtable.scene

import com.pico.spatial.core.ecs.DirectionalLightComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.xiaoxuansu.massingtable.model.MassingEvaluator
import com.xiaoxuansu.massingtable.model.MassingParams
import com.xiaoxuansu.massingtable.model.RuleReport
import com.xiaoxuansu.massingtable.model.Site

class MassingScene(private val site: Site) {
    val root: Entity = Entity().apply { setName("massing-root") }

    private val plateMaterial = pbr(Color4(0.84f, 0.82f, 0.78f, 1f), roughness = 0.95f)
    private val setbackMaterial = pbr(Color4(0.36f, 0.56f, 0.86f, 0.35f), roughness = 0.6f, blending = BlendingMode.TRANSPARENT)
    private val blockMaterial = pbr(PASS_COLOR, roughness = 0.55f)
    private val postMaterial = pbr(Color4(0.45f, 0.45f, 0.47f, 1f), roughness = 0.8f)

    private val plate = unitBox("site-plate", plateMaterial)
    private val setbackPlate = unitBox("setback-plate", setbackMaterial)
    private val block = unitBox("massing-block", blockMaterial)
    private val heightPosts = List(4) { index -> unitBox("height-post-$index", postMaterial) }
    private val lamp = Entity().apply {
        setName("sun")
        components.set(DirectionalLightComponent(Color4(1f, 0.97f, 0.9f, 1f), 2.4f, false))
        components[TransformComponent::class.java]?.setEulerAngles(EulerAngles(pitch = -55f, yaw = 35f, roll = 0f))
    }

    private var lastSignature: Any? = null

    init {
        root.addChild(plate)
        root.addChild(setbackPlate)
        root.addChild(block)
        heightPosts.forEach(root::addChild)
        root.addChild(lamp)
    }

    fun apply(params: MassingParams, report: RuleReport, layout: SceneLayout) {
        val signature = Triple(params, report.allPassed, layout)
        if (signature == lastSignature) return
        lastSignature = signature

        val top = layout.plateTopY
        plate.place(
            size = Vector3(layout.length(site.widthMeters), PLATE_THICKNESS, layout.length(site.depthMeters)),
            center = Vector3(0f, top - PLATE_THICKNESS / 2f, 0f),
        )

        val buildableWidth = layout.length(MassingEvaluator.buildableWidth(site, params))
        val buildableDepth = layout.length(MassingEvaluator.buildableDepth(site, params))
        setbackPlate.place(
            size = Vector3(buildableWidth, SETBACK_THICKNESS, buildableDepth),
            center = Vector3(0f, top + SETBACK_THICKNESS / 2f, 0f),
        )

        val blockHeight = layout.length(params.heightMeters)
        block.place(
            size = Vector3(layout.length(report.footprint.widthMeters), blockHeight, layout.length(report.footprint.depthMeters)),
            center = Vector3(0f, top + blockHeight / 2f, 0f),
        )
        blockMaterial.setBaseColor(if (report.allPassed) PASS_COLOR else FAIL_COLOR)

        val postHeight = layout.length(site.maxHeightMeters)
        val halfWidth = layout.length(site.widthMeters) / 2f - POST_SIZE
        val halfDepth = layout.length(site.depthMeters) / 2f - POST_SIZE
        heightPosts.forEachIndexed { index, post ->
            val x = if (index % 2 == 0) -halfWidth else halfWidth
            val z = if (index < 2) -halfDepth else halfDepth
            post.place(
                size = Vector3(POST_SIZE, postHeight, POST_SIZE),
                center = Vector3(x, top + postHeight / 2f, z),
            )
        }
    }

    private fun unitBox(name: String, material: PhysicallyBasedMaterial): ModelEntity =
        ModelEntity(MeshResource.createBox(Vector3(1f, 1f, 1f)), material).apply { setName(name) }

    private fun ModelEntity.place(size: Vector3, center: Vector3) {
        components[TransformComponent::class.java]?.apply {
            setScaleVector(size)
            setPosition(center)
        }
    }

    private fun pbr(color: Color4, roughness: Float, blending: BlendingMode = BlendingMode.OPAQUE): PhysicallyBasedMaterial =
        PhysicallyBasedMaterial.create(blending).apply {
            setBaseColor(color)
            setMetallic(0f)
            setRoughness(roughness)
        }

    private companion object {
        val PASS_COLOR = Color4(0.93f, 0.91f, 0.86f, 1f)
        val FAIL_COLOR = Color4(0.86f, 0.34f, 0.28f, 1f)
        const val PLATE_THICKNESS = 0.012f
        const val SETBACK_THICKNESS = 0.002f
        const val POST_SIZE = 0.004f
    }
}
