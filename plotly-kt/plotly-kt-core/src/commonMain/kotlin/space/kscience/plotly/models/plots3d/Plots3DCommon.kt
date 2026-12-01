package space.kscience.plotly.models.plots3d

// LLM generated code: 3D sub-schemes (Lighting, Contours, Slices, Volume/Mesh settings) with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.dataforge.names.Name
import space.kscience.plotly.models.Color
import space.kscience.plotly.models.TraceValues
import space.kscience.plotly.models.color
import space.kscience.plotly.numberInRange

/**
 * Lighting parameters for 3D meshes and surfaces.
 */
public class Lighting : Scheme() {
    /**
     * Ambient light component (0 to 1).
     */
    public var ambient: Number by numberInRange(0.0..1.0)

    /**
     * Diffuse reflection constant (0 to 1).
     */
    public var diffuse: Number by numberInRange(0.0..1.0)

    /**
     * Specular reflection constant (0 to 2).
     */
    public var specular: Number by numberInRange(0.0..2.0)

    /**
     * Surface roughness factor (0 to 1).
     */
    public var roughness: Number by numberInRange(0.0..1.0)

    /**
     * Fresnel reflection coefficient (0 to 5).
     */
    public var fresnel: Number by numberInRange(0.0..5.0)

    public companion object : SchemeSpec<Lighting>(::Lighting)
}

/**
 * Light source 3D position coordinates.
 */
public class LightPosition : Scheme() {
    public var x: Number? by number()
    public var y: Number? by number()
    public var z: Number? by number()

    public fun set(x: Number, y: Number, z: Number) {
        this.x = x
        this.y = y
        this.z = z
    }

    public companion object : SchemeSpec<LightPosition>(::LightPosition)
}

/**
 * Surface contour projection to boundary planes.
 */
public class SurfaceContourProject : Scheme() {
    public var x: Boolean? by boolean()
    public var y: Boolean? by boolean()
    public var z: Boolean? by boolean()

    public companion object : SchemeSpec<SurfaceContourProject>(::SurfaceContourProject)
}

/**
 * Contour configuration for a single axis in 3D surface plots.
 */
public class SurfaceContourAxis : Scheme() {
    public var show: Boolean? by boolean()
    public var project: SurfaceContourProject by scheme(SurfaceContourProject)
    public val color: Color by color()
    public var width: Number? by number()
    public var highlight: Boolean? by boolean()
    public val highlightcolor: Color by color()
    public var highlightwidth: Number? by number()
    public var start: Number? by number()
    public var end: Number? by number()
    public var size: Number? by number()
    public var usecolormap: Boolean? by boolean()

    public fun project(block: SurfaceContourProject.() -> Unit) {
        project = SurfaceContourProject(block)
    }

    public companion object : SchemeSpec<SurfaceContourAxis>(::SurfaceContourAxis)
}

/**
 * 3D surface contour lines and projections configuration.
 */
public class SurfaceContours : Scheme() {
    public var x: SurfaceContourAxis by scheme(SurfaceContourAxis)
    public var y: SurfaceContourAxis by scheme(SurfaceContourAxis)
    public var z: SurfaceContourAxis by scheme(SurfaceContourAxis)

    public fun x(block: SurfaceContourAxis.() -> Unit) {
        x = SurfaceContourAxis(block)
    }

    public fun y(block: SurfaceContourAxis.() -> Unit) {
        y = SurfaceContourAxis(block)
    }

    public fun z(block: SurfaceContourAxis.() -> Unit) {
        z = SurfaceContourAxis(block)
    }

    public companion object : SchemeSpec<SurfaceContours>(::SurfaceContours)
}

/**
 * Scatter3D projection onto an axis plane.
 */
public class Scatter3DProjectionAxis : Scheme() {
    public var show: Boolean? by boolean()
    public var opacity: Number by numberInRange(0.0..1.0)
    public var scale: Number? by number()

    public companion object : SchemeSpec<Scatter3DProjectionAxis>(::Scatter3DProjectionAxis)
}

/**
 * Projections of 3D scatter points onto the coordinate planes.
 */
public class Scatter3DProjection : Scheme() {
    public var x: Scatter3DProjectionAxis by scheme(Scatter3DProjectionAxis)
    public var y: Scatter3DProjectionAxis by scheme(Scatter3DProjectionAxis)
    public var z: Scatter3DProjectionAxis by scheme(Scatter3DProjectionAxis)

    public fun x(block: Scatter3DProjectionAxis.() -> Unit) {
        x = Scatter3DProjectionAxis(block)
    }

    public fun y(block: Scatter3DProjectionAxis.() -> Unit) {
        y = Scatter3DProjectionAxis(block)
    }

    public fun z(block: Scatter3DProjectionAxis.() -> Unit) {
        z = Scatter3DProjectionAxis(block)
    }

    public companion object : SchemeSpec<Scatter3DProjection>(::Scatter3DProjection)
}

/**
 * 3D mesh contour settings.
 */
public class MeshContour : Scheme() {
    public var show: Boolean? by boolean()
    public val color: Color by color()
    public var width: Number? by number()

    public companion object : SchemeSpec<MeshContour>(::MeshContour)
}

/**
 * Intensity calculation mode for 3D meshes.
 */
public enum class MeshIntensityMode {
    vertex,
    cell
}

/**
 * Sizing mode for 3D cones.
 */
public enum class ConeSizeMode {
    scaled,
    absolute
}

/**
 * Anchor position for 3D cones.
 */
public enum class ConeAnchor {
    tip,
    tail,
    cm,
    center
}

/**
 * Starting seed coordinates for 3D streamtubes.
 */
public class StreamtubeStarts : Scheme() {
    public val x: TraceValues get() = TraceValues(this, Name.of("x"))
    public val y: TraceValues get() = TraceValues(this, Name.of("y"))
    public val z: TraceValues get() = TraceValues(this, Name.of("z"))

    public companion object : SchemeSpec<StreamtubeStarts>(::StreamtubeStarts)
}

/**
 * Slice specification along an axis for 3D volume/isosurface plots.
 */
public class VolumeSliceSpec : Scheme() {
    public var show: Boolean? by boolean()
    public var fill: Number? by number()
    public var locations: List<Number> by numberList()

    public companion object : SchemeSpec<VolumeSliceSpec>(::VolumeSliceSpec)
}

/**
 * Slices configuration along X, Y, and Z axes.
 */
public class VolumeSlices : Scheme() {
    public var x: VolumeSliceSpec by scheme(VolumeSliceSpec)
    public var y: VolumeSliceSpec by scheme(VolumeSliceSpec)
    public var z: VolumeSliceSpec by scheme(VolumeSliceSpec)

    public fun x(block: VolumeSliceSpec.() -> Unit) {
        x = VolumeSliceSpec(block)
    }

    public fun y(block: VolumeSliceSpec.() -> Unit) {
        y = VolumeSliceSpec(block)
    }

    public fun z(block: VolumeSliceSpec.() -> Unit) {
        z = VolumeSliceSpec(block)
    }

    public companion object : SchemeSpec<VolumeSlices>(::VolumeSlices)
}

/**
 * Cap specification along an axis for 3D volume/isosurface plots.
 */
public class VolumeCapSpec : Scheme() {
    public var show: Boolean? by boolean()
    public var fill: Number? by number()

    public companion object : SchemeSpec<VolumeCapSpec>(::VolumeCapSpec)
}

/**
 * Caps configuration along X, Y, and Z axes.
 */
public class VolumeCaps : Scheme() {
    public var x: VolumeCapSpec by scheme(VolumeCapSpec)
    public var y: VolumeCapSpec by scheme(VolumeCapSpec)
    public var z: VolumeCapSpec by scheme(VolumeCapSpec)

    public fun x(block: VolumeCapSpec.() -> Unit) {
        x = VolumeCapSpec(block)
    }

    public fun y(block: VolumeCapSpec.() -> Unit) {
        y = VolumeCapSpec(block)
    }

    public fun z(block: VolumeCapSpec.() -> Unit) {
        z = VolumeCapSpec(block)
    }

    public companion object : SchemeSpec<VolumeCaps>(::VolumeCaps)
}

/**
 * Surface representation in 3D volume plots.
 */
public class VolumeSurface : Scheme() {
    public var show: Boolean? by boolean()
    public var count: Number? by number()
    public var fill: Number? by number()

    public companion object : SchemeSpec<VolumeSurface>(::VolumeSurface)
}

/**
 * Surface representation in 3D isosurface plots.
 */
public class IsosurfaceSurface : Scheme() {
    public var show: Boolean? by boolean()
    public var count: Number? by number()
    public var fill: Number? by number()
    public var pattern: String? by string()

    public companion object : SchemeSpec<IsosurfaceSurface>(::IsosurfaceSurface)
}

/**
 * Bounding spaceframe configuration for 3D volume/isosurface plots.
 */
public class VolumeSpaceframe : Scheme() {
    public var show: Boolean? by boolean()
    public var fill: Number? by number()

    public companion object : SchemeSpec<VolumeSpaceframe>(::VolumeSpaceframe)
}
