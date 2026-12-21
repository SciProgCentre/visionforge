package space.kscience.plotly.models.polar

// LLM generated code: Polar and radar chart models with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.models.*
import space.kscience.plotly.numberInRange

/**
 * Angular unit used for theta values in polar charts.
 */
public enum class ThetaUnit {
    degrees,
    radians,
    gradians
}

/**
 * ScatterPolar trace for polar line, scatter, and radar charts.
 */
public class ScatterPolar : Trace() {
    init {
        type = TraceType.scatterpolar
    }

    /**
     * Radial coordinates of the points.
     */
    public val r: TraceValues by axis

    /**
     * Angular coordinates (theta) of the points.
     */
    public val theta: TraceValues by axis

    /**
     * Angular unit for theta coordinates ([ThetaUnit.degrees], [ThetaUnit.radians], [ThetaUnit.gradians]).
     */
    public var thetaunit: ThetaUnit by enum(ThetaUnit.degrees)

    /**
     * Drawing mode for the scatter points ([ScatterMode.lines], [ScatterMode.markers], etc.).
     */
    public var mode: ScatterMode by enum(ScatterMode.lines)

    /**
     * Area fill type under the trace ([FillType.toself], [FillType.tonext], etc.).
     */
    public var fill: FillType by enum(FillType.none)

    /**
     * Identifier of the polar subplot (e.g. "polar", "polar2").
     */
    public var subplot: String? by string()

    public companion object : Factory<ScatterPolar> {
        override fun build(): ScatterPolar = ScatterPolar()
    }
}

/**
 * Adds a [ScatterPolar] trace to the plot.
 */
public inline fun Plot.scatterpolar(block: ScatterPolar.() -> Unit): ScatterPolar {
    val trace = ScatterPolar().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ScatterPolar] trace to the plot (camelCase alias).
 */
public inline fun Plot.scatterPolar(block: ScatterPolar.() -> Unit): ScatterPolar = scatterpolar(block)

/**
 * Adds a WebGL-accelerated [ScatterPolar] trace (`scatterpolargl`) to the plot.
 */
public inline fun Plot.scatterpolargl(block: ScatterPolar.() -> Unit): ScatterPolar {
    val trace = ScatterPolar().apply {
        type = TraceType.scatterpolargl
        block()
    }
    traces(trace)
    return trace
}

/**
 * Adds a WebGL-accelerated [ScatterPolar] trace (`scatterpolargl`) to the plot (camelCase alias).
 */
public inline fun Plot.scatterPolarGl(block: ScatterPolar.() -> Unit): ScatterPolar = scatterpolargl(block)

/**
 * BarPolar trace for polar bar charts and wind roses.
 */
public class BarPolar : Trace() {
    init {
        type = TraceType.barpolar
    }

    /**
     * Radial lengths (heights) of the bars.
     */
    public val r: TraceValues by axis

    /**
     * Angular positions (theta) of the bars.
     */
    public val theta: TraceValues by axis

    /**
     * Angular width of each bar.
     */
    public val width: TraceValues by axis

    /**
     * Angular offset for the bar positions.
     */
    public val offset: TraceValues by axis

    /**
     * Angular unit for theta coordinates.
     */
    public var thetaunit: ThetaUnit by enum(ThetaUnit.degrees)

    /**
     * Identifier of the polar subplot.
     */
    public var subplot: String? by string()

    public companion object : Factory<BarPolar> {
        override fun build(): BarPolar = BarPolar()
    }
}

/**
 * Adds a [BarPolar] trace to the plot.
 */
public inline fun Plot.barpolar(block: BarPolar.() -> Unit): BarPolar {
    val trace = BarPolar().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [BarPolar] trace to the plot (camelCase alias).
 */
public inline fun Plot.barPolar(block: BarPolar.() -> Unit): BarPolar = barpolar(block)

/**
 * Radial axis configuration in a [PolarLayout].
 */
public class PolarRadialAxis : Axis() {
    public companion object : SchemeSpec<PolarRadialAxis>(::PolarRadialAxis)
}

/**
 * Angular (theta) axis configuration in a [PolarLayout].
 */
public class PolarAngularAxis : Axis() {
    /**
     * Angular direction ([PieDirection.counterclockwise] or [PieDirection.clockwise]).
     */
    public var direction: PieDirection by enum(PieDirection.counterclockwise)

    /**
     * Start rotation angle of the polar plot (in degrees).
     */
    public var rotation: Number by numberInRange(-360.0..360.0)

    /**
     * Defines the angular period for repeating angular coordinates.
     */
    public var period: Number? by number()

    /**
     * Angular unit for tick marks and coordinates.
     */
    public var thetaunit: ThetaUnit by enum(ThetaUnit.degrees)

    public companion object : SchemeSpec<PolarAngularAxis>(::PolarAngularAxis)
}

/**
 * Polar coordinate subplot layout configuration.
 */
public class PolarLayout : Scheme() {
    /**
     * Bounding box domain for the polar plot.
     */
    public var domain: Domain by scheme(Domain)

    /**
     * Angular sector [start, end] spanned by the polar plot (in degrees).
     */
    public var sector: List<Number> by numberList()

    /**
     * Radial axis configuration.
     */
    public var radialaxis: PolarRadialAxis by scheme(PolarRadialAxis)

    /**
     * Angular axis configuration.
     */
    public var angularaxis: PolarAngularAxis by scheme(PolarAngularAxis)

    /**
     * Background color of the polar circle/sector.
     */
    public val bgcolor: Color by color()

    /**
     * Inner donut hole size (0 to 1 relative to radius).
     */
    public var hole: Number by numberInRange(0.0..1.0)

    /**
     * Configures the polar bounding box domain.
     */
    public fun domain(block: Domain.() -> Unit) {
        domain = Domain(block)
    }

    /**
     * Configures the radial axis.
     */
    public fun radialaxis(block: PolarRadialAxis.() -> Unit) {
        radialaxis = PolarRadialAxis().apply(block)
    }

    /**
     * Configures the angular axis.
     */
    public fun angularaxis(block: PolarAngularAxis.() -> Unit) {
        angularaxis = PolarAngularAxis().apply(block)
    }

    public companion object : SchemeSpec<PolarLayout>(::PolarLayout)
}

/**
 * Accesses or configures the primary polar subplot layout.
 */
public var Layout.polar: PolarLayout
    get() = PolarLayout.write(meta.getOrCreate("polar"))
    set(value) {
        meta["polar"] = value.meta
    }

/**
 * Configures a polar subplot layout by index ([index] 1 for primary 'polar', 2+ for 'polar2', etc.).
 */
public fun Layout.polar(index: Int = 1, block: PolarLayout.() -> Unit) {
    val key = if (index <= 1) "polar" else "polar$index"
    val polarSpec = PolarLayout.write(meta.getOrCreate(key))
    polarSpec.apply(block)
}
