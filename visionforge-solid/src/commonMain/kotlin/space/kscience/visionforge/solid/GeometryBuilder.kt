package space.kscience.visionforge.solid

import space.kscience.dataforge.meta.Meta
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D

/**
 * @param T the type of resulting geometry
 */
public interface GeometryBuilder<T : Any> {
    /**
     * Add a face to a 3D model. If one of the vertices is not present in the current geometry model list of vertices,
     * it is added automatically.
     *
     * @param normal optional external normal to the face
     * @param meta optional additional platform-specific parameters like color or texture index
     */
    public fun face(
        vertex1: FloatVector3D,
        vertex2: FloatVector3D,
        vertex3: FloatVector3D,
        normal: FloatVector3D? = null,
        meta: Meta = Meta.EMPTY
    )

    public fun build(): T
}

public fun GeometryBuilder<*>.face4(
    vertex1: FloatVector3D,
    vertex2: FloatVector3D,
    vertex3: FloatVector3D,
    vertex4: FloatVector3D,
    normal: FloatVector3D? = null,
    meta: Meta = Meta.EMPTY
) {
    face(vertex1, vertex2, vertex3, normal, meta)
    face(vertex1, vertex3, vertex4, normal, meta)
}

/**
 * [GeometrySolid] is a [Solid] that can represent its own geometry as a set of polygons.
 */
public interface GeometrySolid : Solid {
    public fun <T : Any> toGeometry(geometryBuilder: GeometryBuilder<T>)
}

/**
 * Adds a triangular cap to this geometry builder from the specified polygon outline.
 *
 * The cap is created by computing the center point of the supplied vertices and adding
 * one triangular face for each edge between consecutive points and the center point.
 * The last point is connected back to the first point. This is intended for convex shapes.
 *
 * @param T the type of resulting geometry produced by this builder.
 * @param shape the ordered vertices that define the boundary of the cap.
 * @param normal optional external normal to apply to each generated face.
 */
public fun <T : Any> GeometryBuilder<T>.cap(shape: List<FloatVector3D>, normal: FloatVector3D? = null) {
    //FIXME won't work for non-convex shapes
    val center = Float32Vector3D(
        shape.map { it.x }.average(),
        shape.map { it.y }.average(),
        shape.map { it.z }.average()
    )
    for (i in 0 until (shape.size - 1)) {
        face(shape[i], shape[i + 1], center, normal)
    }
    face(shape.last(), shape.first(), center, normal)
}