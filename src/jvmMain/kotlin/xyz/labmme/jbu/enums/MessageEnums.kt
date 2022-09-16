package xyz.labmme.jbu.enums

import androidx.compose.runtime.Composable
import xyz.labmme.jbu.api.JBA
import xyz.labmme.jbu.api.JBI

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/12 15:36
 */
class MessageEnums {

    enum class Type {
        info, success, warning, error, loading;

        @Composable
        fun getIcon() {
            when (this) {
                info -> JBI.info()
                success -> JBI.success()
                warning -> JBI.warning()
                error -> JBI.error()
                loading -> JBA().loadingImg()
            }
        }

    }

}