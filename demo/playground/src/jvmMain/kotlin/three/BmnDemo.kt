package space.kscience.visionforge.examples.three

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import space.kscience.dataforge.meta.*
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.Colors
import space.kscience.visionforge.cernroot.rootGeo
import space.kscience.visionforge.examples.makeVisionFile
import space.kscience.visionforge.html.ResourceLocation
import space.kscience.visionforge.html.meta
import space.kscience.visionforge.solid.*
import java.util.zip.ZipInputStream
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText


@Serializable
public data class FairTrackParam(
    val fX: Double,
    val fY: Double,
    val fZ: Double,
    val fTx: Double,
    val fTy: Double,
    val fQp: Double,
)

public fun FairTrackParam.toVector(): Float32Vector3D = Float32Vector3D(fX, fY, fZ)

@Serializable
public data class CbmStsTrack(
    val fParamFirst: FairTrackParam,
    val fParamLast: FairTrackParam,
)

@Serializable
public data class BmnGlobalTrack(
    val fParamFirst: FairTrackParam,
    val fParamLast: FairTrackParam,
)

public class BmnEventContainer(
    public val cbmTracks: List<CbmStsTrack>,
    public val bmnGlobalTracks: List<BmnGlobalTrack>,
)

public object BMN {
    public val json: Json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "_typename"
    }

    public fun readEventJson(string: String): BmnEventContainer {
        val jsonArray = json.parseToJsonElement(string) as JsonArray
        val cbmTracks: List<CbmStsTrack> =
            json.decodeFromJsonElement(ListSerializer(CbmStsTrack.serializer()), jsonArray[0])
        val bmnGlobalTracks: List<BmnGlobalTrack> =
            json.decodeFromJsonElement(ListSerializer(BmnGlobalTrack.serializer()), jsonArray[1])
        return BmnEventContainer(cbmTracks, bmnGlobalTracks)
    }
}

private fun Meta.countTypes(): Sequence<String> = sequence {
    if (!isLeaf) {
        get("_typename")?.value?.let { yield(it.string) }
        items.forEach { yieldAll(it.value.countTypes()) }
    }
}

fun main() {
    Path("data").createDirectories()

    val resourceRoot = {}

    val string = ZipInputStream(resourceRoot::class.java.getResourceAsStream("/root/geometry_run_7-2076.zip")!!).use {
        it.nextEntry
        it.readAllBytes().decodeToString()
    }

    val geo = Json.decodeFromString<Meta>(string)


    val sizes = geo.countTypes().groupBy { it }.mapValues { it.value.size }
    sizes.forEach {
        println(it)
    }

    val events = BMN.readEventJson(
        resourceRoot::class.java.getResourceAsStream("/root/event_0.json")!!.bufferedReader().readText()
    )

    makeVisionFile(path = Path("data/output.html"), resourceLocation = ResourceLocation.EMBED) {
        vision("canvas") {
            requirePlugin(Solids)
            meta {
                "layers" put ListValue(0, 1, 2, 3, 4, 5, 6)
            }
            solid {
                ambientLight {
                    color(Colors.white)
                }

                rootGeo(geo, "BM@N", ignoreRootColors = true).also {
                    Path("data/BM@N.vf.json").writeText(Solids.encodeToString(it))
                }

                solidGroup("cbmStsTracks") {
                    events.cbmTracks.forEach { track ->
                        polyline(
                            track.fParamFirst.toVector(),
                            track.fParamLast.toVector()
                        ) {
                            thickness = 2.0
                            color(Colors.blue)
                        }
                    }
                }

                solidGroup("bmnGlobalTracks") {
                    events.bmnGlobalTracks.forEach { track ->
                        polyline(
                            track.fParamFirst.toVector(),
                            track.fParamLast.toVector()
                        ) {
                            thickness = 2.0
                            color(Colors.red)
                        }
                    }
                }
            }
        }
    }
}