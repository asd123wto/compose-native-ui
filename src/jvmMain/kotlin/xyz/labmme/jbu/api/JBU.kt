package xyz.labmme.jbu.api

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.labmme.jbu.module.ButtonBuilder
import xyz.labmme.jbu.module.TabsBuilder
import xyz.labmme.jbu.module.TextInputBuilder
import xyz.labmme.jbu.pojo.TabsData
import xyz.labmme.jbu.style.BtnStyle
import xyz.labmme.jbu.style.IconStyle
import xyz.labmme.jbu.style.InputStyle
import xyz.labmme.jbu.style.TabStyle
import java.util.*

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/8 16:34
 */
object JBU {

    @Composable
    fun Button(
        style: BtnStyle = BtnStyle(),
        text: String? = "",
        icon: IconStyle = IconStyle(),
        enabled: Boolean = true,
        modifier: Modifier = Modifier,
        onClickSync: (suspend () -> Unit)? = null,
        onClick: (suspend () -> Unit)? = null,
    ) = ButtonBuilder().build(
        style,
        if (text.isNullOrBlank()) if (icon.imageVector == null) "Button" else "" else text,
        icon,
        enabled,
        modifier,
        onClickSync,
        onClick
    )

    @Composable
    fun TextInput(
        value: String = "",
        placeholder: String = "请输入",
        modifier: Modifier = Modifier,
        style: InputStyle = InputStyle(),
        passwd: Boolean = false,
        roundRect: Boolean = false,
        showCount: Boolean = false,
        maxCount: Long = 0L,
        enabled: Boolean = true,
        readOnly: Boolean = false,
        fix: TextInputBuilder.AddFix = TextInputBuilder.AddFix(),
        onValueChange: (String) -> Unit
    ) = TextInputBuilder().build(
        value,
        placeholder,
        modifier,
        style,
        passwd,
        roundRect,
        showCount,
        maxCount,
        enabled,
        readOnly,
        fix,
        onValueChange
    )

    @Composable
    fun Tabs(
        data: MutableList<TabsData>,
        style: TabStyle = TabStyle(),
        modifier: Modifier = Modifier
            .fillMaxSize()
            .border(
                border = BorderStroke(
                    width = 1f.dp,
                    color = Color(224, 224, 230),
                ),
            ),
        onIndexCheck: ((Int) -> Unit) = {}
    ) =
        TabsBuilder().build(
            data,
            style,
            modifier,
            onIndexCheck
        )

}