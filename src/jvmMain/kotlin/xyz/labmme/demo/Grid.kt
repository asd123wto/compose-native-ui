package xyz.labmme.demo

import androidx.compose.runtime.Composable
import xyz.labmme.jbu.api.JBU
import xyz.labmme.jbu.module.GridBuild

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/9/19 13:49
 */
class Grid {

    @Composable
    fun show() {
        GridBuild().push {
            JBU.Button(
                text = "Default",
                onClickSync = {
                    modal.addMessage("点击了1!")
                }
            )
        }.push {
            JBU.Button(
                text = "Default",
                onClickSync = {
                    modal.addMessage("点击了2!")
                }
            )
        }.push {
            JBU.Button(
                text = "Default",
                onClickSync = {
                    modal.addMessage("点击了3!")
                }
            )
        }.build(2,5f)

    }
}