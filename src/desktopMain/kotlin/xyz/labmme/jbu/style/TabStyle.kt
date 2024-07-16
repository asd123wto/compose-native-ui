package xyz.labmme.jbu.style

import androidx.compose.ui.graphics.Color
import xyz.labmme.jbu.enums.TabsEnums

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/8 9:36
 */
class TabStyle() {

    //触发方式
    var trigger: TabsEnums.Trigger = TabsEnums.Trigger.click

    //选中颜色
    var checkedColor: Color = Color(24, 160, 88)

    //预选颜色
    var readyColor: Color = Color(204, 234, 218)

    //tab条颜色
    var stripColor: Color = Color(239, 239, 245)

    constructor(init: (TabStyle) -> Unit) : this() {
        init(this)
    }

}