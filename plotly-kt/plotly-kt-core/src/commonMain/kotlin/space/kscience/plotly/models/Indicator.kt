@file:Suppress("EnumEntryName")

package space.kscience.plotly.models

// LLM generated code: Indicator trace model with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.Plot
import space.kscience.plotly.appendAndAttach
import space.kscience.plotly.numberGreaterThan
import space.kscience.plotly.numberInRange
import kotlin.js.JsName

/**
 * Determines which visual components of the indicator are displayed.
 */
public enum class IndicatorMode {
    /** Only display the numeric KPI value. */
    number,
    /** Only display the delta/difference compared to a reference value. */
    delta,
    /** Only display the gauge / bullet chart. */
    gauge,

    @JsName("numberDelta")
    `number+delta`,

    @JsName("numberGauge")
    `number+gauge`,

    @JsName("deltaGauge")
    `delta+gauge`,

    @JsName("numberDeltaGauge")
    `number+delta+gauge`
}

/**
 * Horizontal alignment of the indicator text elements.
 */
public enum class IndicatorAlign {
    left,
    center,
    right
}

/**
 * Configuration of the numeric value display inside an [Indicator].
 */
public class IndicatorNumber : Scheme() {
    /**
     * Sets the number formatting string using d3-format syntax (e.g. "$,.2f").
     */
    public var valueformat: String? by string()

    /**
     * Sets a prefix string displayed before the number.
     */
    public var prefix: String? by string()

    /**
     * Sets a suffix string displayed after the number.
     */
    public var suffix: String? by string()

    /**
     * Sets the font configuration for the number.
     */
    public var font: Font by scheme(Font)

    /**
     * Configures the number font.
     */
    public fun font(block: Font.() -> Unit) {
        font = Font(block)
    }

    public companion object : SchemeSpec<IndicatorNumber>(::IndicatorNumber)
}

/**
 * Configuration of the delta / difference value display compared to a reference value.
 */
public class IndicatorDelta : Scheme() {
    /**
     * Sets the reference value against which the current indicator value is compared.
     */
    public var reference: Number? by number()

    /**
     * Sets the position of the delta relative to the number ('top', 'bottom', 'left', 'right').
     */
    public var position: String? by string()

    /**
     * Show delta as a percentage relative to the reference value instead of absolute difference.
     */
    public var relative: Boolean? by boolean()

    /**
     * Sets the formatting of the delta number using d3-format syntax.
     */
    public var valueformat: String? by string()

    /**
     * Visual line styling for increasing delta (positive changes).
     */
    public var increasing: LayoutLine by scheme(LayoutLine)

    /**
     * Visual line styling for decreasing delta (negative changes).
     */
    public var decreasing: LayoutLine by scheme(LayoutLine)

    /**
     * Sets font configuration for the delta text.
     */
    public var font: Font by scheme(Font)

    /**
     * Configures the delta font.
     */
    public fun font(block: Font.() -> Unit) {
        font = Font(block)
    }

    /**
     * Configures the increasing indicator delta styling.
     */
    public fun increasing(block: LayoutLine.() -> Unit) {
        increasing = LayoutLine(block)
    }

    /**
     * Configures the decreasing indicator delta styling.
     */
    public fun decreasing(block: LayoutLine.() -> Unit) {
        decreasing = LayoutLine(block)
    }

    public companion object : SchemeSpec<IndicatorDelta>(::IndicatorDelta)
}

/**
 * Step band inside an indicator gauge.
 */
public class IndicatorGaugeStep : Scheme() {
    /**
     * Numeric interval [min, max] covered by this step band.
     */
    public var range: List<Number> by numberList()

    /**
     * Background color of the step band.
     */
    public val color: Color by color()

    /**
     * Border line of the step band.
     */
    public var line: LayoutLine by scheme(LayoutLine)

    /**
     * Sets the range interval for this step band.
     */
    public fun range(from: Number, to: Number) {
        range = listOf(from, to)
    }

    /**
     * Configures border line of this step band.
     */
    public fun line(block: LayoutLine.() -> Unit) {
        line = LayoutLine(block)
    }

    public companion object : SchemeSpec<IndicatorGaugeStep>(::IndicatorGaugeStep)
}

/**
 * Threshold mark and line configuration for an indicator gauge.
 */
public class IndicatorGaugeThreshold : Scheme() {
    /**
     * Line styling for the threshold marker.
     */
    public var line: LayoutLine by scheme(LayoutLine)

    /**
     * Thickness of the threshold marker line (0 to 1 relative to gauge).
     */
    public var thickness: Number by numberInRange(0.0..1.0)

    /**
     * Value position where the threshold line is placed.
     */
    public var value: Number? by number()

    /**
     * Configures the threshold marker line.
     */
    public fun line(block: LayoutLine.() -> Unit) {
        line = LayoutLine(block)
    }

    public companion object : SchemeSpec<IndicatorGaugeThreshold>(::IndicatorGaugeThreshold)
}

/**
 * Gauge and bullet chart configuration for an indicator.
 */
public class IndicatorGauge : Scheme() {
    /**
     * Shape of the gauge: 'angular' (radial dial) or 'bullet' (linear bar).
     */
    public var shape: String by string("angular")

    /**
     * Axis definition for the gauge values and tick marks.
     */
    public var axis: Axis by scheme(Axis)

    /**
     * Bar styling representing the current value on the gauge.
     */
    public var bar: LayoutLine by scheme(LayoutLine)

    /**
     * Background color of the gauge arc / container.
     */
    public val bgcolor: Color by color()

    /**
     * Border color of the gauge.
     */
    public val bordercolor: Color by color()

    /**
     * Border width of the gauge (in pixels).
     */
    public var borderwidth: Number by numberGreaterThan(0)

    /**
     * Target / threshold line settings.
     */
    public var threshold: IndicatorGaugeThreshold by scheme(IndicatorGaugeThreshold)

    /**
     * Configures the gauge axis.
     */
    public fun axis(block: Axis.() -> Unit) {
        axis = Axis().apply(block)
    }

    /**
     * Configures the value bar.
     */
    public fun bar(block: LayoutLine.() -> Unit) {
        bar = LayoutLine(block)
    }

    /**
     * Adds a colored step interval to the gauge.
     */
    public fun step(block: IndicatorGaugeStep.() -> Unit) {
        meta.appendAndAttach("steps", IndicatorGaugeStep(block).meta)
    }

    /**
     * Configures the target threshold.
     */
    public fun threshold(block: IndicatorGaugeThreshold.() -> Unit) {
        threshold = IndicatorGaugeThreshold(block)
    }

    public companion object : SchemeSpec<IndicatorGauge>(::IndicatorGauge)
}

/**
 * Indicator trace for displaying KPI metrics, delta comparisons, and gauge / bullet visualizers.
 */
public class Indicator : Trace() {
    init {
        type = TraceType.indicator
    }

    /**
     * Display mode of the indicator (combining number, delta, and/or gauge).
     */
    public var mode: IndicatorMode by enum(IndicatorMode.number)

    /**
     * The primary numeric value displayed by the indicator.
     */
    public var value: Number? by number()

    /**
     * Text alignment within the indicator container.
     */
    public var align: IndicatorAlign by enum(IndicatorAlign.center)

    /**
     * Number formatting and typography configuration.
     */
    public var number: IndicatorNumber by scheme(IndicatorNumber)

    /**
     * Delta comparison settings against a reference value.
     */
    public var delta: IndicatorDelta by scheme(IndicatorDelta)

    /**
     * Gauge or bullet chart configuration.
     */
    public var gauge: IndicatorGauge by scheme(IndicatorGauge)

    /**
     * Title text and typography for the KPI indicator.
     */
    public var title: Title by scheme(Title)

    /**
     * Configures the number formatting.
     */
    public fun number(block: IndicatorNumber.() -> Unit) {
        number = IndicatorNumber(block)
    }

    /**
     * Configures the delta comparison.
     */
    public fun delta(block: IndicatorDelta.() -> Unit) {
        delta = IndicatorDelta(block)
    }

    /**
     * Configures the gauge dial or bullet bar.
     */
    public fun gauge(block: IndicatorGauge.() -> Unit) {
        gauge = IndicatorGauge(block)
    }

    /**
     * Configures the indicator title.
     */
    public fun title(block: Title.() -> Unit) {
        title = Title(block)
    }

    public companion object : Factory<Indicator> {
        override fun build(): Indicator = Indicator()
    }
}

/**
 * Adds an [Indicator] trace to the plot.
 */
public inline fun Plot.indicator(block: Indicator.() -> Unit): Indicator {
    val trace = Indicator().apply(block)
    traces(trace)
    return trace
}
