package space.kscience.visionforge.solid.three

import space.kscience.visionforge.solid.PolyLine
import three.core.Object3D
import kotlin.reflect.KClass

/**
 * Factory for creating three.js representations of [PolyLine] instances using the most suitable
 * line implementation for the configured thickness.
 *
 * Delegates to a regular line factory when the polyline thickness is `0`, and to a mesh-based
 * line factory when a non-zero thickness is specified. This allows thin polylines and thick
 * polylines to be rendered through the appropriate three.js object type while exposing a single
 * factory for [PolyLine].
 */
public object ThreeSmartLineFactory : ThreeFactory<PolyLine> {
    override val type: KClass<in PolyLine> get() = PolyLine::class

    override suspend fun build(
        three: ThreePlugin,
        vision: PolyLine,
        observe: Boolean,
    ): Object3D = if (vision.thickness == 0) {
        ThreeLineFactory.build(three, vision, observe)
    } else {
        ThreeMeshLineFactory.build(three, vision, observe)
    }
}