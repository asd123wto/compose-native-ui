package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

@Composable
fun NativeSurface(
    modifier: Modifier = Modifier,
    padded: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = palette.shadow, spotColor = palette.shadow)
            .background(palette.card, RoundedCornerShape(12.dp))
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .then(if (padded) Modifier.padding(PaddingValues(20.dp)) else Modifier)
    ) {
        content()
    }
}

@Composable
fun NativeSection(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    NativeSurface(modifier = modifier.fillMaxWidth()) {
        Column {
            Text(
                text = title,
                color = NativeThemeDefaults.palette.text,
                style = MaterialTheme.typography.titleMedium,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = NativeThemeDefaults.palette.textMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Box { content() }
        }
    }
}
