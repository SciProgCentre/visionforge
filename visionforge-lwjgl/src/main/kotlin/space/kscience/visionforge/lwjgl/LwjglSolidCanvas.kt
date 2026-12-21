package space.kscience.visionforge.lwjgl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.*
import org.lwjgl.opengl.awt.AWTGLCanvas
import org.lwjgl.opengl.awt.GLData
import space.kscience.dataforge.names.Name
import space.kscience.visionforge.solid.Solid
import space.kscience.visionforge.solid.Solids
import java.awt.EventQueue
import java.awt.event.*
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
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
    private val sceneExecutor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "VisionForge LWJGL scene builder").apply { isDaemon = true }
    }.asCoroutineDispatcher()
    private val sceneScope = CoroutineScope(SupervisorJob() + sceneExecutor)
    private val pendingScene = AtomicReference<PendingScene?>(null)
    private val sceneScheduler = SceneBuildScheduler(
        scope = sceneScope,
        build = ::buildScene,
        onResult = { revision, scene ->
            if (!disposed) {
                pendingScene.set(PendingScene(revision, scene))
                requestRenderAsync()
            }
        },
        onFailure = { revision, exception ->
            logger.warning("Could not build LWJGL scene: ${exception.message}")
            notifySceneUpdating(false, revision)
        },
    )
    @Volatile
    private var layerSelection = initialLayerSelection
    private val defaultColor = RgbColor.BLUE
    private var ambientLighting = RgbColor(0f, 0f, 0f)
    private var pointLights: List<PointLightContribution> = emptyList()
    private var vertexCount = 0
    private var transparentDrawItems: List<TransparentDrawItem> = emptyList()
    private var opaqueTriangleBatches: List<OpaqueTriangleDrawBatch> = emptyList()
    @Volatile
    private var pickTriangles: List<PickTriangle> = emptyList()
    @Volatile
    private var pickLineSegments: List<PickLineSegment> = emptyList()
    private var lineBatches: List<LineDrawBatch> = emptyList()
    private var opaqueLineVertexCount = 0
    private val lineWidthRange = BufferUtils.createFloatBuffer(2)
    @Volatile
    private var minLineWidth = 1f
    @Volatile
    private var maxLineWidth = 1f
    @Volatile
    private var disposed = false
    private var previousMouseX = 0
    private var previousMouseY = 0
    private var pressedMouseX = 0
    private var pressedMouseY = 0
    private var leftMousePressed = false
    private var leftMouseDragged = false
    @Volatile
    internal var onVisionSelect: ((Name?) -> Unit)? = null
    @Volatile
    internal var onSceneUpdating: ((Boolean) -> Unit)? = null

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
                if (event.button == MouseEvent.BUTTON1) {
                    pressedMouseX = event.x
                    pressedMouseY = event.y
                    leftMousePressed = true
                    leftMouseDragged = false
                }
            }

            override fun mouseReleased(event: MouseEvent) {
                if (event.button == MouseEvent.BUTTON1 && leftMousePressed) {
                    leftMousePressed = false
                    if (!leftMouseDragged && event.x in 0 until width && event.y in 0 until height) {
                        selectAt(event.x, event.y)
                    }
                }
            }
        })
        addMouseMotionListener(object : MouseAdapter() {
            override fun mouseDragged(event: MouseEvent) {
                val pressDeltaX = (event.x - pressedMouseX).toFloat()
                val pressDeltaY = (event.y - pressedMouseY).toFloat()
                if (leftMousePressed &&
                    pressDeltaX * pressDeltaX + pressDeltaY * pressDeltaY > CLICK_DRAG_THRESHOLD * CLICK_DRAG_THRESHOLD
                ) {
                    leftMouseDragged = true
                }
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
        minLineWidth = lineWidthRange.get(0)
        maxLineWidth = lineWidthRange.get(1)
        scheduleSceneBuild()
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
        scheduleSceneBuild()
        requestRenderAsync()
    }

    internal fun updateLayerSelection(selection: LwjglLayerSelection) {
        if (disposed || layerSelection == selection) return
        layerSelection = selection
        refreshScene()
    }

    internal fun disposeFromCompose() {
        disposed = true
        sceneScheduler.close()
        sceneScope.cancel()
        sceneExecutor.close()
        pendingScene.set(null)
        disposeCanvas()
    }

    override fun paintGL() {
        applyPendingScene()
        val width = framebufferWidth.coerceAtLeast(1)
        val height = framebufferHeight.coerceAtLeast(1)
        GL11C.glViewport(0, 0, width, height)
        GL11C.glClearColor(backgroundColor.red, backgroundColor.green, backgroundColor.blue, 1f)
        GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT or GL11C.GL_DEPTH_BUFFER_BIT)
        GL11C.glDisable(GL11C.GL_BLEND)
        GL11C.glDepthMask(true)
        GL11C.glPolygonMode(GL11C.GL_FRONT_AND_BACK, GL11C.GL_FILL)
        if (vertexCount > 0 && shaderProgram[0] != 0) {
            bindProgram(shaderProgram[0], vertexArray[0], width, height)
            try {
                opaqueTriangleBatches.forEach { batch ->
                    GL11C.glPolygonMode(
                        GL11C.GL_FRONT_AND_BACK,
                        if (batch.wireframe) GL11C.GL_LINE else GL11C.GL_FILL,
                    )
                    GL11C.glDrawArrays(GL11C.GL_TRIANGLES, batch.first, batch.count)
                }
            } finally {
                GL11C.glPolygonMode(GL11C.GL_FRONT_AND_BACK, GL11C.GL_FILL)
                unbindProgram()
            }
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
            try {
                transparentDrawItems.backToFront { item ->
                    camera.depth(item.centerX, item.centerY, item.centerZ)
                }.forEach { item ->
                    val [program, array] = when (item.primitive) {
                        TransparentPrimitive.TRIANGLES -> shaderProgram[0] to transparentVertexArray[0]
                        TransparentPrimitive.LINES -> lineShaderProgram[0] to transparentLineVertexArray[0]
                    }
                    val polygonMode = if (item.primitive == TransparentPrimitive.TRIANGLES && item.wireframe) {
                        GL11C.GL_LINE
                    } else {
                        GL11C.GL_FILL
                    }
                    GL11C.glPolygonMode(GL11C.GL_FRONT_AND_BACK, polygonMode)
                    bindProgram(program, array, width, height)
                    if (item.primitive == TransparentPrimitive.LINES) GL11C.glLineWidth(item.width)
                    val mode = if (item.primitive == TransparentPrimitive.TRIANGLES) {
                        GL11C.GL_TRIANGLES
                    } else {
                        GL11C.GL_LINES
                    }
                    GL11C.glDrawArrays(mode, item.first, item.count)
                    unbindProgram()
                }
            } finally {
                GL11C.glPolygonMode(GL11C.GL_FRONT_AND_BACK, GL11C.GL_FILL)
                GL11C.glDepthMask(true)
                GL11C.glDisable(GL11C.GL_BLEND)
            }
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

    // LLM generated code: prepare snapshots and geometry asynchronously, then apply changed buffers on the GL thread.
    private fun scheduleSceneBuild() {
        if (disposed) return
        notifySceneUpdating(true)
        val snapshot = try {
            solid.snapshotForSceneBuild()
        } catch (exception: Exception) {
            logger.warning("Could not snapshot LWJGL scene; building from the live model: ${exception.message}")
            solid
        }
        sceneScheduler.submit(SceneBuildInput(snapshot, layerSelection))
    }

    private fun buildScene(input: SceneBuildInput): BuiltScene {
        val selectedLayers = input.layers
        val ambient = resolveAmbientLighting(input.snapshot.collectAmbientLights(layerSelection = selectedLayers))
        val lights = input.snapshot.collectPointLights(layerSelection = selectedLayers).take(MAX_POINT_LIGHTS)
        val geometry = SceneGeometryBuilder(defaultColor, minLineWidth, maxLineWidth)
            .build(input.snapshot, selectedLayers)
        return BuiltScene(ambient, lights, geometry)
    }

    private fun applyPendingScene() {
        (val revision, val scene) = pendingScene.getAndSet(null) ?: return
        if (!sceneScheduler.isCurrent(revision)) return

        val geometry = scene.geometry
        ambientLighting = scene.ambientLighting
        pointLights = scene.pointLights
        vertexCount = uploadMesh(geometry.opaqueTriangles, vertexArray, vertexBuffer)
        opaqueTriangleBatches = geometry.opaqueTriangleBatches
        uploadMesh(geometry.transparentTriangles, transparentVertexArray, transparentVertexBuffer)
        opaqueLineVertexCount = uploadMesh(geometry.opaqueLines, lineVertexArray, lineVertexBuffer)
        uploadMesh(geometry.transparentLines, transparentLineVertexArray, transparentLineVertexBuffer)
        lineBatches = geometry.opaqueLineBatches
        transparentDrawItems = geometry.transparentItems
        pickTriangles = geometry.pickTriangles
        pickLineSegments = geometry.pickLineSegments
        notifySceneUpdating(false, revision)
    }

    private fun notifySceneUpdating(isUpdating: Boolean, revision: Long? = null) {
        val notify = {
            if (!disposed && (revision == null || sceneScheduler.isCurrent(revision))) {
                onSceneUpdating?.invoke(isUpdating)
            }
        }
        if (EventQueue.isDispatchThread()) {
            notify()
        } else {
            EventQueue.invokeLater(notify)
        }
    }

    private fun requestRenderAsync() {
        if (EventQueue.isDispatchThread()) {
            requestRender()
        } else {
            EventQueue.invokeLater { if (!disposed) requestRender() }
        }
    }

    private fun selectAt(screenX: Int, screenY: Int) {
        val ray = camera.pickingRay(screenX, screenY, width, height, framebufferWidth, framebufferHeight)
        val hit = ray?.let {
            pickScene(
                ray = it,
                triangles = pickTriangles,
                lineSegments = pickLineSegments,
                nearClip = camera.pickingNearClip,
                farClip = camera.pickingFarClip,
                lineWorldUnitsPerPixel = camera.lineWorldUnitsPerPixel(height),
                framebufferPixelsPerComponentPixel = framebufferHeight.toFloat() / height.coerceAtLeast(1),
            )
        }
        onVisionSelect?.invoke(hit?.selectedName)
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

    private fun createLineProgram() {
        lineShaderProgram[0] = linkProgram(
            vertexSource = """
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
            fragmentSource = """
                #version 150
                in vec4 materialColor;
                out vec4 color;
                void main() {
                    color = materialColor;
                }
            """.trimIndent(),
        )
    }

    private fun createProgram() {
        shaderProgram[0] = linkProgram(
            vertexSource = """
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
            fragmentSource = """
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
    }

    private fun linkProgram(vertexSource: String, fragmentSource: String): Int {
        val vertexShader = compileShader(GL20C.GL_VERTEX_SHADER, vertexSource)
        val fragmentShader = compileShader(GL20C.GL_FRAGMENT_SHADER, fragmentSource)
        val program = GL20C.glCreateProgram()
        GL20C.glAttachShader(program, vertexShader)
        GL20C.glAttachShader(program, fragmentShader)
        GL20C.glBindAttribLocation(program, 0, "position")
        GL20C.glBindAttribLocation(program, 1, "vertexColor")
        GL20C.glLinkProgram(program)
        check(GL20C.glGetProgrami(program, GL20C.GL_LINK_STATUS) == GL11C.GL_TRUE) {
            GL20C.glGetProgramInfoLog(program)
        }
        GL20C.glDeleteShader(vertexShader)
        GL20C.glDeleteShader(fragmentShader)
        return program
    }

    private fun compileShader(type: Int, source: String): Int = GL20C.glCreateShader(type).also { shader ->
        GL20C.glShaderSource(shader, source)
        GL20C.glCompileShader(shader)
        check(GL20C.glGetShaderi(shader, GL20C.GL_COMPILE_STATUS) == GL11C.GL_TRUE) {
            GL20C.glGetShaderInfoLog(shader)
        }
    }

    private companion object {
        const val CLICK_DRAG_THRESHOLD = 4
        const val ALIASED_LINE_WIDTH_RANGE: Int = 0x846E
        const val VERTEX_COMPONENTS = 7
        val logger: Logger = Logger.getLogger(LwjglSolidCanvas::class.java.name)
    }
}

private data class SceneBuildInput(
    val snapshot: Solid,
    val layers: LwjglLayerSelection,
)

private data class BuiltScene(
    val ambientLighting: RgbColor,
    val pointLights: List<PointLightContribution>,
    val geometry: SceneGeometry,
)

private data class PendingScene(val revision: Long, val scene: BuiltScene)

private fun Solid.snapshotForSceneBuild(): Solid {
    val sceneParent = parent
    val visionManager = manager
    val snapshot = if (visionManager != null) {
        visionManager.decodeFromJson(visionManager.encodeToJsonElement(this)) as? Solid
            ?: error("Serialized scene root is not a Solid")
    } else {
        Solids.decodeFromString(Solids.encodeToString(this))
    }
    snapshot.parent = sceneParent
    return snapshot
}