package space.kscience.plotly.models.plots3d

// LLM generated code: 3D scene, axis, and camera layout models with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.appendAndAttach
import space.kscience.plotly.models.*

/**
 * Aspect mode for 3D scene subplots.
 */
public enum class SceneAspectMode {
    auto,
    cube,
    data,
    manual
}

/**
 * Drag mode for 3D scene subplots.
 */
public enum class SceneDragMode {
    orbit,
    turntable,
    zoom,
    pan,
    `false`
}

/**
 * Hover mode for 3D scene subplots.
 */
public enum class SceneHoverMode {
    closest,
    `false`
}

/**
 * Projection type for 3D camera.
 */
public enum class CameraProjectionType {
    perspective,
    orthographic
}

/**
 * Aspect ratio specification for 3D scene subplots.
 */
public class AspectRatio : Scheme() {
    public var x: Number? by number()
    public var y: Number? by number()
    public var z: Number? by number()

    public companion object : SchemeSpec<AspectRatio>(::AspectRatio)
}

/**
 * 3D vector for camera position, center, or up direction.
 */
public class CameraVector : Scheme() {
    public var x: Number? by number()
    public var y: Number? by number()
    public var z: Number? by number()

    public fun set(x: Number, y: Number, z: Number) {
        this.x = x
        this.y = y
        this.z = z
    }

    public companion object : SchemeSpec<CameraVector>(::CameraVector)
}

/**
 * Camera projection settings.
 */
public class CameraProjection : Scheme() {
    public var type: CameraProjectionType by enum(CameraProjectionType.perspective)

    public companion object : SchemeSpec<CameraProjection>(::CameraProjection)
}

/**
 * Camera configuration for 3D scenes.
 */
public class Camera : Scheme() {
    public var up: CameraVector by scheme(CameraVector)
    public var center: CameraVector by scheme(CameraVector)
    public var eye: CameraVector by scheme(CameraVector)
    public var projection: CameraProjection by scheme(CameraProjection)

    public fun up(block: CameraVector.() -> Unit) {
        up = CameraVector(block)
    }

    public fun center(block: CameraVector.() -> Unit) {
        center = CameraVector(block)
    }

    public fun eye(block: CameraVector.() -> Unit) {
        eye = CameraVector(block)
    }

    public fun projection(block: CameraProjection.() -> Unit) {
        projection = CameraProjection(block)
    }

    public companion object : SchemeSpec<Camera>(::Camera)
}

/**
 * 3D Scene Axis configuration extending standard [Axis].
 */
public class SceneAxis : Axis() {
    /**
     * Sets the background color of the 3D axis plane.
     */
    public val backgroundcolor: Color by color()

    /**
     * Determines whether or not this axis plane background is drawn.
     */
    public var showbackground: Boolean? by boolean()

    /**
     * Determines whether or not spikes (guide lines) are drawn in the 3D scene.
     */
    public var showspikes: Boolean? by boolean()

    /**
     * Determines whether or not spikes are shown on all sides of the scene.
     */
    public var spikesides: Boolean? by boolean()

    /**
     * Sets the thickness of the 3D spikes (in px).
     */
    public var spikethickness: Number? by number()

    /**
     * Sets the color of the 3D spikes.
     */
    public val spikecolor: Color by color()

    /**
     * Determines whether or not axis lines and ticks are drawn on all sides.
     */
    public var showaxeslabels: Boolean? by boolean()

    public companion object : SchemeSpec<SceneAxis>(::SceneAxis)
}

/**
 * Configuration for 3D subplots (`scene`, `scene2`, etc.).
 */
public class Scene : Scheme() {
    /**
     * X-axis configuration for the 3D scene.
     */
    public var xaxis: SceneAxis by scheme(SceneAxis)

    /**
     * Y-axis configuration for the 3D scene.
     */
    public var yaxis: SceneAxis by scheme(SceneAxis)

    /**
     * Z-axis configuration for the 3D scene.
     */
    public var zaxis: SceneAxis by scheme(SceneAxis)

    /**
     * Camera view position and projection configuration.
     */
    public var camera: Camera by scheme(Camera)

    /**
     * Aspect mode of the 3D scene.
     */
    public var aspectmode: SceneAspectMode by enum(SceneAspectMode.auto)

    /**
     * Manual aspect ratio of the 3D scene axes when [aspectmode] is set to [SceneAspectMode.manual].
     */
    public var aspectratio: AspectRatio by scheme(AspectRatio)

    /**
     * Drag interaction mode for 3D scene ([SceneDragMode.orbit], [SceneDragMode.turntable], etc.).
     */
    public var dragmode: SceneDragMode by enum(SceneDragMode.orbit)

    /**
     * Hover interaction mode for 3D scene.
     */
    public var hovermode: SceneHoverMode by enum(SceneHoverMode.closest)

    /**
     * Background color of the 3D scene.
     */
    public val bgcolor: Color by color()

    /**
     * Domain bounding box of the 3D subplot.
     */
    public var domain: Domain by scheme(Domain)

    public fun xaxis(block: SceneAxis.() -> Unit) {
        xaxis = SceneAxis(block)
    }

    public fun yaxis(block: SceneAxis.() -> Unit) {
        yaxis = SceneAxis(block)
    }

    public fun zaxis(block: SceneAxis.() -> Unit) {
        zaxis = SceneAxis(block)
    }

    public fun camera(block: Camera.() -> Unit) {
        camera = Camera(block)
    }

    public fun aspectratio(block: AspectRatio.() -> Unit) {
        aspectratio = AspectRatio(block)
    }

    public fun aspectratio(x: Number, y: Number, z: Number) {
        aspectratio {
            this.x = x
            this.y = y
            this.z = z
        }
    }

    public fun domain(block: Domain.() -> Unit) {
        domain = Domain(block)
    }

    /**
     * Adds an annotation to the 3D scene.
     */
    public fun annotation(block: Text.() -> Unit) {
        meta.appendAndAttach("annotations", Text(block).meta)
    }

    public companion object : SchemeSpec<Scene>(::Scene)
}

/**
 * Accesses or configures the primary 3D subplot (`scene`).
 */
public var Layout.scene: Scene
    get() = Scene.write(meta.getOrCreate("scene"))
    set(value) {
        meta["scene"] = value.meta
    }

/**
 * Configures a 3D subplot by index ([index] 1 for primary 'scene', 2+ for 'scene2', etc.).
 */
public fun Layout.scene(index: Int = 1, block: Scene.() -> Unit) {
    val key = if (index <= 1) "scene" else "scene$index"
    val sceneSpec = Scene.write(meta.getOrCreate(key))
    sceneSpec.apply(block)
}

/**
 * Configures a 3D subplot directly on a [Plot].
 */
public fun Plot.scene(index: Int = 1, block: Scene.() -> Unit) {
    layout.scene(index, block)
}
