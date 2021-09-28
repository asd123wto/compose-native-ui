// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
import androidx.compose.runtime.*
import androidx.compose.ui.window.*
import cn.hutool.core.lang.Console

class Main {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) = application {
            val routing = remember { MyWindowsRouting.runMain(FirstApp::class) { Console.log("main启动！") } }
            routing.windows.forEach { (k, v) ->
                key(k) {
                    MyWindowsRouting.myWindow(v)
                }
            }

        }

    }
}
