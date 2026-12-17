package space.kscience.visionforge.lwjgl

import org.lwjgl.BufferUtils
import org.lwjgl.opengl.*
import org.lwjgl.opengl.awt.AWTGLCanvas
import org.lwjgl.opengl.awt.GLData
import space.kscience.dataforge.meta.number
import space.kscience.dataforge.names.Name
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.solid.*
import java.awt.EventQueue
import java.awt.event.*
import java.util.logging.Logger

// LLM generated code: experimental OpenGL preview for opaque and transparent triangle/polyline solids with orbit controls.
internal class LwjglSolidCanvas(
    private val solid: Solid,
    cameraOptions: LwjglCameraOptions,
    private val backgroundColor: RgbColor,
    initialLayerSelection: LwjglLayerSelection,
) : AWTGLCanvas(
    GLData().apply {
        depthSize = 24
        majorVersion = 3
        minorVersion = 2
        versionPolicy = GLData.VersionPolicy.AT_LEAST
    },
) {
    private var capabilities: GLCapabilities? = null
    private var previousCapabilities: GLCapabilities? = null
    private val vertexArray = intArrayOf(0)
    private val vertexBuffer = intArrayOf(0)
    private val shaderProgram = intArrayOf(0)
    private val transparentVertexArray = intArrayOf(0)
    private val transparentVertexBuffer = intArrayOf(0)
    private val lineVertexArray = intArrayOf(0)
    private val lineVertexBuffer = intArrayOf(0)
    private val lineShaderProgram = intArrayOf(0)
    private val transparentLineVertexArray = intArrayOf(0)
    private val transparentLineVertexBuffer = intArrayOf(0)
    private val camera = OrbitCamera(cameraOptions)
    @Volatile
    private var layerSelection = initialLayerSelection
    private val defaultColor = RgbColor.BLUE
    private var ambientLighting = RgbColor(0f, 0f, 0f)
    private var pointLights: List<PointLightContribution> = emptyList()
    private var vertexCount = 0
    private var transparentDrawItems: List<TransparentDrawItem> = emptyList()
    private var lineBatches: List<LineDrawBatch> = emptyList()
    private var opaqueLineVertexCount = 0
    private val lineWidthRange = BufferUtils.createFloatBuffer(2)
    private val meshCache = TriangleMeshCache()
    @Volatile
    private var sceneDirty = false
    @Volatile
    private var disposed = false
    private var previousMouseX = 0
    private var previousMouseY = 0

    init {
        addComponentListener(object : ComponentAdapter() {
            override fun componentResized(event: ComponentEvent) {
                repaint()
            }
        })
        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(event: MouseEvent) {
                previousMouseX = event.x
                previousMouseY = event.y
            }
        })
        addMouseMotionListener(object : MouseAdapter() {
            override fun mouseDragged(event: MouseEvent) {
                val deltaX = (event.x - previousMouseX).toFloat()
                val deltaY = (event.y - previousMouseY).toFloat()
                previousMouseX = event.x
                previousMouseY = event.y
                when {
                    event.modifiersEx and MouseEvent.BUTTON1_DOWN_MASK != 0 -> camera.orbit(deltaX, deltaY)
                    event.modifiersEx and (MouseEvent.BUTTON2_DOWN_MASK or MouseEvent.BUTTON3_DOWN_MASK) != 0 ->
                        camera.pan(deltaX, deltaY, height)
                }
                requestRender()
            }
        })
        addMouseWheelListener { event: MouseWheelEvent ->
            camera.zoom(event.preciseWheelRotation.toFloat())
            requestRender()
        }
    }

    override fun initGL() {
        capabilities = GL.createCapabilities()
        GL11C.glEnable(GL11C.GL_DEPTH_TEST)
        createProgram()
        createLineProgram()
        GL11C.glGetFloatv(ALIASED_LINE_WIDTH_RANGE, lineWidthRange)
        rebuildScene()
    }

    override fun beforeRender() {
        previousCapabilities = try {
            GL.getCapabilities()
        } catch (_: IllegalStateException) {
            null
        }
        super.beforeRender()
        capabilities?.let(GL::setCapabilities)
    }

    override fun afterRender() {
        try {
            super.afterRender()
        } finally {
            GL.setCapabilities(previousCapabilities)
            previousCapabilities = null
        }
    }

    override fun disposeGL() {
        val canvasCapabilities = capabilities ?: return
        val previous = try {
            GL.getCapabilities()
        } catch (_: IllegalStateException) {
            null
        }
        try {
            GL.setCapabilities(canvasCapabilities)
            if (shaderProgram[0] != 0) GL20C.glDeleteProgram(shaderProgram[0])
            if (vertexBuffer[0] != 0) GL15C.glDeleteBuffers(vertexBuffer[0])
            if (vertexArray[0] != 0) GL30C.glDeleteVertexArrays(vertexArray[0])
            if (transparentVertexBuffer[0] != 0) GL15C.glDeleteBuffers(transparentVertexBuffer[0])
            if (transparentVertexArray[0] != 0) GL30C.glDeleteVertexArrays(transparentVertexArray[0])
            if (lineShaderProgram[0] != 0) GL20C.glDeleteProgram(lineShaderProgram[0])
            if (lineVertexBuffer[0] != 0) GL15C.glDeleteBuffers(lineVertexBuffer[0])
            if (lineVertexArray[0] != 0) GL30C.glDeleteVertexArrays(lineVertexArray[0])
            if (transparentLineVertexBuffer[0] != 0) GL15C.glDeleteBuffers(transparentLineVertexBuffer[0])
            if (transparentLineVertexArray[0] != 0) GL30C.glDeleteVertexArrays(transparentLineVertexArray[0])
        } finally {
            shaderProgram[0] = 0
            vertexBuffer[0] = 0
            vertexArray[0] = 0
            transparentVertexBuffer[0] = 0
            transparentVertexArray[0] = 0
            lineShaderProgram[0] = 0
            lineVertexBuffer[0] = 0
            lineVertexArray[0] = 0
            transparentLineVertexBuffer[0] = 0
            transparentLineVertexArray[0] = 0
            capabilities = null
            GL.setCapabilities(previous)
        }
    }

    internal fun refreshScene() {
        if (disposed) return
        sceneDirty = true
        if (EventQueue.isDispatchThread()) {
            requestRender()
        } else {
            EventQueue.invokeLater { if (!disposed) requestRender() }
        }
    }

    internal fun updateLayerSelection(selection: LwjglLayerSelection) {
        if (disposed || layerSelection == selection) return
        layerSelection = selection
        refreshScene()
    }

    internal fun disposeFromCompose() {
        disposed = true
        disposeCanvas()
    }

    override fun paintGL() {
        if (sceneDirty) {
            sceneDirty = false
            rebuildScene()
        }
        val width = framebufferWidth.coerceAtLeast(1)
        val height = framebufferHeight.coerceAtLeast(1)
        GL11C.glViewport(0, 0, width, height)
        GL11C.glClearColor(backgroundColor.red, backgroundColor.green, backgroundColor.blue, 1f)
        GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT or GL11C.GL_DEPTH_BUFFER_BIT)
        GL11C.glDisable(GL11C.GL_BLEND)
        GL11C.glDepthMask(true)
        if (vertexCount > 0 && shaderProgram[0] != 0) {
            bindProgram(shaderProgram[0], vertexArray[0], width, height)
            GL11C.glDrawArrays(GL11C.GL_TRIANGLES, 0, vertexCount)
            unbindProgram()
        }
        if (opaqueLineVertexCount > 0 && lineShaderProgram[0] != 0) {
            bindProgram(lineShaderProgram[0], lineVertexArray[0], width, height)
            lineBatches.forEach { batch ->
                GL11C.glLineWidth(batch.width)
                GL11C.glDrawArrays(GL11C.GL_LINES, batch.first, batch.count)
            }
            unbindProgram()
        }
        if (transparentDrawItems.isNotEmpty()) {
            GL11C.glEnable(GL11C.GL_BLEND)
            GL11C.glBlendFunc(GL11C.GL_SRC_ALPHA, GL11C.GL_ONE_MINUS_SRC_ALPHA)
            GL11C.glDepthMask(false)
            transparentDrawItems.backToFront { item ->
                camera.depth(item.centerX, item.centerY, item.centerZ)
            }.forEach { item ->
                val [program, array] = when (item.primitive) {
                    TransparentPrimitive.TRIANGLES -> shaderProgram[0] to transparentVertexArray[0]
                    TransparentPrimitive.LINES -> lineShaderProgram[0] to transparentLineVertexArray[0]
                }
                bindProgram(program, array, width, height)
                if (item.primitive == TransparentPrimitive.LINES) GL11C.glLineWidth(item.width)
                val mode = if (item.primitive == TransparentPrimitive.TRIANGLES) GL11C.GL_TRIANGLES else GL11C.GL_LINES
                GL11C.glDrawArrays(mode, item.first, item.count)
                unbindProgram()
            }
            GL11C.glDepthMask(true)
            GL11C.glDisable(GL11C.GL_BLEND)
        }
        swapBuffers()
    }

    private fun bindProgram(program: Int, array: Int, width: Int, height: Int) {
        GL20C.glUseProgram(program)
        GL30C.glBindVertexArray(array)
        val matrix = BufferUtils.createFloatBuffer(16).put(camera.viewProjectionMatrix(width, height)).flip()
        GL20C.glUniformMatrix4fv(GL20C.glGetUniformLocation(program, "viewProjection"), false, matrix)
        val ambientLocation = GL20C.glGetUniformLocation(program, "ambientLighting")
        if (ambientLocation >= 0) {
            GL20C.glUniform3f(ambientLocation, ambientLighting.red, ambientLighting.green, ambientLighting.blue)
        }
        if (program == shaderProgram[0]) {
            val countLocation = GL20C.glGetUniformLocation(program, "pointLightCount")
            GL20C.glUniform1i(countLocation, pointLights.size)
            pointLights.forEachIndexed { index, light ->
                GL20C.glUniform3f(
                    GL20C.glGetUniformLocation(program, "pointLightPositions[$index]"),
                    light.position.x,
                    light.position.y,
                    light.position.z,
                )
                GL20C.glUniform3f(
                    GL20C.glGetUniformLocation(program, "pointLightColors[$index]"),
                    light.color.red,
                    light.color.green,
                    light.color.blue,
                )
                GL20C.glUniform1f(
                    GL20C.glGetUniformLocation(program, "pointLightIntensities[$index]"),
                    light.intensity,
                )
            }
        }
    }

    private fun unbindProgram() {
        GL30C.glBindVertexArray(0)
        GL20C.glUseProgram(0)
    }

    override fun requestRender() {
        render()
    }

    private fun rebuildScene() {
        meshCache.clear()
        val selectedLayers = layerSelection
        ambientLighting = resolveAmbientLighting(solid.collectAmbientLights(layerSelection = selectedLayers))
        pointLights = solid.collectPointLights(layerSelection = selectedLayers).take(MAX_POINT_LIGHTS)
        val opaqueTriangles = ArrayList<Float>()
        val transparentTriangles = ArrayList<Float>()
        val opaqueLinesByWidth = LinkedHashMap<Float, MutableList<Float>>()
        val transparentLinesByWidth = LinkedHashMap<Float, MutableList<Float>>()
        val transparentItems = ArrayList<TransparentDrawItem>()
        visit(
            solid,
            "root",
            emptyList(),
            true,
            opaqueTriangles,
            transparentTriangles,
            opaqueLinesByWidth,
            transparentLinesByWidth,
            transparentItems,
            selectedLayers,
        )
        vertexCount = uploadMesh(opaqueTriangles, vertexArray, vertexBuffer)
        uploadMesh(transparentTriangles, transparentVertexArray, transparentVertexBuffer)
        val opaqueLineData = flattenLines(opaqueLinesByWidth, TransparentPrimitive.LINES)
        val transparentLineData = flattenLines(transparentLinesByWidth, TransparentPrimitive.LINES, transparentItems)
        opaqueLineVertexCount = uploadMesh(opaqueLineData.first, lineVertexArray, lineVertexBuffer)
        uploadMesh(transparentLineData.first, transparentLineVertexArray, transparentLineVertexBuffer)
        lineBatches = opaqueLineData.second
        transparentDrawItems = transparentItems
    }

    private fun uploadMesh(vertices: List<Float>, array: IntArray, buffer: IntArray): Int {
        val vertexCount = vertices.size / 7
        if (vertexCount == 0) {
            if (buffer[0] != 0) {
                GL30C.glBindVertexArray(array[0])
                GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, buffer[0])
                GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, 0L, GL15C.GL_STATIC_DRAW)
                GL30C.glBindVertexArray(0)
            }
            return 0
        }
        val data = BufferUtils.createFloatBuffer(vertices.size)
        vertices.forEach(data::put)
        data.flip()
        if (array[0] == 0) array[0] = GL30C.glGenVertexArrays()
        if (buffer[0] == 0) buffer[0] = GL15C.glGenBuffers()
        GL30C.glBindVertexArray(array[0])
        GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, buffer[0])
        GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, data, GL15C.GL_STATIC_DRAW)
        val stride = 7 * Float.SIZE_BYTES
        GL20C.glVertexAttribPointer(0, 3, GL11C.GL_FLOAT, false, stride, 0L)
        GL20C.glEnableVertexAttribArray(0)
        GL20C.glVertexAttribPointer(1, 4, GL11C.GL_FLOAT, false, stride, (3 * Float.SIZE_BYTES).toLong())
        GL20C.glEnableVertexAttribArray(1)
        GL30C.glBindVertexArray(0)
        return vertexCount
    }

    private fun flattenLines(
        linesByWidth: Map<Float, List<Float>>,
        primitive: TransparentPrimitive,
        drawItems: MutableList<TransparentDrawItem>? = null,
    ): Pair<List<Float>, List<LineDrawBatch>> {
        val vertices = ArrayList<Float>()
        val batches = ArrayList<LineDrawBatch>()
        linesByWidth.forEach { (width, lineVertices) ->
            if (lineVertices.isEmpty()) return@forEach
            val first = vertices.size / 7
            vertices.addAll(lineVertices)
            val count = lineVertices.size / 7
            if (drawItems == null) {
                batches.add(LineDrawBatch(width, first, count))
            } else {
                var vertex = 0
                while (vertex < count) {
                    drawItems.add(
                        TransparentDrawItem(
                            first = first + vertex,
                            count = 2,
                            primitive = primitive,
                            centerX = (lineVertices[vertex * 7] + lineVertices[(vertex + 1) * 7]) / 2f,
                            centerY = (lineVertices[vertex * 7 + 1] + lineVertices[(vertex + 1) * 7 + 1]) / 2f,
                            centerZ = (lineVertices[vertex * 7 + 2] + lineVertices[(vertex + 1) * 7 + 2]) / 2f,
                            width = width,
                        ),
                    )
                    vertex += 2
                }
            }
        }
        return vertices to batches
    }


    private fun appendTriangleMesh(
        mesh: TriangleMesh,
        transforms: List<SolidTransform>,
        red: Float,
        green: Float,
        blue: Float,
        opacity: Float,
        opaqueTriangles: MutableList<Float>,
        transparentTriangles: MutableList<Float>,
        transparentItems: MutableList<TransparentDrawItem>,
    ) {
        val output = if (opacity < 1f) transparentTriangles else opaqueTriangles
        val first = output.size / 7
        var centerX = 0f
        var centerY = 0f
        var centerZ = 0f
        for (index in mesh.vertices.indices step 3) {
            val point = transforms.asReversed().fold(
                Float32Vector3D(mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2]),
            ) { current, transform -> transform.apply(current) }
            output.add(point.x)
            output.add(point.y)
            output.add(point.z)
            centerX += point.x
            centerY += point.y
            centerZ += point.z
            output.add(red)
            output.add(green)
            output.add(blue)
            output.add(opacity)
        }
        val count = mesh.vertices.size / 3
        if (opacity < 1f && count > 0) {
            transparentItems.add(
                TransparentDrawItem(
                    first = first,
                    count = count,
                    primitive = TransparentPrimitive.TRIANGLES,
                    centerX = centerX / count,
                    centerY = centerY / count,
                    centerZ = centerZ / count,
                ),
            )
        }
    }

    private fun Solid.toRenderableTriangleMesh(): TriangleMesh = when (this) {
        is Composite -> toTriangleMesh()
        is GeometrySolid -> toTriangleMesh()
        else -> error("${this::class.simpleName} does not provide triangle geometry")
    }

    private fun visit(
        node: Solid,
        path: String,
        parentTransforms: List<SolidTransform>,
        parentVisible: Boolean,
        opaqueTriangles: MutableList<Float>,
        transparentTriangles: MutableList<Float>,
        opaqueLines: MutableMap<Float, MutableList<Float>>,
        transparentLines: MutableMap<Float, MutableList<Float>>,
        transparentItems: MutableList<TransparentDrawItem>,
        selectedLayers: LwjglLayerSelection,
    ) {
        val source = try {
            node.renderSource()
        } catch (exception: Exception) {
            logger.warning("Could not resolve ${node::class.simpleName} at $path: ${exception.message}")
            return
        }
        val visible = try {
            node.isEffectivelyVisible(parentVisible)
        } catch (exception: Exception) {
            logger.warning("Could not determine visibility for ${node::class.simpleName} at $path: ${exception.message}")
            return
        }
        if (!visible) return
        val transforms = parentTransforms + SolidTransform.from(node, source)
        (val color, val usedFallback) = node.resolveMaterialColor(defaultColor)
        if (usedFallback) {
            logger.warning("Invalid material color at $path; using the default blue")
        }
        (val red, val green, val blue) = color
        val opacity = node.resolveMaterialOpacity()
        when {
            node is SolidContainer && source is SolidContainer -> node.visions.forEach { (name, child) ->
                visit(
                    node = child,
                    path = "$path/$name",
                    parentTransforms = transforms,
                    parentVisible = true,
                    opaqueTriangles = opaqueTriangles,
                    transparentTriangles = transparentTriangles,
                    opaqueLines = opaqueLines,
                    transparentLines = transparentLines,
                    transparentItems = transparentItems,
                    selectedLayers = selectedLayers,
                )
            }
            source is LightSource -> if (source !== node) {
                logger.warning("Referenced light ${source::class.simpleName} at $path is not rendered as a light")
            }
            source is Composite || source is GeometrySolid -> {
                if (selectedLayers.includesRenderable(node, source)) {
                    try {
                        if (source !== node && node.properties[Solid.GEOMETRY_KEY] != null) {
                            logger.warning("Geometry overrides on ${node::class.simpleName} at $path are ignored")
                        }
                        appendTriangleMesh(
                            mesh = meshCache.getOrBuild(source) { it.toRenderableTriangleMesh() },
                            transforms = transforms,
                            red = red,
                            green = green,
                            blue = blue,
                            opacity = opacity,
                            opaqueTriangles = opaqueTriangles,
                            transparentTriangles = transparentTriangles,
                            transparentItems = transparentItems,
                        )
                    } catch (exception: Exception) {
                        logger.warning("Could not build ${source::class.simpleName} at $path: ${exception.message}")
                    }
                }
            }
            source is PolyLine && selectedLayers.includesRenderable(node, source) -> {
                val mesh = source.toLineMesh()
                val minWidth = lineWidthRange.get(0)
                val maxWidth = lineWidthRange.get(1)
                val requestedWidth = node.readProperty(Name.of("thickness"), inherited = false).number
                    ?.toFloat()?.takeIf(Float::isFinite) ?: source.thickness.toFloat()
                val width = requestedWidth.coerceIn(minWidth, maxWidth)
                val lineOutput = if (opacity < 1f) transparentLines else opaqueLines
                val lineVertices = lineOutput.getOrPut(width) { ArrayList() }
                for (index in mesh.vertices.indices step 3) {
                    val point = transforms.asReversed().fold(
                        Float32Vector3D(mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2]),
                    ) { current, transform -> transform.apply(current) }
                    lineVertices.add(point.x)
                    lineVertices.add(point.y)
                    lineVertices.add(point.z)
                    lineVertices.add(red)
                    lineVertices.add(green)
                    lineVertices.add(blue)
                    lineVertices.add(opacity)
                }
            }
            else -> logger.warning("Unsupported solid ${source::class.simpleName} at $path")
        }
    }

    private fun createLineProgram() {
        val vertexShader = compileShader(
            GL20C.GL_VERTEX_SHADER,
            """
                #version 150
                in vec3 position;
                in vec4 vertexColor;
                uniform mat4 viewProjection;
                out vec4 materialColor;
                void main() {
                    materialColor = vertexColor;
                    gl_Position = viewProjection * vec4(position, 1.0);
                }
            """.trimIndent(),
        )
        val fragmentShader = compileShader(
            GL20C.GL_FRAGMENT_SHADER,
            """
                #version 150
                in vec4 materialColor;
                out vec4 color;
                void main() {
                    color = materialColor;
                }
            """.trimIndent(),
        )
        lineShaderProgram[0] = GL20C.glCreateProgram()
        GL20C.glAttachShader(lineShaderProgram[0], vertexShader)
        GL20C.glAttachShader(lineShaderProgram[0], fragmentShader)
        GL20C.glBindAttribLocation(lineShaderProgram[0], 0, "position")
        GL20C.glBindAttribLocation(lineShaderProgram[0], 1, "vertexColor")
        GL20C.glLinkProgram(lineShaderProgram[0])
        check(GL20C.glGetProgrami(lineShaderProgram[0], GL20C.GL_LINK_STATUS) == GL11C.GL_TRUE) {
            GL20C.glGetProgramInfoLog(lineShaderProgram[0])
        }
        GL20C.glDeleteShader(vertexShader)
        GL20C.glDeleteShader(fragmentShader)
    }

    private fun createProgram() {
        val vertexShader = compileShader(
            GL20C.GL_VERTEX_SHADER,
            """
                #version 150
                in vec3 position;
                in vec4 vertexColor;
                uniform mat4 viewProjection;
                out vec3 worldPosition;
                out vec4 materialColor;
                void main() {
                    worldPosition = position;
                    materialColor = vertexColor;
                    gl_Position = viewProjection * vec4(position, 1.0);
                }
            """.trimIndent(),
        )
        val fragmentShader = compileShader(
            GL20C.GL_FRAGMENT_SHADER,
            """
                #version 150
                in vec3 worldPosition;
                in vec4 materialColor;
                uniform vec3 ambientLighting;
                uniform int pointLightCount;
                uniform vec3 pointLightPositions[8];
                uniform vec3 pointLightColors[8];
                uniform float pointLightIntensities[8];
                out vec4 color;
                void main() {
                    vec3 normal = normalize(cross(dFdx(worldPosition), dFdy(worldPosition)));
                    vec3 lightDirection = normalize(vec3(-0.4, 0.7, 0.6));
                    vec3 diffuse = vec3(0.25 + 0.75 * abs(dot(normal, lightDirection)));
                    vec3 pointLighting = vec3(0.0);
                    for (int i = 0; i < 8; i++) {
                        if (i < pointLightCount) {
                            vec3 toLight = pointLightPositions[i] - worldPosition;
                            float distanceSquared = max(dot(toLight, toLight), 0.01);
                            float lambert = max(dot(normal, normalize(toLight)), 0.0);
                            pointLighting += pointLightColors[i] * pointLightIntensities[i] * lambert / (1.0 + distanceSquared);
                        }
                    }
                    color = vec4(materialColor.rgb * clamp(diffuse + ambientLighting + pointLighting, 0.0, 1.0), materialColor.a);
                }
            """.trimIndent(),
        )
        shaderProgram[0] = GL20C.glCreateProgram()
        GL20C.glAttachShader(shaderProgram[0], vertexShader)
        GL20C.glAttachShader(shaderProgram[0], fragmentShader)
        GL20C.glBindAttribLocation(shaderProgram[0], 0, "position")
        GL20C.glBindAttribLocation(shaderProgram[0], 1, "vertexColor")
        GL20C.glLinkProgram(shaderProgram[0])
        check(GL20C.glGetProgrami(shaderProgram[0], GL20C.GL_LINK_STATUS) == GL11C.GL_TRUE) {
            GL20C.glGetProgramInfoLog(shaderProgram[0])
        }
        GL20C.glDeleteShader(vertexShader)
        GL20C.glDeleteShader(fragmentShader)
    }

    private fun compileShader(type: Int, source: String): Int = GL20C.glCreateShader(type).also { shader ->
        GL20C.glShaderSource(shader, source)
        GL20C.glCompileShader(shader)
        check(GL20C.glGetShaderi(shader, GL20C.GL_COMPILE_STATUS) == GL11C.GL_TRUE) {
            GL20C.glGetShaderInfoLog(shader)
        }
    }

    private companion object {
        const val ALIASED_LINE_WIDTH_RANGE: Int = 0x846E
        val logger: Logger = Logger.getLogger(LwjglSolidCanvas::class.java.name)
    }

    private data class LineDrawBatch(val width: Float, val first: Int, val count: Int)

}