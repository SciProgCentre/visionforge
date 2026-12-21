@file:Suppress("EnumEntryName")

package space.kscience.plotly.models

// LLM generated code: Interactive UI controls, updatemenus, sliders, and templates with KDocs for Plotly 4

import space.kscience.dataforge.meta.*
import space.kscience.plotly.appendAndAttach
import space.kscience.plotly.intGreaterThan
import space.kscience.plotly.numberGreaterThan
import space.kscience.plotly.numberInRange

/**
 * Method executed when an update menu button or slider step is triggered.
 */
public enum class UpdateMenuMethod {
    restyle,
    relayout,
    animate,
    update,
    skip
}

/**
 * Type of update menu widget.
 */
public enum class UpdateMenuType {
    dropdown,
    buttons
}

/**
 * Expansion direction for menu buttons.
 */
public enum class UpdateMenuDirection {
    left,
    right,
    up,
    down
}

/**
 * Interactive button inside an [UpdateMenu].
 */
public class MenuButton : Scheme() {
    /**
     * Text label displayed on the button.
     */
    public var label: String? by string()

    /**
     * Plotly method executed on click ([UpdateMenuMethod.restyle], [UpdateMenuMethod.relayout], etc.).
     */
    public var method: UpdateMenuMethod by enum(UpdateMenuMethod.update)

    /**
     * Arguments passed to the Plotly method.
     */
    public var args: Value? by value()

    /**
     * Secondary arguments passed to the Plotly method when toggling back.
     */
    public var args2: Value? by value()

    /**
     * When true, executes the button action immediately on render.
     */
    public var execute: Boolean? by boolean()

    public companion object : SchemeSpec<MenuButton>(::MenuButton)
}

/**
 * Interactive dropdown menu or button group configured in [Layout].
 */
public class UpdateMenu : Scheme() {
    /**
     * Type of menu widget ([UpdateMenuType.dropdown] or [UpdateMenuType.buttons]).
     */
    public var type: UpdateMenuType by enum(UpdateMenuType.dropdown)

    /**
     * Menu expansion direction.
     */
    public var direction: UpdateMenuDirection by enum(UpdateMenuDirection.down)

    /**
     * Integer index of the currently active button.
     */
    public var active: Int by intGreaterThan(-2)

    /**
     * Highlights the active button.
     */
    public var showactive: Boolean? by boolean()

    /**
     * Normalized horizontal position of the menu (-2 to 3).
     */
    public var x: Number by numberInRange(-2.0..3.0)

    /**
     * Normalized vertical position of the menu (-2 to 3).
     */
    public var y: Number by numberInRange(-2.0..3.0)

    /**
     * Horizontal positioning anchor.
     */
    public var xanchor: XAnchor by enum(XAnchor.left)

    /**
     * Vertical positioning anchor.
     */
    public var yanchor: YAnchor by enum(YAnchor.top)

    /**
     * Padding around the menu widget.
     */
    public var pad: Margin by scheme(Margin)

    /**
     * Typography configuration for menu labels.
     */
    public var font: Font by scheme(Font)

    /**
     * Background color of the menu widget.
     */
    public val bgcolor: Color by color()

    /**
     * Border color of the menu widget.
     */
    public val bordercolor: Color by color()

    /**
     * Border width of the menu widget (in pixels).
     */
    public var borderwidth: Number by numberGreaterThan(0)

    /**
     * Adds an interactive button to this update menu.
     */
    public fun button(block: MenuButton.() -> Unit) {
        meta.appendAndAttach("buttons", MenuButton(block).meta)
    }

    /**
     * Configures padding.
     */
    public fun pad(block: Margin.() -> Unit) {
        pad = Margin(block)
    }

    /**
     * Configures menu typography.
     */
    public fun font(block: Font.() -> Unit) {
        font = Font(block)
    }

    public companion object : SchemeSpec<UpdateMenu>(::UpdateMenu)
}

/**
 * Individual step on an interactive [Slider].
 */
public class SliderStep : Scheme() {
    /**
     * Label displayed on the slider track.
     */
    public var label: String? by string()

    /**
     * Method executed when moving to this step ([UpdateMenuMethod.animate], [UpdateMenuMethod.relayout], etc.).
     */
    public var method: UpdateMenuMethod by enum(UpdateMenuMethod.animate)

    /**
     * Arguments passed to the execution method.
     */
    public var args: Value? by value()

    /**
     * Value representation of this step.
     */
    public var value: String? by string()

    /**
     * When true, executes the step action immediately.
     */
    public var execute: Boolean? by boolean()

    public companion object : SchemeSpec<SliderStep>(::SliderStep)
}

/**
 * Slider label indicator displaying the current step value.
 */
public class SliderCurrentValue : Scheme() {
    /**
     * Controls whether current value label is visible.
     */
    public var visible: Boolean? by boolean()

    /**
     * Prefix text displayed before the current value.
     */
    public var prefix: String? by string()

    /**
     * Suffix text displayed after the current value.
     */
    public var suffix: String? by string()

    /**
     * Horizontal alignment anchor.
     */
    public var xanchor: XAnchor by enum(XAnchor.left)

    /**
     * Typography configuration for current value label.
     */
    public var font: Font by scheme(Font)

    /**
     * Configures current value font.
     */
    public fun font(block: Font.() -> Unit) {
        font = Font(block)
    }

    public companion object : SchemeSpec<SliderCurrentValue>(::SliderCurrentValue)
}

/**
 * Interactive slider control for animations, timeline stepping, and filtering.
 */
public class Slider : Scheme() {
    /**
     * Index of the currently active step.
     */
    public var active: Int by intGreaterThan(-1)

    /**
     * Current value display label settings.
     */
    public var currentvalue: SliderCurrentValue by scheme(SliderCurrentValue)

    /**
     * Normalized horizontal position (-2 to 3).
     */
    public var x: Number by numberInRange(-2.0..3.0)

    /**
     * Normalized vertical position (-2 to 3).
     */
    public var y: Number by numberInRange(-2.0..3.0)

    /**
     * Total length of the slider track (normalized 0 to 1 or pixels).
     */
    public var len: Number by numberGreaterThan(0)

    /**
     * Horizontal positioning anchor.
     */
    public var xanchor: XAnchor by enum(XAnchor.left)

    /**
     * Vertical positioning anchor.
     */
    public var yanchor: YAnchor by enum(YAnchor.top)

    /**
     * Padding around the slider widget.
     */
    public var pad: Margin by scheme(Margin)

    /**
     * Typography configuration for slider tick labels.
     */
    public var font: Font by scheme(Font)

    /**
     * Background color of the slider track.
     */
    public val bgcolor: Color by color()

    /**
     * Border color of the slider.
     */
    public val bordercolor: Color by color()

    /**
     * Border width of the slider (in pixels).
     */
    public var borderwidth: Number by numberGreaterThan(0)

    /**
     * Color of tick marks along the slider track.
     */
    public val tickcolor: Color by color()

    /**
     * Length of tick marks (in pixels).
     */
    public var ticklen: Number by numberGreaterThan(0)

    /**
     * Width of tick marks (in pixels).
     */
    public var tickwidth: Number by numberGreaterThan(0)

    /**
     * Length of minor tick marks.
     */
    public var minorticklen: Number by numberGreaterThan(0)

    /**
     * Adds an interactive step position to this slider.
     */
    public fun step(block: SliderStep.() -> Unit) {
        meta.appendAndAttach("steps", SliderStep(block).meta)
    }

    /**
     * Configures the current value display.
     */
    public fun currentvalue(block: SliderCurrentValue.() -> Unit) {
        currentvalue = SliderCurrentValue(block)
    }

    /**
     * Configures slider padding.
     */
    public fun pad(block: Margin.() -> Unit) {
        pad = Margin(block)
    }

    /**
     * Configures tick typography.
     */
    public fun font(block: Font.() -> Unit) {
        font = Font(block)
    }

    public companion object : SchemeSpec<Slider>(::Slider)
}

/**
 * Display mode for [UniformText].
 */
public enum class UniformTextMode {
    `false`,
    hide,
    show
}

/**
 * Uniform text normalization across chart labels (bars, pies, treemaps).
 */
public class UniformText : Scheme() {
    /**
     * Mode determining font resizing and clipping behavior across labels.
     */
    public var mode: UniformTextMode by enum(UniformTextMode.`false`)

    /**
     * Minimum allowed font size in pixels.
     */
    public var minsize: Number? by number()

    public companion object : SchemeSpec<UniformText>(::UniformText)
}

/**
 * ModeBar toolbar styling and configuration in [Layout].
 */
public class ModeBar : Scheme() {
    /**
     * Orientation of the toolbar ([Orientation.h] or [Orientation.v]).
     */
    public var orientation: Orientation by enum(Orientation.h)

    /**
     * Background color of the ModeBar toolbar.
     */
    public val bgcolor: Color by color()

    /**
     * Default icon color for toolbar buttons.
     */
    public val color: Color by color()

    /**
     * Highlight color for active / hovered toolbar buttons.
     */
    public val activecolor: Color by color()

    /**
     * User interface revision state ID.
     */
    public var uirevision: Value? by value()

    public companion object : SchemeSpec<ModeBar>(::ModeBar)
}

/**
 * Global styling template for layout and traces.
 */
public class Template : Scheme() {
    /**
     * Default trace configurations for different trace types.
     */
    public var data: Meta? by node()

    /**
     * Default layout styling template.
     */
    public var layout: Layout by scheme(Layout)

    /**
     * Configures template default layout.
     */
    public fun layout(block: Layout.() -> Unit) {
        layout = Layout().apply(block)
    }

    public companion object : SchemeSpec<Template>(::Template)
}

/**
 * Adds an update menu (dropdown or button group) to the plot layout.
 */
public fun Layout.updateMenu(block: UpdateMenu.() -> Unit) {
    meta.appendAndAttach("updatemenus", UpdateMenu(block).meta)
}

/**
 * Adds an interactive slider to the plot layout.
 */
public fun Layout.slider(block: Slider.() -> Unit) {
    meta.appendAndAttach("sliders", Slider(block).meta)
}

/**
 * Accesses or configures uniform text normalization across labels.
 */
public var Layout.uniformtext: UniformText
    get() = UniformText.write(meta.getOrCreate("uniformtext"))
    set(value) {
        meta["uniformtext"] = value.meta
    }

/**
 * Configures uniform text normalization in [Layout].
 */
public fun Layout.uniformtext(block: UniformText.() -> Unit) {
    uniformtext.apply(block)
}

/**
 * Accesses or configures the ModeBar toolbar in [Layout].
 */
public var Layout.modebar: ModeBar
    get() = ModeBar.write(meta.getOrCreate("modebar"))
    set(value) {
        meta["modebar"] = value.meta
    }

/**
 * Configures the ModeBar toolbar in [Layout].
 */
public fun Layout.modebar(block: ModeBar.() -> Unit) {
    modebar.apply(block)
}

/**
 * Accesses or configures the global plot template in [Layout].
 */
public var Layout.template: Template
    get() = Template.write(meta.getOrCreate("template"))
    set(value) {
        meta["template"] = value.meta
    }

/**
 * Configures the global plot template in [Layout].
 */
public fun Layout.template(block: Template.() -> Unit) {
    template.apply(block)
}

/**
 * Sets a preset template name in [Layout] (e.g., 'plotly_white', 'plotly_dark', 'ggplot2', 'seaborn').
 */
public fun Layout.template(name: String) {
    meta["template"] = name.asValue()
}
