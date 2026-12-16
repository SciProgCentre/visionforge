package space.kscience.visionforge.lwjgl

import org.lwjgl.BufferUtils
import org.lwjgl.opengl.*
import org.lwjgl.opengl.awt.AWTGLCanvas
import org.lwjgl.opengl.awt.GLData
import space.kscience.dataforge.meta.boolean
import space.kscience.kmath.geometry.euclidean3d.Float32Vector3D
import space.kscience.visionforge.Vision
import space.kscience.visionforge.solid.*
import java.awt.EventQueue
import java.awt.event.*
import java.nio.FloatBuffer
import java.util.logging.Logger

// LLM generated code: experimental OpenGL preview for triangle meshes and polyline solids with orbit-camera controls.
internal class LwjglSolidCanvas(private val solid: Solid, cameraOptions: LwjglCameraOptions) : AWTGLCanvas(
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
    private val lineVertexArray = intArrayOf(0)
    private val lineVertexBuffer = intArrayOf(0)
    private val lineShaderProgram = intArrayOf(0)
    private val camera = OrbitCamera(cameraOptions)
    private val defaultColor = RgbColor.BLUE
    private var vertexCount = 0
    private var lineBatches: List<LineDrawBatch> = emptyList()
    private var lineVertexCount = 0
    private val lineWidthRange = BufferUtils.createFloatBuffer(2)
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
            if (lineShaderProgram[0] != 0) GL20C.glDeleteProgram(lineShaderProgram[0])
            if (lineVertexBuffer[0] != 0) GL15C.glDeleteBuffers(lineVertexBuffer[0])
            if (lineVertexArray[0] != 0) GL30C.glDeleteVertexArrays(lineVertexArray[0])
        } finally {
            shaderProgram[0] = 0
            vertexBuffer[0] = 0
            vertexArray[0] = 0
            lineShaderProgram[0] = 0
            lineVertexBuffer[0] = 0
            lineVertexArray[0] = 0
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
        GL11C.glClearColor(0.08f, 0.09f, 0.12f, 1f)
        GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT or GL11C.GL_DEPTH_BUFFER_BIT)
        if (vertexCount > 0 && shaderProgram[0] != 0) {
            GL20C.glUseProgram(shaderProgram[0])
            GL30C.glBindVertexArray(vertexArray[0])
            val matrix = BufferUtils.createFloatBuffer(16).put(camera.viewProjectionMatrix(width, height)).flip()
            GL20C.glUniformMatrix4fv(
                GL20C.glGetUniformLocation(shaderProgram[0], "viewProjection"),
                false,
                matrix,
            )
            GL11C.glDrawArrays(GL11C.GL_TRIANGLES, 0, vertexCount)
            GL30C.glBindVertexArray(0)
            GL20C.glUseProgram(0)
        }
        if (lineVertexCount > 0 && lineShaderProgram[0] != 0) {
            GL20C.glUseProgram(lineShaderProgram[0])
            GL30C.glBindVertexArray(lineVertexArray[0])
            val matrix = BufferUtils.createFloatBuffer(16).put(camera.viewProjectionMatrix(width, height)).flip()
            GL20C.glUniformMatrix4fv(
                GL20C.glGetUniformLocation(lineShaderProgram[0], "viewProjection"),
                false,
                matrix,
            )
            lineBatches.forEach { batch ->
                GL11C.glLineWidth(batch.width)
                GL11C.glDrawArrays(GL11C.GL_LINES, batch.first, batch.count)
            }
            GL30C.glBindVertexArray(0)
            GL20C.glUseProgram(0)
        }
        swapBuffers()
    }

    override fun requestRender() {
        render()
    }

    private fun rebuildScene() {
        val triangles = ArrayList<Float>()
        val linesByWidth = LinkedHashMap<Float, MutableList<Float>>()
        visit(solid, "root", emptyList(), true, triangles, linesByWidth)
        vertexCount = triangles.size / 6
        if (vertexCount == 0) {
            if (vertexBuffer[0] != 0) {
                GL30C.glBindVertexArray(vertexArray[0])
                GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, vertexBuffer[0])
                GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, 0L, GL15C.GL_STATIC_DRAW)
                GL30C.glBindVertexArray(0)
            }
        } else {
            val buffer: FloatBuffer = BufferUtils.createFloatBuffer(triangles.size)
            triangles.forEach(buffer::put)
            buffer.flip()

            if (vertexArray[0] == 0) vertexArray[0] = GL30C.glGenVertexArrays()
            if (vertexBuffer[0] == 0) vertexBuffer[0] = GL15C.glGenBuffers()
            GL30C.glBindVertexArray(vertexArray[0])
            GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, vertexBuffer[0])
            GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, buffer, GL15C.GL_STATIC_DRAW)
            val stride = 6 * Float.SIZE_BYTES
            GL20C.glVertexAttribPointer(0, 3, GL11C.GL_FLOAT, false, stride, 0L)
            GL20C.glEnableVertexAttribArray(0)
            GL20C.glVertexAttribPointer(1, 3, GL11C.GL_FLOAT, false, stride, (3 * Float.SIZE_BYTES).toLong())
            GL20C.glEnableVertexAttribArray(1)
            GL30C.glBindVertexArray(0)
        }

        val lineVertices = ArrayList<Float>()
        lineBatches = linesByWidth.mapNotNull { (width, vertices) ->
            if (vertices.isEmpty()) return@mapNotNull null
            val first = lineVertices.size / 6
            lineVertices.addAll(vertices)
            LineDrawBatch(width, first, vertices.size / 6)
        }
        lineVertexCount = lineVertices.size / 6
        if (lineVertexCount == 0) {
            if (lineVertexBuffer[0] != 0) {
                GL30C.glBindVertexArray(lineVertexArray[0])
                GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, lineVertexBuffer[0])
                GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, 0L, GL15C.GL_STATIC_DRAW)
                GL30C.glBindVertexArray(0)
            }
            return
        }

        val lineBuffer = BufferUtils.createFloatBuffer(lineVertices.size)
        lineVertices.forEach(lineBuffer::put)
        lineBuffer.flip()
        if (lineVertexArray[0] == 0) lineVertexArray[0] = GL30C.glGenVertexArrays()
        if (lineVertexBuffer[0] == 0) lineVertexBuffer[0] = GL15C.glGenBuffers()
        GL30C.glBindVertexArray(lineVertexArray[0])
        GL15C.glBindBuffer(GL15C.GL_ARRAY_BUFFER, lineVertexBuffer[0])
        GL15C.glBufferData(GL15C.GL_ARRAY_BUFFER, lineBuffer, GL15C.GL_STATIC_DRAW)
        val lineStride = 6 * Float.SIZE_BYTES
        GL20C.glVertexAttribPointer(0, 3, GL11C.GL_FLOAT, false, lineStride, 0L)
        GL20C.glEnableVertexAttribArray(0)
        GL20C.glVertexAttribPointer(1, 3, GL11C.GL_FLOAT, false, lineStride, (3 * Float.SIZE_BYTES).toLong())
        GL20C.glEnableVertexAttribArray(1)
        GL30C.glBindVertexArray(0)
    }

    private fun visit(
        node: Solid,
        path: String,
        parentTransforms: List<Transform>,
        parentVisible: Boolean,
        output: MutableList<Float>,
        lineOutput: MutableMap<Float, MutableList<Float>>,
    ) {
        if (node.ignore == true) return
        val visible = parentVisible && node.readProperty(Vision.VISIBLE_KEY, inherited = true).boolean != false
        if (!visible) return
        val transforms = parentTransforms + Transform.from(node)
        val colorResolution = node.resolveMaterialColor(defaultColor)
        if (colorResolution.usedFallback) {
            logger.warning("Invalid material color at $path; using the default blue")
        }
        val color = colorResolution.color
        when (node) {
            is SolidGroup -> node.visions.forEach { (name, child) ->
                visit(child, "$path/$name", transforms, visible, output, lineOutput)
            }
            is GeometrySolid -> try {
                val mesh = node.toTriangleMesh()
                for (index in mesh.vertices.indices step 3) {
                    val point = transforms.asReversed().fold(
                        Float32Vector3D(mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2]),
                    ) { current, transform -> transform.apply(current) }
                    output.add(point.x)
                    output.add(point.y)
                    output.add(point.z)
                    output.add(color.red)
                    output.add(color.green)
                    output.add(color.blue)
                }
            } catch (exception: Exception) {
                logger.warning("Could not build ${node::class.simpleName} at $path: ${exception.message}")
            }
            is PolyLine -> {
                val mesh = node.toLineMesh()
                val minWidth = lineWidthRange.get(0)
                val maxWidth = lineWidthRange.get(1)
                val requestedWidth = node.thickness.toFloat().takeIf(Float::isFinite) ?: 1f
                val width = requestedWidth.coerceIn(minWidth, maxWidth)
                val lineVertices = lineOutput.getOrPut(width) { ArrayList() }
                for (index in mesh.vertices.indices step 3) {
                    val point = transforms.asReversed().fold(
                        Float32Vector3D(mesh.vertices[index], mesh.vertices[index + 1], mesh.vertices[index + 2]),
                    ) { current, transform -> transform.apply(current) }
                    lineVertices.add(point.x)
                    lineVertices.add(point.y)
                    lineVertices.add(point.z)
                    lineVertices.add(color.red)
                    lineVertices.add(color.green)
                    lineVertices.add(color.blue)
                }
            }
            else -> logger.warning("Unsupported solid ${node::class.simpleName} at $path")
        }
    }

    private fun createLineProgram() {
        val vertexShader = compileShader(
            GL20C.GL_VERTEX_SHADER,
            """
                #version 150
                in vec3 position;
                in vec3 vertexColor;
                uniform mat4 viewProjection;
                out vec3 materialColor;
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
                in vec3 materialColor;
                out vec4 color;
                void main() {
                    color = vec4(materialColor, 1.0);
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
                in vec3 vertexColor;
                uniform mat4 viewProjection;
                out vec3 worldPosition;
                out vec3 materialColor;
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
                in vec3 materialColor;
                out vec4 color;
                void main() {
                    vec3 normal = normalize(cross(dFdx(worldPosition), dFdy(worldPosition)));
                    vec3 lightDirection = normalize(vec3(-0.4, 0.7, 0.6));
                    float diffuse = 0.25 + 0.75 * abs(dot(normal, lightDirection));
                    color = vec4(materialColor * diffuse, 1.0);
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

    private data class Transform(
        val position: Float32Vector3D,
        val rotation: Float32Vector3D,
        val scale: Float32Vector3D,
    ) {
        fun apply(point: Float32Vector3D): Float32Vector3D {
            var scaledX = point.x * scale.x
            var scaledY = point.y * scale.y
            var scaledZ = point.z * scale.z
            val cosX = kotlin.math.cos(rotation.x)
            val sinX = kotlin.math.sin(rotation.x)
            val cosY = kotlin.math.cos(rotation.y)
            val sinY = kotlin.math.sin(rotation.y)
            val cosZ = kotlin.math.cos(rotation.z)
            val sinZ = kotlin.math.sin(rotation.z)
            val rotatedY = scaledY * cosX - scaledZ * sinX
            val rotatedZ = scaledY * sinX + scaledZ * cosX
            scaledY = rotatedY
            scaledZ = rotatedZ
            val rotatedX = scaledX * cosY + scaledZ * sinY
            val rotatedY2 = -scaledX * sinY + scaledZ * cosY
            scaledX = rotatedX
            scaledZ = rotatedY2
            val rotatedX2 = scaledX * cosZ - scaledY * sinZ
            val rotatedY3 = scaledX * sinZ + scaledY * cosZ
            return Float32Vector3D(
                rotatedX2 + position.x,
                rotatedY3 + position.y,
                scaledZ + position.z,
            )
        }

        companion object {
            fun from(solid: Solid): Transform {
                val position = solid.position ?: Float32Vector3D(solid.x.toFloat(), solid.y.toFloat(), solid.z.toFloat())
                val rotation = solid.rotation ?: Float32Vector3D(
                    solid.rotationX.toFloat(),
                    solid.rotationY.toFloat(),
                    solid.rotationZ.toFloat(),
                )
                val scale = solid.scale ?: Float32Vector3D(
                    solid.scaleX.toFloat(),
                    solid.scaleY.toFloat(),
                    solid.scaleZ.toFloat(),
                )
                return Transform(position, rotation, scale)
            }
        }
    }
}