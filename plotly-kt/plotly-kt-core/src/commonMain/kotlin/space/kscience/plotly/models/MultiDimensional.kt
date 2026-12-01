package space.kscience.plotly.models

// LLM generated code: Multi-dimensional exploratory data analysis models (ParCoords, ParCats, Splom) with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.dataforge.names.Name
import space.kscience.plotly.Plot
import space.kscience.plotly.appendAndAttach
import space.kscience.plotly.listOfValues

import kotlin.jvm.JvmName

/**
 * Dimension (vertical axis) configuration in a parallel coordinates [ParCoords] plot.
 */
public class ParCoordsDimension : Scheme() {
    /**
     * Display label for this dimension axis.
     */
    public var label: String? by string()

    /**
     * Data values corresponding to each row/point along this dimension.
     */
    public var values: List<Value> by listOfValues()

    /**
     * Value range `[min, max]` displayed along this axis.
     */
    public var range: List<Number> by numberList()

    /**
     * Selected constraint interval `[min, max]` for interactive filtering.
     */
    public var constraintrange: List<Number> by numberList()

    /**
     * Allows multiple selection intervals on this axis.
     */
    public var multiselect: Boolean? by boolean()

    /**
     * Controls visibility of this dimension axis.
     */
    public var visible: Boolean? by boolean()

    /**
     * Sets dimension values from an iterable.
     */
    public fun values(array: Iterable<Any>) {
        values = array.map { Value.of(it) }
    }

    /**
     * Sets dimension values from a vararg array of numbers.
     */
    public fun values(vararg values: Number) {
        this.values = values.map { it.asValue() }
    }

    /**
     * Sets the visible range `[from, to]` for this axis.
     */
    public fun range(from: Number, to: Number) {
        range = listOf(from, to)
    }

    public companion object : SchemeSpec<ParCoordsDimension>(::ParCoordsDimension)
}

/**
 * Color and line styling configuration for lines in a [ParCoords] plot.
 */
public class ParCoordsLine : Scheme() {
    /**
     * Color of the parallel coordinate lines.
     */
    public val color: Color by color()

    /**
     * Color scale definition for continuous dimension coloring.
     */
    public var colorscale: Value? by value()

    /**
     * Lower bound for continuous color mapping.
     */
    public var cmin: Number? by number()

    /**
     * Upper bound for continuous color mapping.
     */
    public var cmax: Number? by number()

    /**
     * Controls whether the color bar legend is shown.
     */
    public var showscale: Boolean? by boolean()

    /**
     * Color bar legend configuration.
     */
    public var colorbar: ColorBar by scheme(ColorBar)

    /**
     * Configures the color bar.
     */
    public fun colorbar(block: ColorBar.() -> Unit) {
        colorbar = ColorBar(block)
    }

    public companion object : SchemeSpec<ParCoordsLine>(::ParCoordsLine)
}

/**
 * Parallel coordinates trace for high-dimensional continuous data exploration and multi-axis filtering.
 */
public class ParCoords : Trace() {
    init {
        type = TraceType.parcoords
    }

    /**
     * Adds and configures a dimension (vertical axis) for this parallel coordinates plot.
     */
    public fun dimension(block: ParCoordsDimension.() -> Unit) {
        properties.appendAndAttach("dimensions", ParCoordsDimension(block).meta)
    }

    /**
     * Configures continuous line coloring and color bar for parallel coordinate paths.
     */
    @JvmName("parcoordsLine")
    public fun line(block: ParCoordsLine.() -> Unit) {
        ParCoordsLine.write(properties.getOrCreate(Name.of("line"))).apply(block)
    }

    public companion object : Factory<ParCoords> {
        override fun build(): ParCoords = ParCoords()
    }
}

/**
 * Adds a [ParCoords] (Parallel Coordinates) trace to the plot.
 */
public inline fun Plot.parcoords(block: ParCoords.() -> Unit): ParCoords {
    val trace = ParCoords().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ParCoords] (Parallel Coordinates) trace to the plot (camelCase alias).
 */
public inline fun Plot.parCoords(block: ParCoords.() -> Unit): ParCoords = parcoords(block)

/**
 * Categorical dimension configuration in a parallel categories [ParCats] plot.
 */
public class ParCatsDimension : Scheme() {
    /**
     * Display label for this categorical dimension.
     */
    public var label: String? by string()

    /**
     * Category values for each data record.
     */
    public var values: List<Value> by listOfValues()

    /**
     * Ordering of categories on this axis ('trace', 'category ascending', 'category descending', 'array').
     */
    public var categoryorder: String? by string()

    /**
     * Explicit ordering array when [categoryorder] is 'array'.
     */
    public var categoryarray: List<Value> by listOfValues()

    /**
     * Sets categorical values from an iterable.
     */
    public fun values(array: Iterable<Any>) {
        values = array.map { Value.of(it) }
    }

    /**
     * Sets categorical values from a vararg array.
     */
    public fun values(vararg values: Any) {
        this.values = values.map { Value.of(it) }
    }

    public companion object : SchemeSpec<ParCatsDimension>(::ParCatsDimension)
}

/**
 * Parallel categories diagram trace for multi-dimensional categorical data flow and transition analysis.
 */
public class ParCats : Trace() {
    init {
        type = TraceType.parcats
    }

    /**
     * Controls whether ribbon paths are bundled together by color.
     */
    public var bundlecolors: Boolean? by boolean()

    /**
     * Ribbon arrangement algorithm ('perpendicular' or 'freeform').
     */
    public var arrangement: String? by string()

    /**
     * Adds and configures a categorical dimension axis.
     */
    public fun dimension(block: ParCatsDimension.() -> Unit) {
        properties.appendAndAttach("dimensions", ParCatsDimension(block).meta)
    }

    public companion object : Factory<ParCats> {
        override fun build(): ParCats = ParCats()
    }
}

/**
 * Adds a [ParCats] (Parallel Categories) trace to the plot.
 */
public inline fun Plot.parcats(block: ParCats.() -> Unit): ParCats {
    val trace = ParCats().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [ParCats] (Parallel Categories) trace to the plot (camelCase alias).
 */
public inline fun Plot.parCats(block: ParCats.() -> Unit): ParCats = parcats(block)

/**
 * Dimension column/variable configuration in a scatter plot matrix [Splom].
 */
public class SplomDimension : Scheme() {
    /**
     * Display label for this scatter plot matrix variable.
     */
    public var label: String? by string()

    /**
     * Data values corresponding to this variable across all samples.
     */
    public var values: List<Value> by listOfValues()

    /**
     * Axis binding specifier (e.g., 'x', 'y').
     */
    public var axis: String? by string()

    /**
     * Sets dimension values from an iterable.
     */
    public fun values(array: Iterable<Any>) {
        values = array.map { Value.of(it) }
    }

    /**
     * Sets dimension values from a vararg array of numbers.
     */
    public fun values(vararg values: Number) {
        this.values = values.map { it.asValue() }
    }

    public companion object : SchemeSpec<SplomDimension>(::SplomDimension)
}

/**
 * Diagonal cells configuration in a scatter plot matrix [Splom].
 */
public class SplomDiagonal : Scheme() {
    /**
     * Controls visibility of the diagonal scatter subplots.
     */
    public var visible: Boolean? by boolean()

    public companion object : SchemeSpec<SplomDiagonal>(::SplomDiagonal)
}

/**
 * Scatter Plot Matrix (SPLOM) trace for pairwise exploration of multi-dimensional continuous datasets.
 */
public class Splom : Trace() {
    init {
        type = TraceType.splom
    }

    /**
     * Diagonal subplot cells configuration.
     */
    public var diagonal: SplomDiagonal by scheme(SplomDiagonal)

    /**
     * Controls visibility of the upper triangle of pairwise subplots.
     */
    public var showupperhalf: Boolean? by boolean()

    /**
     * Controls visibility of the lower triangle of pairwise subplots.
     */
    public var showlowerhalf: Boolean? by boolean()

    /**
     * Adds and configures a variable dimension in the scatter plot matrix.
     */
    public fun dimension(block: SplomDimension.() -> Unit) {
        properties.appendAndAttach("dimensions", SplomDimension(block).meta)
    }

    /**
     * Configures the diagonal subplot cells.
     */
    public fun diagonal(block: SplomDiagonal.() -> Unit) {
        diagonal = SplomDiagonal(block)
    }

    public companion object : Factory<Splom> {
        override fun build(): Splom = Splom()
    }
}

/**
 * Adds a [Splom] (Scatter Plot Matrix) trace to the plot.
 */
public inline fun Plot.splom(block: Splom.() -> Unit): Splom {
    val trace = Splom().apply(block)
    traces(trace)
    return trace
}
