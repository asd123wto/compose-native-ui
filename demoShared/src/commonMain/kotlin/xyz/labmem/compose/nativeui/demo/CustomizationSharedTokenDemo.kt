package xyz.labmem.compose.nativeui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.theme.*

@Composable
internal fun CustomizationScopedTokenDemo(
    content: @Composable ColumnScope.() -> Unit,
) {
    val locale = NativeThemeDefaults.locale
    val parentPalette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = locale.demoMessage(
                "demo.customization.shared.tokens.title",
                fallback = "局部主题 token",
            ),
            color = parentPalette.text,
            fontSize = 13.sp,
        )
        Text(
            text = locale.demoMessage(
                "demo.customization.shared.tokens.description",
                fallback = "当前示例运行在独立 Provider 中，并覆盖 primary、borderHover 与 cardAlt palette token。",
            ),
            color = parentPalette.textMuted,
            fontSize = 12.sp,
        )
        NativeConfigProvider(
            config = NativeConfig(
                themeOverrides = NativeThemeOverrides(
                    paletteOverrides = NativePaletteOverrides(
                        primary = Color(0xFF0F766E),
                        primaryHover = Color(0xFF14B8A6),
                        borderHover = Color(0xFFBE123C),
                        cardAlt = if (parentPalette.isDark) Color(0xFF172625) else Color(0xFFF0FDFA),
                    ),
                ),
            ),
        ) {
            val scopedPalette = NativeThemeDefaults.palette
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scopedPalette.cardAlt)
                    .border(1.dp, scopedPalette.borderHover)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }
}

internal fun customizationScopedTokenCode(code: String): String {
    val providerCode = """
val parentPalette = NativeThemeDefaults.palette
NativeConfigProvider(
    config = NativeConfig(
        themeOverrides = NativeThemeOverrides(
            paletteOverrides = NativePaletteOverrides(
                primary = Color(0xFF0F766E),
                primaryHover = Color(0xFF14B8A6),
                borderHover = Color(0xFFBE123C),
                cardAlt = if (parentPalette.isDark) Color(0xFF172625) else Color(0xFFF0FDFA),
            ),
        ),
    ),
) {
""".trimIndent()
    return "$providerCode\n${code.prependIndent("    ")}\n}"
}
