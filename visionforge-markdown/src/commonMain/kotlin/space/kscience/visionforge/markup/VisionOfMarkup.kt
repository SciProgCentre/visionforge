package space.kscience.visionforge.markup

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import space.kscience.dataforge.meta.string
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.AbstractVision
import space.kscience.visionforge.Vision
import space.kscience.visionforge.html.VisionOutput

@Serializable
@SerialName("vision.markup")
public class VisionOfMarkup: AbstractVision() {

    //TODO add templates

    public var content: String? by properties.string(CONTENT_PROPERTY_KEY)

    public companion object {
        public val CONTENT_PROPERTY_KEY: Name = Name.of("content")
    }
}

//language = markdown
public fun VisionOfMarkup.content(text: () -> String) {
    content = text()
}

internal val markupSerializersModule = SerializersModule {
    polymorphic(Vision::class) {
        subclass(VisionOfMarkup.serializer())
    }
}

/**
 * Embed a dynamic markdown block in a vision
 */
public inline fun VisionOutput.markdown(
    block: VisionOfMarkup.() -> Unit,
): VisionOfMarkup {
    requirePlugin(MarkupPlugin)
    return VisionOfMarkup().apply(block)
}