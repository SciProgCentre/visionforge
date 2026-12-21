package space.kscience.visionforge.lwjgl

import space.kscience.dataforge.meta.Meta
import space.kscience.dataforge.meta.enum
import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.Name
import space.kscience.kmath.complex.Quaternion
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.kmath.geometry.euclidean3d.RotationOrder
import space.kscience.kmath.geometry.euclidean3d.fromEuler
import space.kscience.kmath.geometry.radians
import space.kscience.visionforge.getStyleProperty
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
        fun from(solid: Solid): SolidTransform {
            if (solid is SolidReference) return solid.localTransform()

            val prototype = solid.prototype
            if (prototype === solid) return solid.localTransform()

            val prototypeTransform = from(prototype)
            val quaternionValue = solid.properties.getValue(Solid.ROTATION_KEY)?.list
            val prototypeHasQuaternion = prototype.hasTransformQuaternion()
            val hasEulerOverride = solid.properties.getValue(Solid.X_ROTATION_KEY) != null ||
                solid.properties.getValue(Solid.Y_ROTATION_KEY) != null ||
                solid.properties.getValue(Solid.Z_ROTATION_KEY) != null
            val hasRotationOrderOverride = solid.properties.getValue(Solid.ROTATION_ORDER_KEY) != null ||
                solid.getStyleProperty(Solid.ROTATION_ORDER_KEY) != null
            val hasEulerValues = solid.transformProperty(Solid.X_ROTATION_KEY) != null ||
                solid.transformProperty(Solid.Y_ROTATION_KEY) != null ||
                solid.transformProperty(Solid.Z_ROTATION_KEY) != null
            val useEuler = hasEulerOverride ||
                (!prototypeHasQuaternion && (hasRotationOrderOverride || hasEulerValues))
            val rotation = when {
                quaternionValue != null -> solid.quaternionOrNull ?: prototypeTransform.rotation
                useEuler -> Quaternion.fromEuler(
                    solid.transformProperty(Solid.X_ROTATION_KEY)?.number?.radians ?: 0.0.radians,
                    solid.transformProperty(Solid.Y_ROTATION_KEY)?.number?.radians ?: 0.0.radians,
                    solid.transformProperty(Solid.Z_ROTATION_KEY)?.number?.radians ?: 0.0.radians,
                    solid.transformProperty(Solid.ROTATION_ORDER_KEY)?.enum<RotationOrder>() ?: RotationOrder.XYZ,
                )
                else -> prototypeTransform.rotation
            }

            return SolidTransform(
                position = Float32Vector3D(
                    solid.transformProperty(Solid.X_POSITION_KEY)?.number?.toFloat() ?: prototypeTransform.position.x,
                    solid.transformProperty(Solid.Y_POSITION_KEY)?.number?.toFloat() ?: prototypeTransform.position.y,
                    solid.transformProperty(Solid.Z_POSITION_KEY)?.number?.toFloat() ?: prototypeTransform.position.z,
                ),
                rotation = rotation,
                scale = Float32Vector3D(
                    solid.transformProperty(Solid.X_SCALE_KEY)?.number?.toFloat() ?: prototypeTransform.scale.x,
                    solid.transformProperty(Solid.Y_SCALE_KEY)?.number?.toFloat() ?: prototypeTransform.scale.y,
                    solid.transformProperty(Solid.Z_SCALE_KEY)?.number?.toFloat() ?: prototypeTransform.scale.z,
                ),
            )
        }
    }
}

private fun Solid.localTransform(): SolidTransform = SolidTransform(
    position = position ?: Float32Vector3D(x.toFloat(), y.toFloat(), z.toFloat()),
    rotation = quaternion,
    scale = scale ?: Float32Vector3D(scaleX.toFloat(), scaleY.toFloat(), scaleZ.toFloat()),
)

private fun Solid.transformProperty(name: Name): Meta? {
    properties[name]?.let { return it }
    getStyleProperty(name)?.let { return it }
    if (this is SolidReference) return null
    val prototype = prototype
    return if (prototype === this) null else prototype.transformProperty(name)
}

private fun Solid.hasTransformQuaternion(): Boolean {
    if (properties.getValue(Solid.ROTATION_KEY)?.list != null) return true
    if (this is SolidReference) return false
    val prototype = prototype
    return prototype !== this && prototype.hasTransformQuaternion()
}
