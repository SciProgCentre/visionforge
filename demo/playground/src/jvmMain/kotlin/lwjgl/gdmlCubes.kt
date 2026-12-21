package space.kscience.visionforge.examples.lwjgl

import space.kscience.gdml.GdmlShowCase
import space.kscience.visionforge.gdml.toVision

fun main() = renderDesktopVision(GdmlShowCase.cubes().toVision())