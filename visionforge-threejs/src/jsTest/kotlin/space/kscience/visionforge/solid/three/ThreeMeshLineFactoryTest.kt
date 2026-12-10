// LLM generated code: verify Makio MeshLine construction and disconnected edge batching.
package space.kscience.visionforge.solid.three

import three.core.BufferGeometry
import three.math.Color
import three.math.Vector3
import three.meshline.isMeshLineMaterial
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ThreeMeshLineFactoryTest {
    @Test
    fun createsStyledRaycastableMeshLine() {
        val color = Color(0x123456)
        val line = createMeshLine(
            arrayOf(Vector3(0.0, 0.0, 0.0), Vector3(1.0, 1.0, 0.0), Vector3(2.0, 0.0, 0.0)),
            0.25,
            color,
        )

        val positions = line.geometry.getAttribute("position")
        assertTrue(positions!= null && positions.count > 0)
        assertTrue(line.material.isMeshLineMaterial())
        assertEquals(color.getHex(), line.material.asDynamic().color.value.getHex() as Int)
        assertEquals(0.25, line.material.asDynamic().lineWidth.value as Double)
        assertTrue(line.asDynamic().raycast != null)
    }

    @Test
    fun batchesEdgesAsSeparateTwoPointLines() {
        val geometry = BufferGeometry().setFromPoints(
            arrayOf(
                Vector3(0.0, 0.0, 0.0),
                Vector3(1.0, 0.0, 0.0),
                Vector3(10.0, 0.0, 0.0),
                Vector3(11.0, 0.0, 0.0),
            ),
        )

        val segments = edgeSegments(geometry)
        assertEquals(2, segments.size)
        assertEquals(1.0, segments[0][1].x)
        assertEquals(10.0, segments[1][0].x)

        val line = createEdgeMeshLine(geometry, 1.0, Color(0xffffff))
        assertNotNull(line)
        assertEquals(2, edgeSegments(geometry).size)
        val positions = line.geometry.getAttribute("position")
        assertTrue(positions != null && positions.count > 0)
        assertEquals(null, createEdgeMeshLine(BufferGeometry(), 1.0, Color(0xffffff)))
    }
}