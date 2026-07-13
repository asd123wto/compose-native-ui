package xyz.labmem.compose.nativeui.demo

import org.jetbrains.skia.Data
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.svg.SVGDOM
import org.jetbrains.skia.svg.SVGLength
import org.jetbrains.skia.svg.SVGLengthUnit
import org.jetbrains.skia.svg.SVGPreserveAspectRatio
import org.jetbrains.skia.svg.SVGPreserveAspectRatioAlign
import java.awt.BasicStroke
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GraphicsEnvironment
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.ImageIcon
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JWindow
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class StartupSplashHandle internal constructor(
    private val window: JWindow?,
    private val stageLabel: JLabel?,
    private val detailLabel: JLabel?,
    private val percentLabel: JLabel?,
    private val progressBar: StartupProgressBar?,
    private val spinner: StartupSpinner?,
    private val animationExecutor: ScheduledExecutorService?,
) : DemoStartupHandle {
    @Volatile
    private var currentProgress: Float = 0f
    @Volatile
    private var currentAngle: Float = 0f

    override fun update(
        stage: String,
        detail: String,
        progress: Float,
    ) {
        val target = window ?: return
        currentProgress = progress.coerceIn(0f, 1f)
        val percent = (currentProgress * 100f).roundToInt().coerceIn(0, 100)
        val applyUpdate = Runnable {
            if (!target.isDisplayable) return@Runnable
            stageLabel?.text = stage
            detailLabel?.text = detail
            percentLabel?.text = "$percent%"
            progressBar?.progress = currentProgress
            stageLabel?.repaint()
            detailLabel?.repaint()
            percentLabel?.repaint()
            target.repaint()
        }
        if (SwingUtilities.isEventDispatchThread()) {
            applyUpdate.run()
        } else {
            SwingUtilities.invokeLater(applyUpdate)
        }
    }

    internal fun tickAnimation(angle: Float) {
        val target = window ?: return
        if (!target.isDisplayable) return
        spinner?.apply {
            this.angle = angle
            if (width > 0 && height > 0) {
                paintImmediately(0, 0, width, height)
            } else {
                repaint()
            }
        }
    }

    override fun close() {
        val target = window ?: return
        val action = Runnable {
            animationExecutor?.shutdownNow()
            target.dispose()
        }
        if (SwingUtilities.isEventDispatchThread()) {
            action.run()
        } else {
            SwingUtilities.invokeLater(action)
        }
    }

    internal fun startAnimation() {
        val target = window ?: return
        val executor = animationExecutor ?: return
        executor.scheduleAtFixedRate(
            {
                if (!target.isDisplayable) {
                    executor.shutdown()
                    return@scheduleAtFixedRate
                }
                currentAngle = (currentAngle + 12f) % 360f
                SwingUtilities.invokeLater {
                    tickAnimation(currentAngle)
                }
            },
            0L,
            32L,
            TimeUnit.MILLISECONDS,
        )
    }
}

internal object StartupSplash {
    private const val LogoResourcePath = "composeResources/xyz.labmem.compose.nativeui.generated.resources/drawable/logo_nativeui.svg"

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
            background = Transparent
            isAlwaysOnTop = true
        }

        val spinner = StartupSpinner().apply {
            alignmentX = 0f
            preferredSize = Dimension(24, 24)
            minimumSize = preferredSize
            maximumSize = preferredSize
        }
        val logoLabel = JLabel(loadLogoIcon(38)).apply {
            alignmentX = 0f
            verticalAlignment = SwingConstants.CENTER
        }
        val title = textLabel("NativeUI Desktop", 22, TextStrong, Font.BOLD)
        val subtitle = textLabel("正在加载项目、图标与语言资源", 12, TextMuted)
        val stage = textLabel("正在启动演示程序", 14, TextStrong, Font.BOLD)
        val detail = textLabel("正在初始化窗口与资源...", 12, TextSubtle)
        val percent = textLabel("0%", 12, TextMuted, Font.BOLD)
        val progress = StartupProgressBar().apply {
            alignmentX = 0f
            preferredSize = Dimension(340, 8)
            minimumSize = Dimension(340, 8)
            maximumSize = Dimension(Int.MAX_VALUE, 8)
        }

        val titleColumn = JPanel().apply {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            alignmentX = 0f
            add(title)
            add(Box.createRigidArea(Dimension(0, 4)))
            add(subtitle)
        }

        val brandRow = JPanel().apply {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.X_AXIS)
            alignmentX = 0f
            add(logoLabel)
            add(Box.createRigidArea(Dimension(12, 0)))
            add(titleColumn)
            add(Box.createHorizontalGlue())
            add(spinner)
        }

        val progressRow = JPanel(BorderLayout(12, 0)).apply {
            isOpaque = false
            alignmentX = 0f
            maximumSize = Dimension(Int.MAX_VALUE, 18)
            add(progress, BorderLayout.CENTER)
            add(percent, BorderLayout.EAST)
        }

        val content = JPanel().apply {
            isOpaque = false
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            border = BorderFactory.createEmptyBorder(26, 28, 24, 28)
            add(brandRow)
            add(Box.createRigidArea(Dimension(0, 26)))
            add(stage)
            add(Box.createRigidArea(Dimension(0, 12)))
            add(progressRow)
            add(Box.createRigidArea(Dimension(0, 12)))
            add(detail)
        }

        val panel = StartupCardPanel().apply {
            layout = BorderLayout()
            preferredSize = Dimension(472, 226)
            add(content, BorderLayout.CENTER)
        }

        window.contentPane = panel
        window.pack()
        window.setLocationRelativeTo(null)

        val handle = StartupSplashHandle(
            window = window,
            stageLabel = stage,
            detailLabel = detail,
            percentLabel = percent,
            progressBar = progress,
            spinner = spinner,
            animationExecutor = Executors.newSingleThreadScheduledExecutor { runnable ->
                Thread(runnable, "nativeui-startup-spinner").apply {
                    isDaemon = true
                }
            },
        )

        handle.startAnimation()
        window.isVisible = true
        return handle
    }

    private fun textLabel(
        text: String,
        fontSize: Int,
        color: Color,
        style: Int = Font.PLAIN,
    ): JLabel {
        return JLabel(text).apply {
            horizontalAlignment = SwingConstants.LEFT
            foreground = color
            font = Font("Microsoft YaHei UI", style, fontSize)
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

private class StartupCardPanel : JPanel() {
    override fun paintComponent(graphics: Graphics) {
        val g = graphics.create() as Graphics2D
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val width = width - 1
        val height = height - 1
        g.color = CardBackground
        g.fill(RoundRectangle2D.Float(0f, 0f, width.toFloat(), height.toFloat(), 18f, 18f))
        g.color = CardBorder
        g.stroke = BasicStroke(1f)
        g.draw(RoundRectangle2D.Float(0.5f, 0.5f, width - 0.5f, height - 0.5f, 18f, 18f))
        g.dispose()
        super.paintComponent(graphics)
    }

    init {
        isOpaque = false
    }
}

class StartupProgressBar : JComponent() {
    var progress: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            repaint()
        }

    override fun paintComponent(graphics: Graphics) {
        val g = graphics.create() as Graphics2D
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val arc = height.toFloat()
        g.color = ProgressTrack
        g.fill(RoundRectangle2D.Float(0f, 0f, width.toFloat(), height.toFloat(), arc, arc))
        val fillWidth = (width * progress).coerceAtLeast(if (progress > 0f) height.toFloat() else 0f)
        if (fillWidth > 0f) {
            g.color = Accent
            g.fill(RoundRectangle2D.Float(0f, 0f, fillWidth, height.toFloat(), arc, arc))
        }
        g.dispose()
    }
}

class StartupSpinner : JComponent() {
    var angle: Float = 0f
        set(value) {
            field = value
            repaint()
        }

    override fun paintComponent(graphics: Graphics) {
        val g = graphics.create() as Graphics2D
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val strokeWidth = 2.4f
        val inset = 4
        g.stroke = BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g.color = ProgressTrack
        g.drawArc(inset, inset, width - inset * 2, height - inset * 2, 0, 360)
        g.color = Accent
        g.drawArc(inset, inset, width - inset * 2, height - inset * 2, angle.roundToInt(), 92)
        g.dispose()
    }
}

private val Transparent = Color(0, 0, 0, 0)
private val CardBackground = Color(255, 255, 255)
private val CardBorder = Color(224, 230, 237)
private val TextStrong = Color(24, 28, 35)
private val TextMuted = Color(92, 102, 115)
private val TextSubtle = Color(122, 133, 148)
private val Accent = Color(24, 160, 88)
private val ProgressTrack = Color(230, 238, 244)
