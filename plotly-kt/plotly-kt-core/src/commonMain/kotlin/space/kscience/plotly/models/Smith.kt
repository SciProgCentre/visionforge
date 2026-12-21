package space.kscience.plotly.models.smith

// LLM generated code: Smith chart models with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.dataforge.names.Name
import space.kscience.plotly.Plot
import space.kscience.plotly.models.*

/**
 * ScatterSmith trace for RF / microwave impedance, admittance, and reflection coefficient charts.
 */
public class ScatterSmith : Trace() {
    init {
        type = TraceType.scattersmith
    }

    /**
     * Real component values (normalized resistance or conductance).
     */
    public val real: TraceValues by axis

    /**
     * Imaginary component values (normalized reactance or susceptance).
     */
    public val imag: TraceValues by axis

    /**
     * Drawing mode for the scatter points ([ScatterMode.lines], [ScatterMode.markers], etc.).
     */
    public var mode: ScatterMode by enum(ScatterMode.lines)

    /**
     * Identifier of the smith subplot (e.g. "smith", "smith2").
     */
    public var subplot: String? by string()

    public companion object : Factory<ScatterSmith> {
        override fun build(): ScatterSmith = ScatterSmith()
    }
}

/**
 * Adds a [ScatterSmith] trace to the plot.
 */
public inline fun Plot.scattersmith(block: ScatterSmith.() -> Unit): ScatterSmith {
    val trace = ScatterSmith().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ScatterSmith] trace to the plot (camelCase alias).
 */
public inline fun Plot.scatterSmith(block: ScatterSmith.() -> Unit): ScatterSmith = scattersmith(block)

/**
 * Real or imaginary axis configuration in a [SmithLayout].
 */
public class SmithAxis : Axis() {
    public companion object : SchemeSpec<SmithAxis>(::SmithAxis)
}

/**
 * Smith chart coordinate subplot layout configuration.
 */
public class SmithLayout : Scheme() {
    /**
     * Bounding box domain for the Smith chart.
     */
    public var domain: Domain by scheme(Domain)

    /**
     * Axis definition for real components (circles of constant resistance).
     */
    public var realaxis: SmithAxis by scheme(SmithAxis)

    /**
     * Axis definition for imaginary components (arcs of constant reactance).
     */
    public var imaginaryaxis: SmithAxis by scheme(SmithAxis)

    /**
     * Background color of the Smith chart.
     */
    public val bgcolor: Color by color()

    /**
     * Configures the Smith chart domain.
     */
    public fun domain(block: Domain.() -> Unit) {
        domain = Domain(block)
    }

    /**
     * Configures the real axis.
     */
    public fun realaxis(block: SmithAxis.() -> Unit) {
        realaxis = SmithAxis().apply(block)
    }

    /**
     * Configures the imaginary axis.
     */
    public fun imaginaryaxis(block: SmithAxis.() -> Unit) {
        imaginaryaxis = SmithAxis().apply(block)
    }

    public companion object : SchemeSpec<SmithLayout>(::SmithLayout)
}

/**
 * Accesses or configures the primary Smith chart subplot layout.
 */
public var Layout.smith: SmithLayout
    get() = SmithLayout.write(meta.getOrCreate(Name.of("smith")))
    set(value) {
        meta[Name.of("smith")] = value.meta
    }

/**
 * Configures a Smith chart subplot layout by index ([index] 1 for primary 'smith', 2+ for 'smith2', etc.).
 */
public fun Layout.smith(index: Int = 1, block: SmithLayout.() -> Unit) {
    val key = if (index <= 1) "smith" else "smith$index"
    val smithSpec = SmithLayout.write(meta.getOrCreate(Name.of(key)))
    smithSpec.apply(block)
}
