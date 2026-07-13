package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.labmem.compose.nativeui.components.nativeQRCodeToPngBytes
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Image
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.io.File
import java.net.URI
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.imageio.ImageIO
import javax.swing.JOptionPane

private val DemoDesktopZone: ZoneId = ZoneId.systemDefault()

internal actual fun demoCurrentTimeMillis(): Long = System.currentTimeMillis()

internal actual fun demoToday(): DemoDate = LocalDate.now(DemoDesktopZone).toDemoDate()

internal actual fun demoDateFromTimestamp(timestamp: Long): DemoDate {
    return Instant.ofEpochMilli(timestamp).atZone(DemoDesktopZone).toLocalDate().toDemoDate()
}

internal actual fun demoDateStartOfDayTimestamp(date: DemoDate): Long {
    return LocalDate.of(date.year, date.month, date.dayOfMonth)
        .atStartOfDay(DemoDesktopZone)
        .toInstant()
        .toEpochMilli()
}

internal actual suspend fun demoCopyImageToClipboard(source: String): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val image = demoDesktopReadImage(source) ?: error("Image is not readable")
        Toolkit.getDefaultToolkit().systemClipboard.setContents(DemoImageTransferable(image), null)
    }.isSuccess
}

internal actual suspend fun demoSaveQrCodePng(value: String): Boolean = withContext(Dispatchers.IO) {
    val target = demoChooseQrCodeSaveFile() ?: return@withContext false
    runCatching {
        target.parentFile?.mkdirs()
        target.writeBytes(nativeQRCodeToPngBytes(value = value, size = 100, padding = 12))
    }.isSuccess
}

internal actual fun demoShowBlockingAlert(message: String): Boolean {
    JOptionPane.showMessageDialog(null, message)
    return true
}

internal actual suspend fun demoAwaitUiFrame() {
    withFrameNanos { }
}

private fun LocalDate.toDemoDate(): DemoDate = DemoDate(year, monthValue, dayOfMonth)

private fun demoDesktopReadImage(source: String): Image? = when {
    source.startsWith("file:", ignoreCase = true) -> ImageIO.read(File(URI(source)))
    source.startsWith("http://", ignoreCase = true) || source.startsWith("https://", ignoreCase = true) -> {
        ImageIO.read(URI(source).toURL())
    }
    else -> ImageIO.read(File(source))
}

private class DemoImageTransferable(
    private val image: Image,
) : Transferable {
    override fun getTransferDataFlavors(): Array<DataFlavor> = arrayOf(DataFlavor.imageFlavor)

    override fun isDataFlavorSupported(flavor: DataFlavor?): Boolean = flavor == DataFlavor.imageFlavor

    override fun getTransferData(flavor: DataFlavor?): Any {
        if (!isDataFlavorSupported(flavor)) throw UnsupportedFlavorException(flavor)
        return image
    }
}

private fun demoChooseQrCodeSaveFile(): File? {
    val dialog = FileDialog(null as Frame?, "Save QR Code", FileDialog.SAVE).apply {
        file = "QRCode.png"
    }
    return try {
        dialog.isVisible = true
        dialog.file?.let { name ->
            val selected = File(dialog.directory, name)
            if (selected.extension.equals("png", ignoreCase = true)) selected
            else File(selected.parentFile, "${selected.name}.png")
        }
    } finally {
        dialog.dispose()
    }
}
