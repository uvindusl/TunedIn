package com.uvindu.tunedin.audio.router

object DeviceKeyFormatter {
    fun usbKey(vendorId: Int, productId: Int, productName: String): String {
        val cleanName = productName.trim().ifEmpty { "USB DAC" }
        return "usb:%04x:%04x:%s".format(vendorId, productId, cleanName)
    }

    fun btKey(name: String): String {
        val cleanName = name.trim().ifEmpty { "Bluetooth Audio" }
        return "bt:$cleanName"
    }

    fun wiredKey(): String = "wired:analog"

    fun speakerKey(): String = "speaker:builtin"
}
