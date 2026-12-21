package space.kscience.plotly.models

// LLM generated code: Sankey diagram model with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.listOfValues
import space.kscience.plotly.numberGreaterThan

/**
 * Node arrangement algorithm for Sankey diagrams.
 */
public enum class SankeyArrangement {
    /** Snaps nodes to levels while optimizing link layout. */
    snap,
    /** Arranges nodes strictly along perpendicular grid lines. */
    perpendicular,
    /** Allows freeform node positioning. */
    freeform,
    /** Uses fixed node coordinates defined in x/y arrays. */
    fixed
}

/**
 * Node configuration of a [Sankey] diagram.
 */
public class SankeyNode : Scheme() {
    /**
     * Display labels for each node.
     */
    public var label: List<Value> by listOfValues()

    /**
     * Color of the nodes (single color or list of colors).
     */
    public val color: Color by color()

    /**
     * Vertical padding between nodes in the same column (in pixels).
     */
    public var pad: Number by numberGreaterThan(0)

    /**
     * Thickness of each node rectangle (in pixels).
     */
    public var thickness: Number by numberGreaterThan(0)

    /**
     * Border line of the node rectangles.
     */
    public var line: LayoutLine by scheme(LayoutLine)

    /**
     * Normalized horizontal positions of the nodes (0 to 1).
     */
    public var x: List<Number> by numberList()

    /**
     * Normalized vertical positions of the nodes (0 to 1).
     */
    public var y: List<Number> by numberList()

    /**
     * Determines which hover information is displayed.
     */
    public var hoverinfo: String? by string()

    /**
     * Configures the node border line.
     */
    public fun line(block: LayoutLine.() -> Unit) {
        line = LayoutLine(block)
    }

    /**
     * Sets node labels from an iterable of values.
     */
    public fun label(array: Iterable<Any>) {
        label = array.map { Value.of(it) }
    }

    /**
     * Sets node labels from a vararg array of strings.
     */
    public fun label(vararg labels: String) {
        label = labels.map { it.asValue() }
    }

    public companion object : SchemeSpec<SankeyNode>(::SankeyNode)
}

/**
 * Link (flow connection) configuration of a [Sankey] diagram.
 */
public class SankeyLink : Scheme() {
    /**
     * Zero-based index list of source nodes for each link.
     */
    public var source: List<Number> by numberList()

    /**
     * Zero-based index list of target nodes for each link.
     */
    public var target: List<Number> by numberList()

    /**
     * Quantitative flow volume for each link.
     */
    public var value: List<Number> by numberList()

    /**
     * Display labels for each link flow.
     */
    public var label: List<Value> by listOfValues()

    /**
     * Color of the link flows (single color or list of colors with opacity).
     */
    public val color: Color by color()

    /**
     * Border line of the links.
     */
    public var line: LayoutLine by scheme(LayoutLine)

    /**
     * Determines which hover information is displayed for links.
     */
    public var hoverinfo: String? by string()

    /**
     * Sets the length of the link arrowheads (in pixels).
     */
    public var arrowlen: Number? by number()

    /**
     * Configures the link border line.
     */
    public fun line(block: LayoutLine.() -> Unit) {
        line = LayoutLine(block)
    }

    /**
     * Sets link source node indices.
     */
    public fun source(vararg indices: Number) {
        source = indices.toList()
    }

    /**
     * Sets link target node indices.
     */
    public fun target(vararg indices: Number) {
        target = indices.toList()
    }

    /**
     * Sets link flow values.
     */
    public fun value(vararg values: Number) {
        value = values.toList()
    }

    public companion object : SchemeSpec<SankeyLink>(::SankeyLink)
}

/**
 * Sankey trace for visualizing flow volumes, transitions, and networks between nodes.
 */
public class Sankey : Trace() {
    init {
        type = TraceType.sankey
        orientation = Orientation.h
    }

    /**
     * Nodes definition and styling.
     */
    public var node: SankeyNode by scheme(SankeyNode)

    /**
     * Links (flows) connecting source and target nodes.
     */
    public var link: SankeyLink by scheme(SankeyLink)

    /**
     * Number formatting string for link values.
     */
    public var valueformat: String? by string()

    /**
     * Suffix unit string displayed after link values.
     */
    public var valuesuffix: String? by string()

    /**
     * Controls how nodes are positioned and arranged.
     */
    public var arrangement: SankeyArrangement by enum(SankeyArrangement.snap)

    /**
     * Configures nodes of the Sankey diagram.
     */
    public fun node(block: SankeyNode.() -> Unit) {
        node = SankeyNode(block)
    }

    /**
     * Configures links (flow connections) of the Sankey diagram.
     */
    public fun link(block: SankeyLink.() -> Unit) {
        link = SankeyLink(block)
    }

    public companion object : Factory<Sankey> {
        override fun build(): Sankey = Sankey()
    }
}

/**
 * Adds a [Sankey] diagram trace to the plot.
 */
public inline fun Plot.sankey(block: Sankey.() -> Unit): Sankey {
    val trace = Sankey().apply(block)
    traces(trace)
    return trace
}
