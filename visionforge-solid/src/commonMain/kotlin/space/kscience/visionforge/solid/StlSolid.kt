package space.kscience.visionforge.solid

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import space.kscience.visionforge.MutableVisionContainer

/**
 * Represents a solid model backed by STL geometry.
 *
 * This sealed base type groups the supported STL solid variants and provides the
 * common solid behavior inherited from [SolidBase]. Use its concrete subclasses to
 * describe STL-based geometry within a vision model.
 */
public sealed class StlSolid: SolidBase<StlSolid>()

@Serializable
@SerialName("solid.stl.url")
public class StlUrlSolid(public val url: String) : StlSolid()

@Serializable
@SerialName("solid.stl.binary")
public class StlBinarySolid(public val data: ByteArray) : StlSolid()

public inline fun MutableVisionContainer<Solid>.stl(
    url: String,
    name: String? = null,
    action: StlSolid.() -> Unit = {},
): StlSolid = StlUrlSolid(url).apply(action).also { 
    setVision(SolidGroup.inferNameFor(name, it), it)
}