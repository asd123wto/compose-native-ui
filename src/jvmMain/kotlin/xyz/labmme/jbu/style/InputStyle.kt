package xyz.labmme.jbu.style

import xyz.labmme.jbu.enums.InputEnums

class InputStyle() {

    var size: InputEnums.Size = InputEnums.Size.default
    var status: InputEnums.Status = InputEnums.Status.ok
    var type: InputEnums.Type = InputEnums.Type.text
    constructor(init: (InputStyle) -> Unit) : this() {
        init(this)
    }

}