package xyz.labmme.jbu.api

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.zIndex
import kotlinx.coroutines.*
import xyz.labmme.jbu.module.MessageBuilder
import xyz.labmme.jbu.style.MessageStyle

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/8 16:34
 */
@OptIn(DelicateCoroutinesApi::class)
class JBM {
    private var loadingState: MutableState<Boolean> = mutableStateOf(false)

    private var loadingType: MutableState<Int> = mutableStateOf(0)

    private var loadingMsg: MutableState<String> = mutableStateOf("")

    private val showList = mutableSetOf<Int>()

    private val modalList = mutableStateMapOf<Int, (@Composable () -> MessageBuilder)>()

    private var idPool = 0

    fun loading(state: Boolean, type: Int = 0, msg: String = "loading..") {
        loadingState.value = state
        loadingType.value = type
        loadingMsg.value = msg
    }

    fun addMessage(
        msg: String = "have a new message",
        label: String? = null,
        style: MessageStyle = MessageStyle(),
    ): Int {
        idPool = idPlus(idPool)
        modalList[idPool] = {
            MessageBuilder(label, msg, style)
        }
        return idPool
    }

    fun closeMessage(id: Int) {
        modalList.remove(id)
        showList.remove(id)
    }

    private fun idPlus(id: Int): Int =
        if (modalList.containsKey(id)) {
            if (idPool <= 999999999)
                idPlus(id + 1)
            else {
                idPlus(0)
            }
        } else id

    init {
        GlobalScope.launch(Dispatchers.Main) {
            while (true) {
                if (showList.size == 0) {
                    delay(500)
                    if (showList.size == 0)
                        modalList.clear()
                }
                delay(1000)
            }
        }
    }

    @OptIn(ExperimentalMaterialApi::class)
    @Composable
    fun register(scope: FrameWindowScope) {
        var scopeWidth by remember { mutableStateOf(0) }
        var scopeHeight by remember { mutableStateOf(0) }
        GlobalScope.launch(Dispatchers.Main) {
            while (true) {
                scopeWidth = scope.window.width
                scopeHeight = scope.window.height
                delay(500)
            }
        }
        var ls by remember { mutableStateOf(false) }
        ls = loadingState.value
        var lt by remember { mutableStateOf(0) }
        lt = loadingType.value
        var lm by remember { mutableStateOf("") }
        lm = loadingMsg.value
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f)
                .offset()
        ) {
            //message
            var width by remember { mutableStateOf(0f) }
            Column(
                modifier = Modifier
                    .width(scopeWidth.dp)
//                    .absoluteOffset(x = ((scopeWidth / 2) - (width / 2)).dp)
                    .zIndex(20f)
                    .onSizeChanged {
                        width = it.width.toFloat()
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .sizeIn(
                            maxWidth = scopeWidth.dp / 3,
                        ),
                ) {
                    modalList.keys.forEach { k ->
                        modalList[k]?.let {
                            showList.add(k)
                            it().build() {
                                showList.remove(k)
                            }
                        }
                    }
                }
            }
            //loading
            if (ls) {
                if (lt == 0) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(scopeWidth.dp, scopeHeight.dp)
                            .zIndex(10f)
                            .offset(),
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.5f),
                            elevation = 20f.dp
                        ) {}
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            JBA().loadingImg(50f.dp)
                            Text(
                                modifier = Modifier.padding(top = 10f.dp),
                                text = lm,
                                fontSize = 16.sp
                            )
                        }
                    }
                } else if (lt == 1) {
                    AlertDialog(
                        onDismissRequest = {},
                        modifier = Modifier
                            .width(150f.dp),
                        title = {},
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                JBA().loadingImg(40f.dp)
                                Text(
                                    modifier = Modifier.padding(top = 5f.dp),
                                    text = lm,
                                    fontSize = 16.sp
                                )
                            }
                        },
                        buttons = {},
                    )
                }
            }
        }
    }
}

@Composable
fun BoxScope.Loading(ls: MutableState<Boolean>) {
    var width by remember { mutableStateOf(0f) }
    if (ls.value) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .zIndex(10f)
                .offset()
                .onSizeChanged {
                    width = it.width.toFloat()
                },
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.5f),
                elevation = 20f.dp
            ) {}
            JBA().loadingImg(if (width > 150) 50.dp else (width * 0.3).dp)
        }
    }
}
