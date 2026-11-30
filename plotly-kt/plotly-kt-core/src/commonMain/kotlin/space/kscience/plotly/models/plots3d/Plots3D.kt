package space.kscience.plotly.models.plots3d

// LLM generated code: 3D trace models (Scatter3D, Surface, Mesh3D, Cone, Streamtube, Volume, Isosurface) with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.models.*

/**
 * Scatter3D trace for 3D point clouds, trajectories, and line plots.
 */
public class Scatter3D : Trace() {
    init {
        type = TraceType.scatter3d
    }

    /**
     * Drawing mode for this 3D scatter trace ([ScatterMode.lines], [ScatterMode.markers], [ScatterMode.text], etc.).
     */
    public var mode: ScatterMode by enum(ScatterMode.lines)

    /**
     * If "-1", the real coordinates are projected. If "0", "1", or "2", the data is projected along x, y, or z axis.
     */
    public var surfaceaxis: Number? by number()

    /**
     * Sets the surface color of the fill area between line segments and the surface axis.
     */
    public val surfacecolor: Color by color()

    /**
     * Projections of scatter points onto coordinate planes.
     */
    public var projection: Scatter3DProjection by scheme(Scatter3DProjection)

    /**
     * Error bars along the Z-axis.
     */
    public var error_z: Error by scheme(Error)

    /**
     * Reference to the 3D scene subplot (e.g. "scene", "scene2").
     */
    public var scene: String? by string()

    public fun projection(block: Scatter3DProjection.() -> Unit) {
        projection = Scatter3DProjection(block)
    }

    public fun error_z(block: Error.() -> Unit) {
        error_z = Error(block)
    }

    public companion object : Factory<Scatter3D> {
        override fun build(): Scatter3D = Scatter3D()
    }
}

/**
 * Adds a [Scatter3D] trace to the plot.
 */
public inline fun Plot.scatter3d(block: Scatter3D.() -> Unit): Scatter3D {
    val trace = Scatter3D().apply(block)
    traces(trace)
    return trace
}

/**
 * Surface trace for 3D parametric and mathematical surface plots.
 */
public class Surface : Trace() {
    init {
        type = TraceType.surface
    }

    /**
     * Sets the surface color values mapped to the colorscale independently of z.
     */
    public val surfacecolor: TraceValues by axis

    /**
     * 3D contour lines and projections for the surface.
     */
    public var contours: SurfaceContours by scheme(SurfaceContours)

    /**
     * Determines whether or not a surface is drawn. (Useful when only displaying contours or lighting).
     */
    public var hidesurface: Boolean? by boolean()

    /**
     * Lighting parameters for the 3D surface.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot (e.g. "scene", "scene2").
     */
    public var scene: String? by string()

    public fun contours(block: SurfaceContours.() -> Unit) {
        contours = SurfaceContours(block)
    }

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<Surface> {
        override fun build(): Surface = Surface()
    }
}

/**
 * Adds a [Surface] trace to the plot.
 */
public inline fun Plot.surface(block: Surface.() -> Unit): Surface {
    val trace = Surface().apply(block)
    traces(trace)
    return trace
}

/**
 * Mesh3D trace for unstructured 3D triangular meshes and solid geometry.
 */
public class Mesh3D : Trace() {
    init {
        type = TraceType.mesh3d
    }

    /**
     * Vertex indices for triangle first vertex (i-coordinate).
     */
    public val i: TraceValues by axis

    /**
     * Vertex indices for triangle second vertex (j-coordinate).
     */
    public val j: TraceValues by axis

    /**
     * Vertex indices for triangle third vertex (k-coordinate).
     */
    public val k: TraceValues by axis

    /**
     * Intensity values for vertices or cells mapped to the colorscale.
     */
    public val intensity: TraceValues by axis

    /**
     * Determines whether [intensity] values are applied per vertex or per cell/face.
     */
    public var intensitymode: MeshIntensityMode by enum(MeshIntensityMode.vertex)

    /**
     * Sets the alpha shape factor for automatic mesh triangulation (-1 for Delaunay, 0 for convex hull, >0 for alpha shape).
     */
    public var alphahull: Number? by number()

    /**
     * Sets the Delaunay triangulation axis ('x', 'y', 'z').
     */
    public var delaunayaxis: String? by string()

    /**
     * Determines whether or not normal smoothing is applied across mesh faces.
     */
    public var flatshading: Boolean? by boolean()

    /**
     * Mesh contour lines configuration.
     */
    public var contour: MeshContour by scheme(MeshContour)

    /**
     * Lighting parameters for the 3D mesh.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot.
     */
    public var scene: String? by string()

    public fun contour(block: MeshContour.() -> Unit) {
        contour = MeshContour(block)
    }

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<Mesh3D> {
        override fun build(): Mesh3D = Mesh3D()
    }
}

/**
 * Adds a [Mesh3D] trace to the plot.
 */
public inline fun Plot.mesh3d(block: Mesh3D.() -> Unit): Mesh3D {
    val trace = Mesh3D().apply(block)
    traces(trace)
    return trace
}

/**
 * Cone trace for 3D vector fields and flow visualization.
 */
public class Cone : Trace() {
    init {
        type = TraceType.cone
    }

    /**
     * X-components of vector fields.
     */
    public val u: TraceValues by axis

    /**
     * Y-components of vector fields.
     */
    public val v: TraceValues by axis

    /**
     * Z-components of vector fields.
     */
    public val w: TraceValues by axis

    /**
     * Cone size reference scaling factor.
     */
    public var sizeref: Number? by number()

    /**
     * Cone sizing calculation mode ([ConeSizeMode.scaled] or [ConeSizeMode.absolute]).
     */
    public var sizemode: ConeSizeMode by enum(ConeSizeMode.scaled)

    /**
     * Cone anchor position ([ConeAnchor.tip], [ConeAnchor.tail], [ConeAnchor.cm], [ConeAnchor.center]).
     */
    public var anchor: ConeAnchor by enum(ConeAnchor.cm)

    /**
     * Lighting parameters for 3D cones.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot.
     */
    public var scene: String? by string()

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<Cone> {
        override fun build(): Cone = Cone()
    }
}

/**
 * Adds a [Cone] trace to the plot.
 */
public inline fun Plot.cone(block: Cone.() -> Unit): Cone {
    val trace = Cone().apply(block)
    traces(trace)
    return trace
}

/**
 * Streamtube trace for 3D velocity fields and fluid trajectory visualization.
 */
public class StreamTube : Trace() {
    init {
        type = TraceType.streamtube
    }

    /**
     * X-components of velocity vector fields.
     */
    public val u: TraceValues by axis

    /**
     * Y-components of velocity vector fields.
     */
    public val v: TraceValues by axis

    /**
     * Z-components of velocity vector fields.
     */
    public val w: TraceValues by axis

    /**
     * Seed starting coordinates for streamtubes.
     */
    public var starts: StreamtubeStarts by scheme(StreamtubeStarts)

    /**
     * Maximum number of streamtubes displayed.
     */
    public var maxdisplayed: Number? by number()

    /**
     * Sizing reference for streamtube diameter.
     */
    public var sizeref: Number? by number()

    /**
     * Lighting parameters.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot.
     */
    public var scene: String? by string()

    public fun starts(block: StreamtubeStarts.() -> Unit) {
        starts = StreamtubeStarts(block)
    }

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<StreamTube> {
        override fun build(): StreamTube = StreamTube()
    }
}

/**
 * Adds a [StreamTube] trace to the plot.
 */
public inline fun Plot.streamtube(block: StreamTube.() -> Unit): StreamTube {
    val trace = StreamTube().apply(block)
    traces(trace)
    return trace
}

/**
 * Volume trace for 3D scalar volumetric density rendering.
 */
public class Volume : Trace() {
    init {
        type = TraceType.volume
    }

    /**
     * 3D scalar volume field values.
     */
    public val value: TraceValues by axis

    /**
     * Minimum scalar value displayed.
     */
    public var isomin: Number? by number()

    /**
     * Maximum scalar value displayed.
     */
    public var isomax: Number? by number()

    /**
     * Iso-surface count and filling configuration.
     */
    public var surface: VolumeSurface by scheme(VolumeSurface)

    /**
     * Bounding spaceframe configuration.
     */
    public var spaceframe: VolumeSpaceframe by scheme(VolumeSpaceframe)

    /**
     * Orthogonal slice planes configuration.
     */
    public var slices: VolumeSlices by scheme(VolumeSlices)

    /**
     * Volume caps configuration.
     */
    public var caps: VolumeCaps by scheme(VolumeCaps)

    /**
     * Opacity scale mapping.
     */
    public var opacityscale: Value? by (this as MutableMetaProvider).value()

    /**
     * Determines whether or not normal smoothing is applied.
     */
    public var flatshading: Boolean? by boolean()

    /**
     * Lighting parameters.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot.
     */
    public var scene: String? by string()

    public fun surface(block: VolumeSurface.() -> Unit) {
        surface = VolumeSurface(block)
    }

    public fun spaceframe(block: VolumeSpaceframe.() -> Unit) {
        spaceframe = VolumeSpaceframe(block)
    }

    public fun slices(block: VolumeSlices.() -> Unit) {
        slices = VolumeSlices(block)
    }

    public fun caps(block: VolumeCaps.() -> Unit) {
        caps = VolumeCaps(block)
    }

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<Volume> {
        override fun build(): Volume = Volume()
    }
}

/**
 * Adds a [Volume] trace to the plot.
 */
public inline fun Plot.volume(block: Volume.() -> Unit): Volume {
    val trace = Volume().apply(block)
    traces(trace)
    return trace
}

/**
 * Isosurface trace for 3D scalar field iso-surfaces extraction.
 */
public class IsoSurface : Trace() {
    init {
        type = TraceType.isosurface
    }

    /**
     * 3D scalar volume field values.
     */
    public val value: TraceValues by axis

    /**
     * Minimum scalar value displayed.
     */
    public var isomin: Number? by number()

    /**
     * Maximum scalar value displayed.
     */
    public var isomax: Number? by number()

    /**
     * Iso-surface count, fill, and pattern configuration.
     */
    public var surface: IsosurfaceSurface by scheme(IsosurfaceSurface)

    /**
     * Bounding spaceframe configuration.
     */
    public var spaceframe: VolumeSpaceframe by scheme(VolumeSpaceframe)

    /**
     * Orthogonal slice planes configuration.
     */
    public var slices: VolumeSlices by scheme(VolumeSlices)

    /**
     * Volume caps configuration.
     */
    public var caps: VolumeCaps by scheme(VolumeCaps)

    /**
     * Determines whether or not normal smoothing is applied.
     */
    public var flatshading: Boolean? by boolean()

    /**
     * Lighting parameters.
     */
    public var lighting: Lighting by scheme(Lighting)

    /**
     * Position of the light source.
     */
    public var lightposition: LightPosition by scheme(LightPosition)

    /**
     * Reference to the 3D scene subplot.
     */
    public var scene: String? by string()

    public fun surface(block: IsosurfaceSurface.() -> Unit) {
        surface = IsosurfaceSurface(block)
    }

    public fun spaceframe(block: VolumeSpaceframe.() -> Unit) {
        spaceframe = VolumeSpaceframe(block)
    }

    public fun slices(block: VolumeSlices.() -> Unit) {
        slices = VolumeSlices(block)
    }

    public fun caps(block: VolumeCaps.() -> Unit) {
        caps = VolumeCaps(block)
    }

    public fun lighting(block: Lighting.() -> Unit) {
        lighting = Lighting(block)
    }

    public fun lightposition(block: LightPosition.() -> Unit) {
        lightposition = LightPosition(block)
    }

    public companion object : Factory<IsoSurface> {
        override fun build(): IsoSurface = IsoSurface()
    }
}

/**
 * Adds an [IsoSurface] trace to the plot.
 */
public inline fun Plot.isoSurface(block: IsoSurface.() -> Unit): IsoSurface {
    val trace = IsoSurface().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds an [IsoSurface] trace to the plot (lowercase alias).
 */
public inline fun Plot.isosurface(block: IsoSurface.() -> Unit): IsoSurface = isoSurface(block)
