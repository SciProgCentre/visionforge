package space.kscience.visionforge.examples.lwjgl

import kotlinx.serialization.json.Json
import space.kscience.dataforge.meta.Meta
import space.kscience.visionforge.Colors
import space.kscience.visionforge.cernroot.rootGeo
import space.kscience.visionforge.solid.Solids
import space.kscience.visionforge.solid.ambientLight
import space.kscience.visionforge.solid.invoke
import java.util.zip.ZipInputStream
import kotlin.io.path.Path
import kotlin.io.path.writeText

fun main() = renderDesktopSolid {

    val resourceRoot = {}

    val string = ZipInputStream(resourceRoot::class.java.getResourceAsStream("/root/geometry_run_7-2076.zip")!!).use {
        it.nextEntry
        it.readAllBytes().decodeToString()
    }

    val geo = Json.decodeFromString<Meta>(string)


    ambientLight {
        color(Colors.white)
    }

    rootGeo(geo, "BM@N", ignoreRootColors = true).also {
        Path("data/BM@N.vf.json").writeText(Solids.encodeToString(it))
    }
}