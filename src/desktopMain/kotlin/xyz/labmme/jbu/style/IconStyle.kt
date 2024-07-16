package xyz.labmme.jbu.style

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/7 12:59
 */
class IconStyle() {

    var imageVector: ImageVector? = null
    var contentDescription: String? = null
    var modifier: Modifier = Modifier
    var tint: Color?=null

    constructor(init: (IconStyle) -> Unit) : this() {
        init(this)
    }
}