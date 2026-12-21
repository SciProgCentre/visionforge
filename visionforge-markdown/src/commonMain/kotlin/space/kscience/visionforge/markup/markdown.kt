package space.kscience.visionforge.markup

import io.heapy.kotmark.parser.parser
import io.heapy.kotmark.renderer.kotlinxhtml.kotlinxHtmlRenderer
import kotlinx.html.TagConsumer
import kotlinx.html.div

/**
 * Render markdown inside kotlinx-html tag
 */
public fun <T> TagConsumer<T>.markdown(
    block: () -> String
): T {
    val src = block()
    val document = parser().parse(src)

    return div("visionforge-markdown") {
        kotlinxHtmlRenderer {
            escapeHtml = false
        }.render(document, this)
    }
}