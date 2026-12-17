package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.enum
import space.kscience.dataforge.meta.number
import space.kscience.kmath.complex.Quaternion
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.kmath.geometry.euclidean3d.RotationOrder
import space.kscience.kmath.geometry.euclidean3d.fromEuler
import space.kscience.kmath.geometry.radians
import space.kscience.visionforge.solid.*

internal data class SolidTransform(
    val position: Float32Vector3D,
    val rotation: Quaternion,
    val scale: Float32Vector3D,
) {
    fun apply(point: Float32Vector3D): Float32Vector3D {
        val scaledX = point.x * scale.x
        val scaledY = point.y * scale.y
        val scaledZ = point.z * scale.z
        val qx = rotation.x.toFloat()
        val qy = rotation.y.toFloat()
        val qz = rotation.z.toFloat()
        val qw = rotation.w.toFloat()
        val tx = 2f * (qy * scaledZ - qz * scaledY)
        val ty = 2f * (qz * scaledX - qx * scaledZ)
        val tz = 2f * (qx * scaledY - qy * scaledX)
        return Float32Vector3D(
            scaledX + qw * tx + (qy * tz - qz * ty) + position.x,
            scaledY + qw * ty + (qz * tx - qx * tz) + position.y,
            scaledZ + qw * tz + (qx * ty - qy * tx) + position.z,
        )
    }

    companion object {
        fun from(solid: Solid, source: Solid = solid): SolidTransform {
            if (solid is SolidReference) {
                return SolidTransform(
                    position = solid.position ?: Float32Vector3D(
                        solid.x.toFloat(),
                        solid.y.toFloat(),
                        solid.z.toFloat(),
                    ),
                    rotation = solid.quaternion,
                    scale = solid.scale ?: Float32Vector3D(
                        solid.scaleX.toFloat(),
                        solid.scaleY.toFloat(),
                        solid.scaleZ.toFloat(),
                    ),
                )
            }

            val position = source.position ?: Float32Vector3D(
                source.x.toFloat(),
                source.y.toFloat(),
                source.z.toFloat()
            )
            val quaternion = if (solid === source) {
                source.quaternion
            } else {
                val sourceQuaternion = source.quaternionOrNull
                val quaternionValue = solid.properties.getValue(Solid.ROTATION_KEY)?.list
                val hasEulerOverride = solid.properties.getValue(Solid.X_ROTATION_KEY) != null ||
                    solid.properties.getValue(Solid.Y_ROTATION_KEY) != null ||
                    solid.properties.getValue(Solid.Z_ROTATION_KEY) != null
                if (quaternionValue != null) {
                    solid.quaternionOrNull ?: sourceQuaternion ?: source.quaternion
                } else if (sourceQuaternion != null && !hasEulerOverride) {
                    sourceQuaternion
                } else {
                    Quaternion.fromEuler(
                        solid.readProperty(Solid.X_ROTATION_KEY, inherited = false).number?.radians ?: source.rotationX.radians,
                        solid.readProperty(Solid.Y_ROTATION_KEY, inherited = false).number?.radians ?: source.rotationY.radians,
                        solid.readProperty(Solid.Z_ROTATION_KEY, inherited = false).number?.radians ?: source.rotationZ.radians,
                        solid.readProperty(Solid.ROTATION_ORDER_KEY, inherited = false)?.enum<RotationOrder>() ?: source.rotationOrder,
                    )
                }
            }
            val scale = source.scale ?: Float32Vector3D(
                source.scaleX.toFloat(),
                source.scaleY.toFloat(),
                source.scaleZ.toFloat(),
            )
            if (solid !== source) {
                return SolidTransform(
                    position = Float32Vector3D(
                        solid.readProperty(Solid.X_POSITION_KEY, inherited = false).number?.toFloat() ?: position.x,
                        solid.readProperty(Solid.Y_POSITION_KEY, inherited = false).number?.toFloat() ?: position.y,
                        solid.readProperty(Solid.Z_POSITION_KEY, inherited = false).number?.toFloat() ?: position.z,
                    ),
                    rotation = quaternion,
                    scale = Float32Vector3D(
                        solid.readProperty(Solid.X_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.x,
                        solid.readProperty(Solid.Y_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.y,
                        solid.readProperty(Solid.Z_SCALE_KEY, inherited = false).number?.toFloat() ?: scale.z,
                    ),
                )
            }
            return SolidTransform(position, quaternion, scale)
        }
    }
}