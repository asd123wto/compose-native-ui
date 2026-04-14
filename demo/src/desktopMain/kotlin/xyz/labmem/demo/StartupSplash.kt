package xyz.labmem.demo

import org.jetbrains.skia.Data
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import org.jetbrains.skia.svg.SVGPreserveAspectRatio
import org.jetbrains.skia.svg.SVGPreserveAspectRatioAlign
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.GraphicsEnvironment
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.ImageIcon
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JProgressBar
import javax.swing.JWindow
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.Timer

class StartupSplashHandle(
    private val window: JWindow?,
    private val stageLabel: JLabel?,
    private val detailLabel: JLabel?,
    private val percentLabel: JLabel?,
    private val progressBar: JProgressBar?,
    private val spinnerLabel: JLabel?,
    private var animationTimer: Timer?,
) {
    @Volatile
    private var currentProgress: Float = 0f

    fun update(
        stage: String,
        detail: String,
        progress: Float,
    ) {
        val target = window ?: return
        currentProgress = progress.coerceIn(0f, 1f)
        val percent = (currentProgress * 100f).toInt().coerceIn(0, 100)
        val applyUpdate = Runnable {
            if (!target.isDisplayable) return@Runnable
            stageLabel?.text = stage
            detailLabel?.text = detail
            percentLabel?.text = "$percent%"
            progressBar?.isIndeterminate = false
            progressBar?.value = percent
            stageLabel?.repaint()
            detailLabel?.repaint()
            percentLabel?.repaint()
            progressBar?.repaint()
            target.repaint()
        }
        if (SwingUtilities.isEventDispatchThread()) {
            applyUpdate.run()
        } else {
            SwingUtilities.invokeLater(applyUpdate)
        }
    }

    internal fun tickAnimation(spinnerFrame: String) {
        val target = window ?: return
        if (!target.isDisplayable) return
        spinnerLabel?.text = spinnerFrame
        spinnerLabel?.repaint()
        target.repaint()
    }

    fun close() {
        val target = window ?: return
        val action = Runnable {
            animationTimer?.stop()
            target.dispose()
        }
        if (SwingUtilities.isEventDispatchThread()) {
            action.run()
        } else {
            SwingUtilities.invokeLater(action)
        }
    }

    internal fun attachAnimationTimer(timer: Timer) {
        animationTimer = timer
    }
}

internal object StartupSplash {
    private val spinnerFrames = arrayOf("|", "/", "-", "\\")
    private const val LogoResourcePath = "composeResources/try_compose_desktop.generated.resources/drawable/logo_nativeui.svg"

    fun show(): StartupSplashHandle {
        if (GraphicsEnvironment.isHeadless()) {
            return StartupSplashHandle(null, null, null, null, null, null, null)
        }

        var handle: StartupSplashHandle? = null
        SwingUtilities.invokeAndWait {
            handle = createWindow()
        }
        return handle ?: StartupSplashHandle(null, null, null, null, null, null, null)
    }

    private fun createWindow(): StartupSplashHandle {
        val window = JWindow().apply {
            background = Color(0x00, 0x00, 0x00, 0x00)
            isAlwaysOnTop = true
        }

        val spinnerLabel = JLabel(spinnerFrames.first()).apply {
            foreground = Color(0x18, 0x8B, 0x6A)
            font = Font(Font.MONOSPACED, Font.BOLD, 18)
            alignmentX = 0f
        }
        val title = JLabel("NativeUI Desktop").apply {
            horizontalAlignment = SwingConstants.LEFT
            foreground = Color(0x18, 0x1C, 0x23)
            font = Font("Microsoft YaHei UI", Font.BOLD, 22)
            alignmentX = 0f
        }
        val subtitle = textLabel("正在加载项目与图标资源", 12, Color(0x5C, 0x66, 0x73))
        val stage = textLabel("正在启动演示程序", 13, Color(0x18, 0x1C, 0x23))
        val detail = textLabel("正在初始化窗口与资源...", 12, Color(0x7A, 0x85, 0x94))
        val percent = textLabel("0%", 12, Color(0x5C, 0x66, 0x73))

        val progress = JProgressBar(0, 100).apply {
            foreground = Color(0x18, 0x8B, 0x6A)
            background = Color(0xE6, 0xEC, 0xF2)
            border = BorderFactory.createEmptyBorder()
            maximumSize = Dimension(Int.MAX_VALUE, 10)
            preferredSize = Dimension(280, 10)
            minimumSize = Dimension(280, 10)
            alignmentX = 0f
            value = 0
            isStringPainted = false
            isIndeterminate = false
        }

        val logoLabel = JLabel(loadLogoIcon(34)).apply {
            alignmentX = 0f
            verticalAlignment = SwingConstants.CENTER
        }

        val titleRow = JPanel().apply {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.X_AXIS)
            alignmentX = 0f
            add(spinnerLabel)
            add(Box.createRigidArea(Dimension(10, 0)))
            add(logoLabel)
            add(Box.createRigidArea(Dimension(10, 0)))
            add(title)
        }

        val progressRow = JPanel(BorderLayout(10, 0)).apply {
            isOpaque = false
            add(progress, BorderLayout.CENTER)
            add(percent, BorderLayout.EAST)
            alignmentX = 0f
            maximumSize = Dimension(Int.MAX_VALUE, 18)
        }

        val content = JPanel().apply {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            add(titleRow)
            add(Box.createRigidArea(Dimension(0, 8)))
            add(subtitle)
            add(Box.createRigidArea(Dimension(0, 18)))
            add(stage)
            add(Box.createRigidArea(Dimension(0, 12)))
            add(progressRow)
            add(Box.createRigidArea(Dimension(0, 12)))
            add(detail)
        }

        val panel = JPanel(BorderLayout()).apply {
            background = Color(0xFF, 0xFF, 0xFF)
            border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color(0xE0, 0xE6, 0xED), 1),
                BorderFactory.createEmptyBorder(24, 26, 24, 26),
            )
            preferredSize = Dimension(436, 206)
        }
        panel.add(content, BorderLayout.CENTER)

        window.contentPane = panel
        window.pack()
        window.setLocationRelativeTo(null)

        val handle = StartupSplashHandle(
            window = window,
            stageLabel = stage,
            detailLabel = detail,
            percentLabel = percent,
            progressBar = progress,
            spinnerLabel = spinnerLabel,
            animationTimer = null,
        )

        var frameIndex = 0
        val timer = Timer(80) {
            frameIndex = (frameIndex + 1) % spinnerFrames.size
            handle.tickAnimation(spinnerFrames[frameIndex])
        }
        handle.attachAnimationTimer(timer)
        timer.start()
        window.isVisible = true
        return handle
    }

    private fun textLabel(text: String, fontSize: Int, color: Color): JLabel {
        return JLabel(text).apply {
            horizontalAlignment = SwingConstants.LEFT
            foreground = color
            font = Font("Microsoft YaHei UI", Font.PLAIN, fontSize)
            alignmentX = 0f
        }
    }

    private fun loadLogoIcon(size: Int): ImageIcon? {
        return runCatching {
            val stream = StartupSplash::class.java.classLoader.getResourceAsStream(LogoResourcePath) ?: return null
            val svgBytes = stream.use { it.readBytes() }
            val dom = SVGDOM(Data.makeFromBytes(svgBytes))
            val surface = Surface.makeRasterN32Premul(size, size)
            dom.root?.apply {
                width = SVGLength(size.toFloat(), SVGLengthUnit.PX)
                height = SVGLength(size.toFloat(), SVGLengthUnit.PX)
                if (viewBox == null) {
                    viewBox = Rect.makeXYWH(0f, 0f, size.toFloat(), size.toFloat())
                }
                preserveAspectRatio = SVGPreserveAspectRatio(SVGPreserveAspectRatioAlign.NONE)
            }
            dom.render(surface.canvas)
            val pngBytes = surface.makeImageSnapshot().encodeToData(EncodedImageFormat.PNG)?.bytes ?: return null
            val image = ImageIO.read(ByteArrayInputStream(pngBytes)) ?: return null
            ImageIcon(image)
        }.getOrNull()
    }
}
