package space.kscience.visionforge.lwjgl

import space.kscience.kmath.complex.Quaternion
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.kmath.geometry.euclidean3d.RotationOrder
import space.kscience.visionforge.solid.*
import space.kscience.visionforge.visible
import kotlin.test.Test
import kotlin.test.assertEquals

// LLM generated code: verify point-light world transforms, rotation conventions, visibility and safe property handling.
class PointLightingTest {
    @Test
    fun appliesNestedGroupAndLightTransforms() {
        val scene = SolidGroup().apply {
            position = Float32Vector3D(2f, 0f, 0f)
            pointLight(0f, 3f, 0f, name = "point")
        }
        val contribution = scene.collectPointLights().single()

        assertEquals(Float32Vector3D(2f, 3f, 0f), contribution.position)
        assertEquals(RgbColor.WHITE, contribution.color)
        assertEquals(1f, contribution.intensity)
    }

    @Test
    fun appliesParentScaleAndRotationToLightPosition() {
        val scene = SolidGroup().apply {
            scale = Float32Vector3D(2f, 2f, 2f)
            rotationZ = (Math.PI / 2.0).toFloat()
            solidGroup("nested") {
                pointLight(1f, 0f, 0f, name = "point")
            }
        }
        val contribution = scene.collectPointLights().single()

        assertEquals(0f, contribution.position.x, absoluteTolerance = 0.0001f)
        assertEquals(2f, contribution.position.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, contribution.position.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun appliesDefaultThreeJsEulerOrder() {
        val transform = SolidTransform.from(
            SolidGroup().apply {
                rotationX = (Math.PI / 2.0).toFloat()
                rotationY = (Math.PI / 2.0).toFloat()
            },
        )

        val rotated = transform.apply(Float32Vector3D(1f, 0f, 0f))
        assertEquals(0f, rotated.x, absoluteTolerance = 0.0001f)
        assertEquals(1f, rotated.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, rotated.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun appliesExplicitThreeJsEulerOrder() {
        val transform = SolidTransform.from(
            SolidGroup().apply {
                rotationX = (Math.PI / 2.0).toFloat()
                rotationY = (Math.PI / 2.0).toFloat()
                rotationOrder = RotationOrder.YXZ
            },
        )

        val rotated = transform.apply(Float32Vector3D(1f, 0f, 0f))
        assertEquals(0f, rotated.x, absoluteTolerance = 0.0001f)
        assertEquals(0f, rotated.y, absoluteTolerance = 0.0001f)
        assertEquals(-1f, rotated.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun appliesQuaternionRotation() {
        val transform = SolidTransform.from(
            SolidGroup().apply {
                quaternion = Quaternion(0.70710677, 0.0, 0.0, 0.70710677)
            },
        )

        val rotated = transform.apply(Float32Vector3D(1f, 0f, 0f))
        assertEquals(0f, rotated.x, absoluteTolerance = 0.0001f)
        assertEquals(1f, rotated.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, rotated.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun childLightRotationIsComposedInGroupLocalSpace() {
        val scene = SolidGroup().apply {
            rotationX = (Math.PI / 2.0).toFloat()
            solidGroup("nested") {
                rotationY = (Math.PI / 2.0).toFloat()
                pointLight(0f, 1f, 0f, name = "point")
            }
        }

        val position = scene.collectPointLights().single().position
        assertEquals(0f, position.x, absoluteTolerance = 0.0001f)
        assertEquals(0f, position.y, absoluteTolerance = 0.0001f)
        assertEquals(1f, position.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun referenceRootUsesItsOwnTransformAndComposesPrototypeChildren() {
        val prototype = SolidGroup().apply {
            position = Float32Vector3D(10f, 0f, 0f)
            quaternion = Quaternion(0.70710677, 0.0, 0.0, 0.70710677)
            solidGroup("child") {
                position = Float32Vector3D(0f, 1f, 0f)
            }
        }
        val scene = SolidGroup().apply {
            prototypes { set("model", prototype) }
        }
        val reference = scene.ref(space.kscience.dataforge.names.Name.parse("model"), "instance")
        val child = reference.getVision(space.kscience.dataforge.names.Name.parse("child"))!!
        val defaultPosition = SolidTransform.from(reference).apply(
            SolidTransform.from(child).apply(Float32Vector3D(0f, 0f, 0f)),
        )
        assertEquals(0f, defaultPosition.x, absoluteTolerance = 0.0001f)
        assertEquals(1f, defaultPosition.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, defaultPosition.z, absoluteTolerance = 0.0001f)

        reference.x = 2f
        reference.rotationZ = (Math.PI / 2.0).toFloat()
        val overriddenPosition = SolidTransform.from(reference).apply(
            SolidTransform.from(child).apply(Float32Vector3D(0f, 0f, 0f)),
        )
        assertEquals(1f, overriddenPosition.x, absoluteTolerance = 0.0001f)
        assertEquals(0f, overriddenPosition.y, absoluteTolerance = 0.0001f)
        assertEquals(0f, overriddenPosition.z, absoluteTolerance = 0.0001f)
    }

    // LLM generated code: reproduce lost transforms in nested reference groups and verify descendant overrides.
    @Test
    fun nestedReferenceGroupsPreserveLocalTransformsAndDescendantOverrides() {
        val scene = SolidGroup().apply {
            prototypes {
                solidGroup("leaf") {
                    position = Float32Vector3D(50f, 0f, 0f)
                    quaternion = Quaternion(0.70710677, 0.70710677, 0.0, 0.0)
                    solidGroup("branch") {
                        position = Float32Vector3D(0f, 2f, 0f)
                        rotationX = (Math.PI / 2.0).toFloat()
                        pointLight(0f, 1f, 0f, name = "point")
                    }
                }
                solidGroup("model") {
                    position = Float32Vector3D(100f, 0f, 0f)
                    ref(space.kscience.dataforge.names.Name.parse("leaf"), "inner").apply {
                        position = Float32Vector3D(2f, 0f, 0f)
                        rotationZ = (Math.PI / 2.0).toFloat()
                    }
                }
            }
        }
        val outer = scene.ref(space.kscience.dataforge.names.Name.parse("model"), "outer")
        val inner = outer.getVision(space.kscience.dataforge.names.Name.parse("inner")) as SolidContainer
        val branch = inner.getVision(space.kscience.dataforge.names.Name.parse("branch")) as SolidContainer
        val point = branch.getVision(space.kscience.dataforge.names.Name.parse("point"))!!

        fun worldPosition(): Float32Vector3D = listOf(
            SolidTransform.from(outer),
            SolidTransform.from(inner),
            SolidTransform.from(branch),
            SolidTransform.from(point),
        ).asReversed().fold(Float32Vector3D(0f, 0f, 0f)) { current, transform -> transform.apply(current) }

        val position = worldPosition()
        assertEquals(0f, position.x, absoluteTolerance = 0.0001f)
        assertEquals(0f, position.y, absoluteTolerance = 0.0001f)
        assertEquals(1f, position.z, absoluteTolerance = 0.0001f)

        inner.x = 4f
        branch.y = 3f

        val overriddenPosition = worldPosition()
        assertEquals(1f, overriddenPosition.x, absoluteTolerance = 0.0001f)
        assertEquals(0f, overriddenPosition.y, absoluteTolerance = 0.0001f)
        assertEquals(1f, overriddenPosition.z, absoluteTolerance = 0.0001f)

        branch.rotationY = (Math.PI / 2.0).toFloat()
        branch.rotationOrder = RotationOrder.YXZ
        val orderedRotation = SolidTransform.from(branch).apply(Float32Vector3D(1f, 0f, 0f))
        assertEquals(0f, orderedRotation.x, absoluteTolerance = 0.0001f)
        assertEquals(3f, orderedRotation.y, absoluteTolerance = 0.0001f)
        assertEquals(-1f, orderedRotation.z, absoluteTolerance = 0.0001f)
    }

    @Test
    fun skipsInvisibleAndInvalidLightsAndCapsTheShaderBatch() {
        val scene = SolidGroup().apply {
            solidGroup("hidden") {
                visible = false
                pointLight(0f, 0f, 0f, name = "hidden")
            }
            solidGroup("ignored") {
                ignore = true
                pointLight(0f, 0f, 0f, name = "ignored")
            }
            pointLight(0f, 0f, 0f, name = "invalid") { intensity = Double.NaN }
            pointLight(Float.NaN, 0f, 0f, name = "nonFinite")
            pointLight(0f, 0f, 0f, name = "valid") { intensity = 100.0 }
        }

        val lights = scene.collectPointLights()
        assertEquals(1, lights.size)
        assertEquals(16f, lights.single().intensity)
        assertEquals(8, MAX_POINT_LIGHTS)
    }
}