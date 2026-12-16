package space.kscience.visionforge.lwjgl.demo

import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11C
import org.lwjgl.opengl.GLCapabilities
import org.lwjgl.opengl.awt.AWTGLCanvas
import org.lwjgl.opengl.awt.GLData
import java.awt.event.*

// LLM generated code: minimal embedded OpenGL surface for the desktop feasibility prototype.
internal class ClearColorCanvas : AWTGLCanvas(GLData()) {
    private var capabilities: GLCapabilities? = null
    private var previousCapabilities: GLCapabilities? = null
    private var clearRed = 0.12f
    private var clearGreen = 0.18f
    private var clearBlue = 0.28f

    init {
        isFocusable = true
        addComponentListener(object : ComponentAdapter() {
            override fun componentResized(event: ComponentEvent) {
                repaint()
            }
        })
        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(event: MouseEvent) {
                requestFocusInWindow()
                updateColor(event.x, event.y)
                repaint()
            }
        })
        addMouseMotionListener(object : MouseAdapter() {
            override fun mouseMoved(event: MouseEvent) {
                updateColor(event.x, event.y)
                repaint()
            }

            override fun mouseDragged(event: MouseEvent) {
                updateColor(event.x, event.y)
                repaint()
            }
        })
        addMouseWheelListener { event: MouseWheelEvent ->
            clearBlue = (clearBlue + event.preciseWheelRotation.toFloat() * 0.05f).coerceIn(0f, 1f)
            repaint()
        }
    }

    override fun initGL() {
        capabilities = GL.createCapabilities()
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
        capabilities = null
    }

    override fun paintGL() {
        GL11C.glViewport(0, 0, framebufferWidth, framebufferHeight)
        GL11C.glClearColor(clearRed, clearGreen, clearBlue, 1.0f)
        GL11C.glClear(GL11C.GL_COLOR_BUFFER_BIT or GL11C.GL_DEPTH_BUFFER_BIT)
        swapBuffers()
    }

    override fun requestRender() {
        render()
    }

    private fun updateColor(x: Int, y: Int) {
        clearRed = (x.toFloat() / width.coerceAtLeast(1)).coerceIn(0f, 1f)
        clearGreen = (y.toFloat() / height.coerceAtLeast(1)).coerceIn(0f, 1f)
    }
}