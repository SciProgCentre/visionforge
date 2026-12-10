// LLM generated code: verify URL-based STL loading through the Three.js wrapper.
package space.kscience.visionforge.solid.three

import kotlinx.coroutines.MainScope
import kotlinx.coroutines.promise
import space.kscience.visionforge.solid.StlUrlSolid
import kotlin.js.Promise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ThreeStlFactoryTest {
    @Test
    fun loadsStlFromUrl(): Promise<Unit> = MainScope().promise {
        val stl = "solid test\nfacet normal 0 0 1\nouter loop\nvertex 0 0 0\nvertex 1 0 0\n" +
                "vertex 0 1 0\nendloop\nendfacet\nendsolid test"
        val url = "data:text/plain," + js("encodeURIComponent(stl)") as String
        val global = js("globalThis")
        val originalFetch = global.fetch
        var headers: dynamic = null
        global.fetch = { request: dynamic ->
            headers = request.headers
            originalFetch.call(global, request)
        }
        try {
            val geometry = ThreeStlFactory.buildGeometry(StlUrlSolid(url))
            assertEquals(3, geometry.getAttribute("position")?.count)
            assertFalse(headers.has("array_1") as Boolean)
            assertFalse(headers.has("Access-Control-Allow-Origin") as Boolean)
        } finally {
            global.fetch = originalFetch
        }
    }
}