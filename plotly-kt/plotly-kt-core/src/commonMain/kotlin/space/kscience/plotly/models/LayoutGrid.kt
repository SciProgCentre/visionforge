@file:Suppress("EnumEntryName")

package space.kscience.plotly.models

// LLM generated code: Layout grid configuration model with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.intGreaterThan
import space.kscience.plotly.numberInRange
import kotlin.js.JsName

/**
 * Row ordering for subplots in a grid layout.
 */
public enum class GridRowOrder {
    @JsName("topToBottom")
    `top to bottom`,

    @JsName("bottomToTop")
    `bottom to top`
}

/**
 * Grid pattern determining axis coupling between subplots.
 * [independent] assigns separate x and y axes for each subplot cell.
 * [coupled] shares x axes across columns and y axes across rows.
 */
public enum class GridPattern {
    independent,
    coupled
}

/**
 * Subplot grid configuration in [Layout].
 */
public class LayoutGrid : Scheme() {
    /**
     * The number of rows in the subplot grid.
     */
    public var rows: Int by intGreaterThan(0)

    /**
     * The number of columns in the subplot grid.
     */
    public var columns: Int by intGreaterThan(0)

    /**
     * Controls whether grid subplots are numbered top-to-bottom or bottom-to-top.
     */
    public var roworder: GridRowOrder by enum(GridRowOrder.`top to bottom`)

    /**
     * Controls whether subplots have independent or coupled axes.
     */
    public var pattern: GridPattern by enum(GridPattern.independent)

    /**
     * Horizontal gap between subplot cells (0 to 1 relative to plot area).
     */
    public var xgap: Number by numberInRange(0.0..1.0)

    /**
     * Vertical gap between subplot cells (0 to 1 relative to plot area).
     */
    public var ygap: Number by numberInRange(0.0..1.0)

    /**
     * Bounding box domain for the entire grid.
     */
    public var domain: Domain by scheme(Domain)

    /**
     * Configures the grid domain.
     */
    public fun domain(block: Domain.() -> Unit) {
        domain = Domain(block)
    }

    public companion object : SchemeSpec<LayoutGrid>(::LayoutGrid)
}

/**
 * Accesses or configures the subplot grid layout scheme.
 */
public var Layout.grid: LayoutGrid
    get() = LayoutGrid.write(meta.getOrCreate("grid"))
    set(value) {
        meta["grid"] = value.meta
    }

/**
 * Configures the subplot grid in [Layout].
 */
public fun Layout.grid(block: LayoutGrid.() -> Unit) {
    grid.apply(block)
}
