package space.kscience.visionforge.solid

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import space.kscience.dataforge.meta.ValueType
import space.kscience.dataforge.meta.descriptors.MetaDescriptor
import space.kscience.dataforge.meta.descriptors.ValueRestriction
import space.kscience.dataforge.meta.descriptors.node
import space.kscience.dataforge.meta.descriptors.value
import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.NameToken
import space.kscience.kmath.geometry.euclidean3d.Float32Space3D
import space.kscience.visionforge.*
import space.kscience.visionforge.Vision.Companion.VISIBLE_KEY

@Serializable
@SerialName("solid.line")
public class PolyLine(
    public val points: List<@Serializable(Float32Space3D.VectorSerializer::class) FloatVector3D>
) : SolidBase<PolyLine>() {

    init {
        require(points.size >= 2) { "Polyline must have at least two points" }
    }

    //var lineType by string()
    public var thickness: Number by properties.number { DEFAULT_THICKNESS }


    override val descriptor: MetaDescriptor get() = PolyLine.descriptor

    public companion object {
        public const val DEFAULT_THICKNESS: Double = 1.0

        public val descriptor: MetaDescriptor by lazy {
            MetaDescriptor {
                value(VISIBLE_KEY, ValueType.BOOLEAN) {
                    inherited = false
                    default(true)
                }

                value(PolyLine::thickness.name, ValueType.NUMBER) {
                    default(DEFAULT_THICKNESS)
                }

                node(SolidMaterial.MATERIAL_KEY) {
                    valueRestriction = ValueRestriction.ABSENT
                    value(SolidMaterial.COLOR_KEY, ValueType.STRING, ValueType.NUMBER) {
                        inherited = true
                        widgetType = "color"
                    }
                }

                value(Vision.STYLE_KEY, ValueType.STRING) {
                    multiple = true
                    hide()
                }
            }
        }
    }
}

public fun MutableVisionContainer<Solid>.polyline(
    vararg points: FloatVector3D,
    name: String? = null,
    action: PolyLine.() -> Unit = {},
): PolyLine = PolyLine(points.toList()).apply(action).also {
    setVision(name?.let(NameToken::parse) ?: SolidGroup.staticNameFor(it), it)
}