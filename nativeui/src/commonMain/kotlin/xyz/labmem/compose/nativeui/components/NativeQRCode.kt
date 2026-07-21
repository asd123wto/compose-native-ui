package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.*

/**
 * @author ltty
 */
enum class NativeQRCodeErrorCorrectionLevel {
    L,
    M,
    Q,
    H,
}

/**
 * @author ltty
 */
enum class NativeQRCodeType {
    Canvas,
    Svg,
}

internal data class NativeQRCodeMatrix(
    val width: Int,
    val height: Int,
    val modules: BooleanArray,
) {
    operator fun get(x: Int, y: Int): Boolean = modules[y * width + x]

    override fun equals(other: Any?): Boolean {
        return other is NativeQRCodeMatrix &&
            width == other.width &&
            height == other.height &&
            modules.contentEquals(other.modules)
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + modules.contentHashCode()
        return result
    }
}

@Composable
fun NativeQRCode(
    value: String? = null,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    backgroundColor: Color = Color.White,
    iconSrc: String? = null,
    iconSize: Dp = 40.dp,
    iconBackgroundColor: Color = Color.White,
    iconBorderRadius: Dp = 4.dp,
    size: Dp = 100.dp,
    padding: Dp = 12.dp,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel = NativeQRCodeErrorCorrectionLevel.M,
    type: NativeQRCodeType = NativeQRCodeType.Canvas,
    style: NativeQRCodeStyle = NativeQRCodeStyle(),
    interactions: NativeQRCodeInteractions = NativeQRCodeInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.qrCode
    val safeSize = size.coerceAtLeast(1.dp)
    val safePadding = padding.coerceAtLeast(0.dp)
    val qrValue = value ?: "-"
    val matrix = remember(qrValue, errorCorrectionLevel) {
        nativeQRCodeMatrix(qrValue, errorCorrectionLevel)
    }
    val shape = RoundedCornerShape(tokens.borderRadius)
    var iconRasterSize by remember(iconSize) { mutableStateOf(IntSize.Zero) }

    val resolvedIconSrc = iconSrc?.takeIf { it.isNotBlank() && nativeQRCodeIconImageSupported }
    val hasIcon = resolvedIconSrc != null
    val hasCustomization = style != NativeQRCodeStyle() || interactions != NativeQRCodeInteractions()
    NativeFixedCustomizationHost(
        component = "NativeQRCode",
        rootPart = NativeQRCodePart.Root,
        modifier = modifier,
        enabled = hasCustomization,
        resolveInteractions = interactions::resolve,
        stateFactory = { part, hovered, pressed ->
            NativeQRCodePartState(
                part = part,
                state = nativeR6PartState(hovered, pressed),
                type = type,
                errorCorrectionLevel = errorCorrectionLevel,
                hasIcon = hasIcon,
            )
        },
        commonState = NativeQRCodePartState::state,
        resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
        partName = ::nativeInspectionPartName,
        properties = {
            nativeInspectionProperties(
                "type" to nativeInspectionChoice(it.type),
                "errorCorrectionLevel" to nativeInspectionChoice(it.errorCorrectionLevel),
                "hasIcon" to nativeInspectionBoolean(it.hasIcon),
            )
        },
    ) { rootModifier ->
      Box(
        modifier = rootModifier
            .requiredSize(safeSize + safePadding * 2)
            .background(backgroundColor, shape)
            .clip(shape)
            .padding(safePadding),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = partModifier(NativeQRCodePart.Code).requiredSize(safeSize)) {
            drawRect(backgroundColor)
            drawNativeQRCodeMatrix(
                matrix = matrix,
                foreground = color,
                background = backgroundColor,
                crisp = type == NativeQRCodeType.Svg,
            )
        }
        if (resolvedIconSrc != null) {
            val drawIconBackground = type == NativeQRCodeType.Canvas
            val iconShape = RoundedCornerShape(iconBorderRadius.coerceAtLeast(0.dp))
            val iconModifier = partModifier(NativeQRCodePart.Icon)
                .requiredSize(iconSize.coerceAtLeast(1.dp))
                .then(if (drawIconBackground) Modifier.background(iconBackgroundColor, iconShape).clip(iconShape) else Modifier)
                .onSizeChanged { sizePx ->
                    iconRasterSize = IntSize(
                        width = (sizePx.width * 2).coerceAtLeast(1),
                        height = (sizePx.height * 2).coerceAtLeast(1),
                    )
                }
            Box(
                modifier = iconModifier,
                contentAlignment = Alignment.Center,
            ) {
                NativeQRCodeIconImage(
                    src = resolvedIconSrc,
                    modifier = Modifier.requiredSize(iconSize.coerceAtLeast(1.dp)),
                    fillBounds = type == NativeQRCodeType.Svg,
                    rasterSize = iconRasterSize.takeIf { it.width > 0 && it.height > 0 },
                )
            }
        }
      }
    }
}

internal fun nativeQRCodeMatrix(
    value: String,
    errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel,
): NativeQRCodeMatrix {
    val content = value.ifEmpty { "-" }
    return runCatching {
        NativeQRCodeEncoder.encodeText(content, errorCorrectionLevel)
    }.getOrElse {
        NativeQRCodeEncoder.encodeText("-", errorCorrectionLevel)
    }
}

private fun DrawScope.drawNativeQRCodeMatrix(
    matrix: NativeQRCodeMatrix,
    foreground: Color,
    background: Color,
    crisp: Boolean,
) {
    val matrixWidth = matrix.width.coerceAtLeast(1)
    val matrixHeight = matrix.height.coerceAtLeast(1)
    val cellSize = min(size.width / matrixWidth, size.height / matrixHeight)
    val drawSize = min(size.width, size.height)
    val offsetX = (size.width - drawSize) / 2f
    val offsetY = (size.height - drawSize) / 2f
    for (y in 0 until matrixHeight) {
        for (x in 0 until matrixWidth) {
            val moduleColor = if (matrix[x, y]) foreground else background
            val left = if (crisp) x * cellSize else floor(x * cellSize)
            val top = if (crisp) y * cellSize else floor(y * cellSize)
            val right = if (crisp) (x + 1) * cellSize else ceil((x + 1) * cellSize)
            val bottom = if (crisp) (y + 1) * cellSize else ceil((y + 1) * cellSize)
            drawRect(
                color = moduleColor,
                topLeft = Offset(offsetX + left, offsetY + top),
                size = Size(
                    width = max(0f, right - left),
                    height = max(0f, bottom - top),
                ),
            )
        }
    }
}

internal expect val nativeQRCodeIconImageSupported: Boolean

@Composable
internal expect fun NativeQRCodeIconImage(
    src: String,
    modifier: Modifier,
    fillBounds: Boolean,
    rasterSize: IntSize?,
)

/*
 * QR matrix generation is adapted from Project Nayuki's QR Code generator.
 *
 * Copyright (c) Project Nayuki. (MIT License)
 * https://www.nayuki.io/page/qr-code-generator-library
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * The Software is provided "as is", without warranty of any kind, express or implied, including but
 * not limited to the warranties of merchantability, fitness for a particular purpose and
 * noninfringement. In no event shall the authors or copyright holders be liable for any claim,
 * damages or other liability, whether in an action of contract, tort or otherwise, arising from,
 * out of or in connection with the Software or the use or other dealings in the Software.
 */
private object NativeQRCodeEncoder {
    private const val MinVersion = 1
    private const val MaxVersion = 40
    private const val PenaltyN1 = 3
    private const val PenaltyN2 = 3
    private const val PenaltyN3 = 40
    private const val PenaltyN4 = 10

    fun encodeText(text: String, level: NativeQRCodeErrorCorrectionLevel): NativeQRCodeMatrix {
        val data = text.encodeToByteArray()
        var version = MinVersion
        var dataUsedBits = 0
        while (true) {
            val capacityBits = getNumDataCodewords(version, level) * 8
            val usedBits = getByteSegmentBits(data.size, version)
            if (usedBits <= capacityBits) {
                dataUsedBits = usedBits
                break
            }
            if (version >= MaxVersion) error("Data too long")
            version++
        }

        var effectiveLevel = level
        for (candidate in listOf(
            NativeQRCodeErrorCorrectionLevel.M,
            NativeQRCodeErrorCorrectionLevel.Q,
            NativeQRCodeErrorCorrectionLevel.H,
        )) {
            if (dataUsedBits <= getNumDataCodewords(version, candidate) * 8) {
                effectiveLevel = candidate
            }
        }

        val bitBuffer = mutableListOf<Int>()
        appendBits(0x4, 4, bitBuffer)
        appendBits(data.size, byteCharCountBits(version), bitBuffer)
        data.forEach { byte -> appendBits(byte.toInt() and 0xFF, 8, bitBuffer) }

        val dataCapacityBits = getNumDataCodewords(version, effectiveLevel) * 8
        appendBits(0, min(4, dataCapacityBits - bitBuffer.size), bitBuffer)
        appendBits(0, (8 - bitBuffer.size % 8) % 8, bitBuffer)
        var padByte = 0xEC
        while (bitBuffer.size < dataCapacityBits) {
            appendBits(padByte, 8, bitBuffer)
            padByte = padByte xor (0xEC xor 0x11)
        }

        val dataCodewords = IntArray(bitBuffer.size / 8)
        bitBuffer.forEachIndexed { index, bit ->
            dataCodewords[index ushr 3] = dataCodewords[index ushr 3] or (bit shl (7 - (index and 7)))
        }
        return NativeQRCodeSymbol(version, effectiveLevel, dataCodewords).toMatrix()
    }

    private fun getByteSegmentBits(byteCount: Int, version: Int): Int {
        val countBits = byteCharCountBits(version)
        if (byteCount >= (1 shl countBits)) return Int.MAX_VALUE
        return 4 + countBits + byteCount * 8
    }

    private fun byteCharCountBits(version: Int): Int = if (version <= 9) 8 else 16

    private fun appendBits(value: Int, length: Int, buffer: MutableList<Int>) {
        require(length in 0..31)
        require(length == 32 || value ushr length == 0)
        for (index in length - 1 downTo 0) {
            buffer += (value ushr index) and 1
        }
    }

    private class NativeQRCodeSymbol(
        private val version: Int,
        private val errorCorrectionLevel: NativeQRCodeErrorCorrectionLevel,
        dataCodewords: IntArray,
    ) {
        private val size = version * 4 + 17
        private val modules = BooleanArray(size * size)
        private val isFunction = BooleanArray(size * size)
        private var mask = 0

        init {
            drawFunctionPatterns()
            drawCodewords(addEccAndInterleave(dataCodewords))

            var minPenalty = Int.MAX_VALUE
            var selectedMask = 0
            for (candidateMask in 0..7) {
                applyMask(candidateMask)
                drawFormatBits(candidateMask)
                val penalty = getPenaltyScore()
                if (penalty < minPenalty) {
                    minPenalty = penalty
                    selectedMask = candidateMask
                }
                applyMask(candidateMask)
            }
            mask = selectedMask
            applyMask(mask)
            drawFormatBits(mask)
        }

        fun toMatrix(): NativeQRCodeMatrix {
            return NativeQRCodeMatrix(
                width = size,
                height = size,
                modules = modules.copyOf(),
            )
        }

        private operator fun get(x: Int, y: Int): Boolean {
            return x in 0 until size && y in 0 until size && modules[y * size + x]
        }

        private fun set(x: Int, y: Int, dark: Boolean) {
            modules[y * size + x] = dark
        }

        private fun drawFunctionPatterns() {
            for (index in 0 until size) {
                setFunctionModule(6, index, index % 2 == 0)
                setFunctionModule(index, 6, index % 2 == 0)
            }

            drawFinderPattern(3, 3)
            drawFinderPattern(size - 4, 3)
            drawFinderPattern(3, size - 4)

            val alignPositions = getAlignmentPatternPositions()
            for (i in alignPositions.indices) {
                for (j in alignPositions.indices) {
                    val finderCorner =
                        (i == 0 && j == 0) ||
                            (i == 0 && j == alignPositions.lastIndex) ||
                            (i == alignPositions.lastIndex && j == 0)
                    if (!finderCorner) {
                        drawAlignmentPattern(alignPositions[i], alignPositions[j])
                    }
                }
            }

            drawFormatBits(0)
            drawVersion()
        }

        private fun drawFormatBits(mask: Int) {
            val data = (errorCorrectionLevel.formatBits shl 3) or mask
            var remainder = data
            repeat(10) {
                remainder = (remainder shl 1) xor ((remainder ushr 9) * 0x537)
            }
            val bits = ((data shl 10) or remainder) xor 0x5412

            for (index in 0..5) setFunctionModule(8, index, getBit(bits, index))
            setFunctionModule(8, 7, getBit(bits, 6))
            setFunctionModule(8, 8, getBit(bits, 7))
            setFunctionModule(7, 8, getBit(bits, 8))
            for (index in 9 until 15) setFunctionModule(14 - index, 8, getBit(bits, index))

            for (index in 0 until 8) setFunctionModule(size - 1 - index, 8, getBit(bits, index))
            for (index in 8 until 15) setFunctionModule(8, size - 15 + index, getBit(bits, index))
            setFunctionModule(8, size - 8, true)
        }

        private fun drawVersion() {
            if (version < 7) return
            var remainder = version
            repeat(12) {
                remainder = (remainder shl 1) xor ((remainder ushr 11) * 0x1F25)
            }
            val bits = (version shl 12) or remainder
            for (index in 0 until 18) {
                val color = getBit(bits, index)
                val a = size - 11 + index % 3
                val b = index / 3
                setFunctionModule(a, b, color)
                setFunctionModule(b, a, color)
            }
        }

        private fun drawFinderPattern(centerX: Int, centerY: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val distance = max(abs(dx), abs(dy))
                    val x = centerX + dx
                    val y = centerY + dy
                    if (x in 0 until size && y in 0 until size) {
                        setFunctionModule(x, y, distance != 2 && distance != 4)
                    }
                }
            }
        }

        private fun drawAlignmentPattern(centerX: Int, centerY: Int) {
            for (dy in -2..2) {
                for (dx in -2..2) {
                    setFunctionModule(
                        centerX + dx,
                        centerY + dy,
                        max(abs(dx), abs(dy)) != 1,
                    )
                }
            }
        }

        private fun setFunctionModule(x: Int, y: Int, dark: Boolean) {
            set(x, y, dark)
            isFunction[y * size + x] = true
        }

        private fun addEccAndInterleave(data: IntArray): IntArray {
            require(data.size == getNumDataCodewords(version, errorCorrectionLevel))
            val numBlocks = NUM_ERROR_CORRECTION_BLOCKS[errorCorrectionLevel.ordinal][version]
            val blockEccLength = ECC_CODEWORDS_PER_BLOCK[errorCorrectionLevel.ordinal][version]
            val rawCodewords = getNumRawDataModules(version) / 8
            val numShortBlocks = numBlocks - rawCodewords % numBlocks
            val shortBlockLength = rawCodewords / numBlocks

            val blocks = mutableListOf<IntArray>()
            val divisor = reedSolomonComputeDivisor(blockEccLength)
            var dataOffset = 0
            for (blockIndex in 0 until numBlocks) {
                val dataLength = shortBlockLength - blockEccLength + if (blockIndex < numShortBlocks) 0 else 1
                val blockData = data.copyOfRange(dataOffset, dataOffset + dataLength)
                dataOffset += dataLength
                val ecc = reedSolomonComputeRemainder(blockData, divisor)
                val block = IntArray(dataLength + (if (blockIndex < numShortBlocks) 1 else 0) + ecc.size)
                blockData.copyInto(block)
                val eccOffset = if (blockIndex < numShortBlocks) dataLength + 1 else dataLength
                ecc.copyInto(block, destinationOffset = eccOffset)
                blocks += block
            }

            val result = mutableListOf<Int>()
            for (byteIndex in blocks.first().indices) {
                blocks.forEachIndexed { blockIndex, block ->
                    if (byteIndex != shortBlockLength - blockEccLength || blockIndex >= numShortBlocks) {
                        result += block[byteIndex]
                    }
                }
            }
            return result.toIntArray()
        }

        private fun drawCodewords(data: IntArray) {
            require(data.size == getNumRawDataModules(version) / 8)
            var bitIndex = 0
            var right = size - 1
            while (right >= 1) {
                if (right == 6) right = 5
                for (vertical in 0 until size) {
                    for (columnOffset in 0 until 2) {
                        val x = right - columnOffset
                        val upward = ((right + 1) and 2) == 0
                        val y = if (upward) size - 1 - vertical else vertical
                        if (!isFunction[y * size + x] && bitIndex < data.size * 8) {
                            set(x, y, getBit(data[bitIndex ushr 3], 7 - (bitIndex and 7)))
                            bitIndex++
                        }
                    }
                }
                right -= 2
            }
        }

        private fun applyMask(mask: Int) {
            require(mask in 0..7)
            for (y in 0 until size) {
                for (x in 0 until size) {
                    val invert = when (mask) {
                        0 -> (x + y) % 2 == 0
                        1 -> y % 2 == 0
                        2 -> x % 3 == 0
                        3 -> (x + y) % 3 == 0
                        4 -> (x / 3 + y / 2) % 2 == 0
                        5 -> (x * y) % 2 + (x * y) % 3 == 0
                        6 -> ((x * y) % 2 + (x * y) % 3) % 2 == 0
                        else -> ((x + y) % 2 + (x * y) % 3) % 2 == 0
                    }
                    if (!isFunction[y * size + x] && invert) {
                        set(x, y, !this[x, y])
                    }
                }
            }
        }

        private fun getPenaltyScore(): Int {
            var result = 0

            for (y in 0 until size) {
                var runColor = false
                var runLength = 0
                val runHistory = IntArray(7)
                for (x in 0 until size) {
                    if (this[x, y] == runColor) {
                        runLength++
                        if (runLength == 5) result += PenaltyN1 else if (runLength > 5) result++
                    } else {
                        finderPenaltyAddHistory(runLength, runHistory)
                        if (!runColor) result += finderPenaltyCountPatterns(runHistory) * PenaltyN3
                        runColor = this[x, y]
                        runLength = 1
                    }
                }
                result += finderPenaltyTerminateAndCount(runColor, runLength, runHistory) * PenaltyN3
            }

            for (x in 0 until size) {
                var runColor = false
                var runLength = 0
                val runHistory = IntArray(7)
                for (y in 0 until size) {
                    if (this[x, y] == runColor) {
                        runLength++
                        if (runLength == 5) result += PenaltyN1 else if (runLength > 5) result++
                    } else {
                        finderPenaltyAddHistory(runLength, runHistory)
                        if (!runColor) result += finderPenaltyCountPatterns(runHistory) * PenaltyN3
                        runColor = this[x, y]
                        runLength = 1
                    }
                }
                result += finderPenaltyTerminateAndCount(runColor, runLength, runHistory) * PenaltyN3
            }

            for (y in 0 until size - 1) {
                for (x in 0 until size - 1) {
                    val color = this[x, y]
                    if (color == this[x + 1, y] && color == this[x, y + 1] && color == this[x + 1, y + 1]) {
                        result += PenaltyN2
                    }
                }
            }

            val dark = modules.count { it }
            val total = size * size
            val k = (ceil(abs(dark * 20.0 - total * 10.0) / total).toInt() - 1).coerceAtLeast(0)
            result += k * PenaltyN4
            return result
        }

        private fun getAlignmentPatternPositions(): IntArray {
            if (version == 1) return intArrayOf()
            val numAlign = version / 7 + 2
            val step = if (version == 32) {
                26
            } else {
                val denominator = numAlign * 2 - 2
                ((version * 4 + 4 + denominator - 1) / denominator) * 2
            }
            val result = mutableListOf(6)
            var position = size - 7
            while (result.size < numAlign) {
                result.add(1, position)
                position -= step
            }
            return result.toIntArray()
        }

        private fun finderPenaltyCountPatterns(runHistory: IntArray): Int {
            val n = runHistory[1]
            val core = n > 0 &&
                runHistory[2] == n &&
                runHistory[3] == n * 3 &&
                runHistory[4] == n &&
                runHistory[5] == n
            return (if (core && runHistory[0] >= n * 4 && runHistory[6] >= n) 1 else 0) +
                (if (core && runHistory[6] >= n * 4 && runHistory[0] >= n) 1 else 0)
        }

        private fun finderPenaltyTerminateAndCount(
            currentRunColor: Boolean,
            currentRunLength: Int,
            runHistory: IntArray,
        ): Int {
            var length = currentRunLength
            if (currentRunColor) {
                finderPenaltyAddHistory(length, runHistory)
                length = 0
            }
            length += size
            finderPenaltyAddHistory(length, runHistory)
            return finderPenaltyCountPatterns(runHistory)
        }

        private fun finderPenaltyAddHistory(currentRunLength: Int, runHistory: IntArray) {
            var length = currentRunLength
            if (runHistory[0] == 0) length += size
            for (index in runHistory.lastIndex downTo 1) {
                runHistory[index] = runHistory[index - 1]
            }
            runHistory[0] = length
        }
    }

    private val NativeQRCodeErrorCorrectionLevel.formatBits: Int
        get() = when (this) {
            NativeQRCodeErrorCorrectionLevel.L -> 1
            NativeQRCodeErrorCorrectionLevel.M -> 0
            NativeQRCodeErrorCorrectionLevel.Q -> 3
            NativeQRCodeErrorCorrectionLevel.H -> 2
        }

    private fun getNumRawDataModules(version: Int): Int {
        require(version in MinVersion..MaxVersion)
        var result = (16 * version + 128) * version + 64
        if (version >= 2) {
            val numAlign = version / 7 + 2
            result -= (25 * numAlign - 10) * numAlign - 55
            if (version >= 7) result -= 36
        }
        return result
    }

    private fun getNumDataCodewords(
        version: Int,
        level: NativeQRCodeErrorCorrectionLevel,
    ): Int {
        return getNumRawDataModules(version) / 8 -
            ECC_CODEWORDS_PER_BLOCK[level.ordinal][version] *
            NUM_ERROR_CORRECTION_BLOCKS[level.ordinal][version]
    }

    private fun reedSolomonComputeDivisor(degree: Int): IntArray {
        require(degree in 1..255)
        val result = IntArray(degree)
        result[degree - 1] = 1
        var root = 1
        repeat(degree) {
            for (index in result.indices) {
                result[index] = reedSolomonMultiply(result[index], root)
                if (index + 1 < result.size) {
                    result[index] = result[index] xor result[index + 1]
                }
            }
            root = reedSolomonMultiply(root, 0x02)
        }
        return result
    }

    private fun reedSolomonComputeRemainder(
        data: IntArray,
        divisor: IntArray,
    ): IntArray {
        val result = IntArray(divisor.size)
        data.forEach { byte ->
            val factor = byte xor result[0]
            for (index in 0 until result.lastIndex) {
                result[index] = result[index + 1]
            }
            result[result.lastIndex] = 0
            divisor.forEachIndexed { index, coefficient ->
                result[index] = result[index] xor reedSolomonMultiply(coefficient, factor)
            }
        }
        return result
    }

    private fun reedSolomonMultiply(x: Int, y: Int): Int {
        require(x ushr 8 == 0 && y ushr 8 == 0)
        var z = 0
        for (index in 7 downTo 0) {
            z = (z shl 1) xor ((z ushr 7) * 0x11D)
            z = z xor (((y ushr index) and 1) * x)
        }
        return z and 0xFF
    }

    private fun getBit(value: Int, index: Int): Boolean = ((value ushr index) and 1) != 0

    private val ECC_CODEWORDS_PER_BLOCK = arrayOf(
        intArrayOf(-1, 7, 10, 15, 20, 26, 18, 20, 24, 30, 18, 20, 24, 26, 30, 22, 24, 28, 30, 28, 28, 28, 28, 30, 30, 26, 28, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30),
        intArrayOf(-1, 10, 16, 26, 18, 24, 16, 18, 22, 22, 26, 30, 22, 22, 24, 24, 28, 28, 26, 26, 26, 26, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28, 28),
        intArrayOf(-1, 13, 22, 18, 26, 18, 24, 18, 22, 20, 24, 28, 26, 24, 20, 30, 24, 28, 28, 26, 30, 28, 30, 30, 30, 30, 28, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30),
        intArrayOf(-1, 17, 28, 22, 16, 22, 28, 26, 26, 24, 28, 24, 28, 22, 24, 24, 30, 28, 28, 26, 28, 30, 24, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30, 30),
    )

    private val NUM_ERROR_CORRECTION_BLOCKS = arrayOf(
        intArrayOf(-1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 4, 4, 4, 4, 4, 6, 6, 6, 6, 7, 8, 8, 9, 9, 10, 12, 12, 12, 13, 14, 15, 16, 17, 18, 19, 19, 20, 21, 22, 24, 25),
        intArrayOf(-1, 1, 1, 1, 2, 2, 4, 4, 4, 5, 5, 5, 8, 9, 9, 10, 10, 11, 13, 14, 16, 17, 17, 18, 20, 21, 23, 25, 26, 28, 29, 31, 33, 35, 37, 38, 40, 43, 45, 47, 49),
        intArrayOf(-1, 1, 1, 2, 2, 4, 4, 6, 6, 8, 8, 8, 10, 12, 16, 12, 17, 16, 18, 21, 20, 23, 23, 25, 27, 29, 34, 34, 35, 38, 40, 43, 45, 48, 51, 53, 56, 59, 62, 65, 68),
        intArrayOf(-1, 1, 1, 2, 4, 4, 4, 5, 6, 8, 8, 11, 11, 16, 16, 18, 16, 19, 21, 25, 25, 25, 34, 30, 32, 35, 37, 40, 42, 45, 48, 51, 54, 57, 60, 63, 66, 70, 74, 77, 81),
    )
}
