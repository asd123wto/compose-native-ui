package xyz.labmme.jbu.style

import xyz.labmme.jbu.enums.MessageEnums

/**
 * @description: do something
 * @author: liutianyu
 * @date: 2022/7/12 15:00
 */
class MessageStyle() {

    var type: MessageEnums.Type=MessageEnums.Type.info
    var time: Long = 3000 //millisecond

    constructor(init: (MessageStyle) -> Unit) : this() {
        init(this)
    }

}