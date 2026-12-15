package space.kscience.visionforge.solid

import space.kscience.dataforge.meta.Meta
import space.kscience.kmath.geometry.Polygon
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

/**
 * Adds a quadrilateral face to a 3D model by splitting it into two triangular faces.
 *
 * The quadrilateral is created from triangles formed by vertex1, vertex2, vertex3 and
 * vertex1, vertex3, vertex4. If any vertex is not present in the current geometry model,
 * it is added automatically.
 *
 * @param vertex1 the first vertex of the quadrilateral
 * @param vertex2 the second vertex of the quadrilateral
 * @param vertex3 the third vertex of the quadrilateral
 * @param vertex4 the fourth vertex of the quadrilateral
 * @param normal optional external normal applied to both generated triangular faces
 * @param meta optional additional platform-specific parameters, such as color or texture index,
 * applied to both generated triangular faces
 */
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
public fun <T : Any> GeometryBuilder<T>.face(shape: List<FloatVector3D>, normal: FloatVector3D? = null) {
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

public class FloatPolygon3D(override val points: List<FloatVector3D>) : Polygon<FloatVector3D> {
    init {
        require(points.size >= 3) { "Polygon must have at least 3 points" }
    }
}

public fun Polygon<Float32Vector3D>.center(): Float32Vector3D = Float32Vector3D(
    points.map { it.x }.average(),
    points.map { it.y }.average(),
    points.map { it.z }.average()
)

/**
 * Adds a polygonal face decomposed to triangular polygons.
 *
 * The cap is created by computing the center point of the supplied vertices and adding
 * one triangular face for each edge between consecutive points and the center point.
 * The last point is connected back to the first point. This is intended for convex shapes.
 *
 * @param T the type of resulting geometry produced by this builder.
 * @param shape the ordered vertices that define the boundary of the cap.
 * @param normal optional external normal to apply to each generated face.
 */
public fun <T : Any> GeometryBuilder<T>.face(
    shape: Polygon<FloatVector3D>,
    normal: FloatVector3D? = null,
    meta: Meta = Meta.EMPTY
) {
    //FIXME won't work for non-convex shapes
    val center = shape.center()
    val points = shape.points
    for (i in 0 until (points.size - 1)) {
        face(points[i], points[i + 1], center, normal, meta)
    }
    face(points.last(), points.first(), center, normal, meta)
}

public fun <T : Any> GeometryBuilder<T>.face(
    shape: List<FloatVector3D>,
    normal: FloatVector3D? = null,
    meta: Meta = Meta.EMPTY
): Unit = face(FloatPolygon3D(shape), normal, meta)