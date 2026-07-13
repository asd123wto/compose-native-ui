package xyz.labmem.compose.nativeui.demo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.compose.resources.Font
import xyz.labmem.compose.nativeui.demo.generated.resources.Res
import xyz.labmem.compose.nativeui.demo.generated.resources.droid_sans_fallback_full

/**
 * 为 Android/Web 文档宿主提供内置 CJK 字体。
 *
 * Skiko/Wasm 的内置默认字体字形有限。字体只保留在 demo 模块，
 * 避免使用 NativeUI 的业务项目被迫携带完整 CJK 字体。
 */
@Composable
internal fun DemoTypography(
    content: @Composable () -> Unit,
) {
    val cjkFont = Font(Res.font.droid_sans_fallback_full)
    val cjkFontFamily = remember(cjkFont) { FontFamily(cjkFont) }
    val baseTypography = MaterialTheme.typography
    val typography = remember(baseTypography, cjkFontFamily) {
        baseTypography.withFontFamily(cjkFontFamily)
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        shapes = MaterialTheme.shapes,
        typography = typography,
    ) {
        ProvideTextStyle(typography.bodyMedium, content)
    }
}

private fun Typography.withFontFamily(fontFamily: FontFamily): Typography {
    return Typography(
        displayLarge = displayLarge.copy(fontFamily = fontFamily),
        displayMedium = displayMedium.copy(fontFamily = fontFamily),
        displaySmall = displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = titleLarge.copy(fontFamily = fontFamily),
        titleMedium = titleMedium.copy(fontFamily = fontFamily),
        titleSmall = titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = bodySmall.copy(fontFamily = fontFamily),
        labelLarge = labelLarge.copy(fontFamily = fontFamily),
        labelMedium = labelMedium.copy(fontFamily = fontFamily),
        labelSmall = labelSmall.copy(fontFamily = fontFamily),
    )
}
