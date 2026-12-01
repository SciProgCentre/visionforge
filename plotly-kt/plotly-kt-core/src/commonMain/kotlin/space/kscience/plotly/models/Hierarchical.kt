package space.kscience.plotly.models

// LLM generated code: Hierarchical trace models (Treemap, Sunburst, Icicle) with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.listOfValues
import space.kscience.plotly.numberGreaterThan
import space.kscience.plotly.numberInRange

/**
 * Determines how the values in [parents] are calculated.
 * [total] means the value of each node is the total sum of its children,
 * [remainder] means the value of each node represents only the remainder value not covered by its children.
 */
public enum class BranchValues {
    total,
    remainder
}

/**
 * Orientation of the text inside sector slices or rectangles.
 */
public enum class InsideTextOrientation {
    horizontal,
    radial,
    tangential,
    auto
}

/**
 * Treemap tiling and sub-rectangle layout configuration.
 */
public class TreemapTiling : Scheme() {
    /**
     * Determines the tiling algorithm used to pack the rectangles ('squarify', 'slice', 'dice', 'slice-dice', 'binary').
     */
    public var packing: String? by string()

    /**
     * Sets the squarify ratio for the squarify packing algorithm.
     */
    public var squarifyratio: Number? by number()

    /**
     * Sets the inner padding between treemap rectangles (in pixels).
     */
    public var pad: Number by numberGreaterThan(0)

    /**
     * Determines if the tiling should flip horizontally or vertically ('x', 'y', 'xy').
     */
    public var flip: String? by string()

    public companion object : SchemeSpec<TreemapTiling>(::TreemapTiling)
}

/**
 * Treemap path bar displaying the current hierarchical path for drilldown navigation.
 */
public class TreemapPathbar : Scheme() {
    /**
     * Determines if the path bar is visible.
     */
    public var visible: Boolean? by boolean()

    /**
     * Sets the thickness of the path bar (in pixels).
     */
    public var thickness: Number by numberGreaterThan(0)

    public companion object : SchemeSpec<TreemapPathbar>(::TreemapPathbar)
}

/**
 * Treemap trace for hierarchical data visualization using nested rectangles.
 */
public class Treemap : Trace() {
    init {
        type = TraceType.treemap
    }

    /**
     * The parent node IDs corresponding to each data entry. An empty string denotes root nodes.
     */
    public var parents: List<Value> by listOfValues()

    /**
     * Determines how node values are accumulated across hierarchy branches.
     */
    public var branchvalues: BranchValues by enum(BranchValues.remainder)

    /**
     * Sets the maximum depth of visible levels (layers) in the treemap.
     */
    public var maxdepth: Number? by number()

    /**
     * Determines which information is displayed on each rectangle ('label', 'text', 'value', 'percent root', etc.).
     */
    public var textinfo: TextInfo by enum(TextInfo.none)

    /**
     * Controls the orientation of the text inside the treemap tiles.
     */
    public var insidetextorientation: InsideTextOrientation by enum(InsideTextOrientation.auto)

    /**
     * Sub-rectangle tiling algorithm configuration.
     */
    public var tiling: TreemapTiling by scheme(TreemapTiling)

    /**
     * Path bar configuration for breadcrumb navigation.
     */
    public var pathbar: TreemapPathbar by scheme(TreemapPathbar)

    /**
     * Configures treemap tiling properties.
     */
    public fun tiling(block: TreemapTiling.() -> Unit) {
        tiling = TreemapTiling(block)
    }

    /**
     * Configures the drilldown path bar.
     */
    public fun pathbar(block: TreemapPathbar.() -> Unit) {
        pathbar = TreemapPathbar(block)
    }

    /**
     * Sets parent IDs from an iterable of values.
     */
    public fun parents(array: Iterable<Any>) {
        parents = array.map { Value.of(it) }
    }

    /**
     * Sets parent IDs from a vararg array of strings.
     */
    public fun parents(vararg parents: String) {
        this.parents = parents.map { it.asValue() }
    }

    public companion object : Factory<Treemap> {
        override fun build(): Treemap = Treemap()
    }
}

/**
 * Adds a [Treemap] trace to the plot.
 */
public inline fun Plot.treemap(block: Treemap.() -> Unit): Treemap {
    val trace = Treemap().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [Treemap] trace to the plot (camelCase alias).
 */
public inline fun Plot.treeMap(block: Treemap.() -> Unit): Treemap = treemap(block)

/**
 * Sunburst leaf nodes appearance configuration.
 */
public class SunburstLeaf : Scheme() {
    /**
     * Sets the opacity of leaf nodes (outermost rings).
     */
    public var opacity: Number by numberInRange(0.0..1.0)

    public companion object : SchemeSpec<SunburstLeaf>(::SunburstLeaf)
}

/**
 * Sunburst trace for radial hierarchical data visualization.
 */
public class Sunburst : Trace() {
    init {
        type = TraceType.sunburst
    }

    /**
     * The parent node IDs corresponding to each data entry.
     */
    public var parents: List<Value> by listOfValues()

    /**
     * Determines how node values are aggregated across branches.
     */
    public var branchvalues: BranchValues by enum(BranchValues.remainder)

    /**
     * Sets the maximum number of visible concentric levels.
     */
    public var maxdepth: Number? by number()

    /**
     * Determines which information is displayed on each sector.
     */
    public var textinfo: TextInfo by enum(TextInfo.none)

    /**
     * Controls the orientation of the text inside the sunburst sectors.
     */
    public var insidetextorientation: InsideTextOrientation by enum(InsideTextOrientation.auto)

    /**
     * Customizes leaf sectors appearance.
     */
    public var leaf: SunburstLeaf by scheme(SunburstLeaf)

    /**
     * Configures leaf sectors appearance.
     */
    public fun leaf(block: SunburstLeaf.() -> Unit) {
        leaf = SunburstLeaf(block)
    }

    /**
     * Sets parent IDs from an iterable.
     */
    public fun parents(array: Iterable<Any>) {
        parents = array.map { Value.of(it) }
    }

    /**
     * Sets parent IDs from a vararg array of strings.
     */
    public fun parents(vararg parents: String) {
        this.parents = parents.map { it.asValue() }
    }

    public companion object : Factory<Sunburst> {
        override fun build(): Sunburst = Sunburst()
    }
}

/**
 * Adds a [Sunburst] trace to the plot.
 */
public inline fun Plot.sunburst(block: Sunburst.() -> Unit): Sunburst {
    val trace = Sunburst().apply(block)
    traces(trace)
    return trace
}

/**
 * Adds a [Sunburst] trace to the plot (camelCase alias).
 */
public inline fun Plot.sunBurst(block: Sunburst.() -> Unit): Sunburst = sunburst(block)

/**
 * Icicle chart tiling configuration.
 */
public class IcicleTiling : Scheme() {
    /**
     * Sets the orientation of the icicle hierarchy branches ([Orientation.v] for vertical, [Orientation.h] for horizontal).
     */
    public var orientation: Orientation by enum(Orientation.v)

    /**
     * Determines if the tiling direction is flipped ('x', 'y', 'xy').
     */
    public var flip: String? by string()

    /**
     * Sets the padding between icicle rectangles (in pixels).
     */
    public var pad: Number by numberGreaterThan(0)

    public companion object : SchemeSpec<IcicleTiling>(::IcicleTiling)
}

/**
 * Icicle trace for partitioned hierarchical tree visualization.
 */
public class Icicle : Trace() {
    init {
        type = TraceType.icicle
    }

    /**
     * The parent node IDs corresponding to each data entry.
     */
    public var parents: List<Value> by listOfValues()

    /**
     * Determines how node values are aggregated across branches.
     */
    public var branchvalues: BranchValues by enum(BranchValues.remainder)

    /**
     * Sets the maximum number of visible hierarchy levels.
     */
    public var maxdepth: Number? by number()

    /**
     * Determines which information is displayed on each icicle partition rectangle.
     */
    public var textinfo: TextInfo by enum(TextInfo.none)

    /**
     * Configures icicle partition orientation, padding, and layout.
     */
    public var tiling: IcicleTiling by scheme(IcicleTiling)

    /**
     * Configures icicle tiling parameters.
     */
    public fun tiling(block: IcicleTiling.() -> Unit) {
        tiling = IcicleTiling(block)
    }

    /**
     * Sets parent IDs from an iterable.
     */
    public fun parents(array: Iterable<Any>) {
        parents = array.map { Value.of(it) }
    }

    /**
     * Sets parent IDs from a vararg array of strings.
     */
    public fun parents(vararg parents: String) {
        this.parents = parents.map { it.asValue() }
    }

    public companion object : Factory<Icicle> {
        override fun build(): Icicle = Icicle()
    }
}

/**
 * Adds an [Icicle] trace to the plot.
 */
public inline fun Plot.icicle(block: Icicle.() -> Unit): Icicle {
    val trace = Icicle().apply(block)
    traces(trace)
    return trace
}
