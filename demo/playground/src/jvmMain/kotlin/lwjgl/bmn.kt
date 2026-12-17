package space.kscience.visionforge.examples.lwjgl

import kotlinx.serialization.json.Json
import space.kscience.dataforge.meta.Meta
import space.kscience.visionforge.Colors
import space.kscience.visionforge.cernroot.rootGeo
import space.kscience.visionforge.solid.ambientLight
import space.kscience.visionforge.solid.invoke
import space.kscience.visionforge.solid.specifications.Canvas3DOptions
import java.util.zip.ZipInputStream

fun main() = renderDesktopSolid(
    canvas3DOptions = Canvas3DOptions{
        layers = listOf(0, 1, 2, 3, 4, 5, 6)
    }
) {

    val resourceRoot = {}

    val string = ZipInputStream(resourceRoot::class.java.getResourceAsStream("/root/geometry_run_7-2076.zip")!!).use {
        it.nextEntry
        it.readAllBytes().decodeToString()
    }

    val geo = Json.decodeFromString<Meta>(string)


    ambientLight {
        color(Colors.white)
    }

    rootGeo(geo, "BM@N", ignoreRootColors = true)
}