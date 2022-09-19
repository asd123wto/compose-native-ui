package xyz.labmme.jbu.module

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import xyz.labmme.jbu.tool.toDp
import java.util.LinkedList

/**
 * @description: 栅格
 * @author: liutianyu
 * @date: 2022/9/19 9:40
 */
class GridBuild {

    private val contentList = LinkedList<(@Composable () -> Unit)>()

    @Composable
    fun build(
        cols: Int = 0,
        interval: Float = 4f,
        auto: Boolean = true,
        modifier: Modifier = Modifier
    ) {
        var districtWidth by remember { mutableStateOf(0f) }
        var dataList by remember { mutableStateOf(contentList) }
        dataList = contentList
        Column(
            modifier = modifier
                .fillMaxWidth()
            //可滚动
//                .verticalScroll(rememberScrollState())
        ) {
            BoxWithConstraints {
                //获取Column最大宽度
                districtWidth = maxWidth.value
                var rowInterval by remember { mutableStateOf(0f) }
                var dtWidth by remember { mutableStateOf(0f) }
                if (auto) {
                    var initialize by remember { mutableStateOf(true) }
                    var crM by remember { mutableStateOf(HashMap<Int, LinkedList<Int>>()) }
                    val childWidth by remember { mutableStateOf(ArrayList<Int>()) }
                    if (initialize) {
                        var rowIndex = 1
                        val crMap = HashMap<Int, LinkedList<Int>>(mapOf(1 to LinkedList<Int>()))
                        childWidth.clear()
                        dataList.forEachIndexed { i, t ->
                            Box(modifier = Modifier.onSizeChanged {
                                childWidth.add(i, (it.width + interval).toInt())
                                if (i == 0) {
                                    crMap[rowIndex]!!.add(i)
                                } else {
                                    var total = 0
                                    crMap[rowIndex]!!.forEach { ii ->
                                        total += childWidth[ii]
                                    }
                                    if (total + childWidth[i] > districtWidth) {
                                        rowIndex++
                                        crMap[rowIndex] = LinkedList<Int>().apply {
                                            add(i)
                                        }
                                    } else
                                        crMap[rowIndex]!!.add(i)
                                }
                                crM = crMap
                                if (i + 1 == dataList.size) {
                                    initialize = false
                                }
                            }) { t() }
                        }
                        dtWidth = maxWidth.value
                    } else if (dtWidth != maxWidth.value) {
                        initialize = true
                    }
                    Column {
                        crM.forEach { (_, u) ->
                            Row {
                                u.forEach {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = interval.toDp())
                                    ) {
                                        dataList[it]()
                                    }
                                }
                            }
                        }
                    }
                } else {

                    val rowWidth = if (interval > 0 && interval < districtWidth) {
                        rowInterval = interval
                        (districtWidth - (interval * (cols - 1))).div(cols)
                    } else {
                        if (districtWidth > 4 * (cols - 1)) {
                            rowInterval = 4f
                            (districtWidth - 4 * (cols - 1)).div(cols)
                        } else
                            districtWidth.div(cols)
                    }
                    val rowCount = if (dataList.size <= cols || cols < 0) 1 else {
                        dataList.size.div(cols) + if (dataList.size % cols > 0) 1 else 0
                    }
                    Column {
                        for (i in 1..rowCount) {
                            Row(modifier = Modifier.padding(top = 4f.toDp())) {
                                for (r in (i - 1) * cols until i * cols) {
                                    if (r <= dataList.size - 1) {
                                        Box(
                                            modifier = Modifier.width(rowWidth.toDp())
                                                .padding(end = (if (r == (i * cols) - 1) 0f else rowInterval).toDp())
                                        ) {
                                            dataList[r]()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun push(content: (@Composable () -> Unit)): GridBuild {
        contentList.add(content)
        return this
    }

}