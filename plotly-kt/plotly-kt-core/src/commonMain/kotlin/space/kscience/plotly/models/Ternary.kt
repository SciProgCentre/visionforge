package space.kscience.plotly.models.ternary

// LLM generated code: Ternary chart models with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.models.*

/**
 * ScatterTernary trace for three-component compositional / phase diagram scatter and line charts.
 */
public class ScatterTernary : Trace() {
    init {
        type = TraceType.scatterternary
    }

    /**
     * Proportions or values for component A (top vertex).
     */
    public val a: TraceValues by axis

    /**
     * Proportions or values for component B (bottom-left vertex).
     */
    public val b: TraceValues by axis

    /**
     * Proportions or values for component C (bottom-right vertex).
     */
    public val c: TraceValues by axis

    /**
     * Total sum of the three components (defaults to 1.0 or 100).
     */
    public var sum: Number? by number()

    /**
     * Drawing mode for the ternary scatter points ([ScatterMode.lines], [ScatterMode.markers], etc.).
     */
    public var mode: ScatterMode by enum(ScatterMode.lines)

    /**
     * Area fill type under the ternary trace ([FillType.toself], [FillType.tonext], etc.).
     */
    public var fill: FillType by enum(FillType.none)

    /**
     * Identifier of the ternary subplot (e.g. "ternary", "ternary2").
     */
    public var subplot: String? by string()

    public companion object : Factory<ScatterTernary> {
        override fun build(): ScatterTernary = ScatterTernary()
    }
}

/**
 * Adds a [ScatterTernary] trace to the plot.
 */
public inline fun Plot.scatterternary(block: ScatterTernary.() -> Unit): ScatterTernary {
    val trace = ScatterTernary().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ScatterTernary] trace to the plot (camelCase alias).
 */
public inline fun Plot.scatterTernary(block: ScatterTernary.() -> Unit): ScatterTernary = scatterternary(block)

/**
 * Axis configuration for ternary chart vertices (A, B, or C).
 */
public class TernaryAxis : Axis() {
    /**
     * Minimum value constraint for this component.
     */
    public var min: Number? by number()

    /**
     * Layer placement for grid lines ('above traces' or 'below traces').
     */
    public var layer: String? by string()

    public companion object : SchemeSpec<TernaryAxis>(::TernaryAxis)
}

/**
 * Ternary coordinate subplot layout configuration.
 */
public class TernaryLayout : Scheme() {
    /**
     * Bounding box domain for the ternary plot.
     */
    public var domain: Domain by scheme(Domain)

    /**
     * Axis definition for component A (top vertex).
     */
    public var aaxis: TernaryAxis by scheme(TernaryAxis)

    /**
     * Axis definition for component B (bottom-left vertex).
     */
    public var baxis: TernaryAxis by scheme(TernaryAxis)

    /**
     * Axis definition for component C (bottom-right vertex).
     */
    public var caxis: TernaryAxis by scheme(TernaryAxis)

    /**
     * Component normalization sum (e.g., 100 for percentage plots or 1 for fractional plots).
     */
    public var sum: Number? by number()

    /**
     * Background color of the ternary triangle area.
     */
    public val bgcolor: Color by color()

    /**
     * Configures the ternary bounding box domain.
     */
    public fun domain(block: Domain.() -> Unit) {
        domain = Domain(block)
    }

    /**
     * Configures the A-axis.
     */
    public fun aaxis(block: TernaryAxis.() -> Unit) {
        aaxis = TernaryAxis().apply(block)
    }

    /**
     * Configures the B-axis.
     */
    public fun baxis(block: TernaryAxis.() -> Unit) {
        baxis = TernaryAxis().apply(block)
    }

    /**
     * Configures the C-axis.
     */
    public fun caxis(block: TernaryAxis.() -> Unit) {
        caxis = TernaryAxis().apply(block)
    }

    public companion object : SchemeSpec<TernaryLayout>(::TernaryLayout)
}

/**
 * Accesses or configures the primary ternary subplot layout.
 */
public var Layout.ternary: TernaryLayout
    get() = TernaryLayout.write(meta.getOrCreate("ternary"))
    set(value) {
        meta["ternary"] = value.meta
    }

/**
 * Configures a ternary subplot layout by index ([index] 1 for primary 'ternary', 2+ for 'ternary2', etc.).
 */
public fun Layout.ternary(index: Int = 1, block: TernaryLayout.() -> Unit) {
    val key = if (index <= 1) "ternary" else "ternary$index"
    val ternarySpec = TernaryLayout.write(meta.getOrCreate(key))
    ternarySpec.apply(block)
}
