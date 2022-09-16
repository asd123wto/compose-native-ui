package xyz.labmme.jbu.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import xyz.labmme.jbu.enums.BtnEnums

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/5 17:38
 */
class BtnStyle() {
    var size: BtnEnums.Size = BtnEnums.Size.medium
    var type: BtnEnums.Type = BtnEnums.Type.default
    var level: BtnEnums.Level = BtnEnums.Level.one
    var shape: BtnEnums.Shape = BtnEnums.Shape.default
    var color: Color? = null
    var fontColor: Color? = null
    var border: BorderStroke? = null

    constructor(init: (BtnStyle) -> Unit) : this() {
        init(this)
    }

}