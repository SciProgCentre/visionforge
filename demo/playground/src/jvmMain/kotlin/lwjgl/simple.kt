package space.kscience.visionforge.examples.lwjgl

import space.kscience.visionforge.solid.*

fun main() = renderDesktopSolid {
    solidGroup("parent") {
        x = 0.5f
        rotationY = 0.65
        box(1f, 1f, 1f, "box") {
            color("royalblue")
            rotationZ = 1f
            rotationY = 0.5f
        }
        sphere(0.45f, "sphere") {
            color("orange")
            x = 1.3f
        }
    }
    ambientLight("ambient")
    pointLight(-2f, 3f, 3f, "white") {
        intensity = 4.0
        color("white")
    }
}
