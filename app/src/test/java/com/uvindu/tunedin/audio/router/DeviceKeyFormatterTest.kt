package com.uvindu.tunedin.audio.router

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceKeyFormatterTest {

    @Test
    fun `formats stable usb key with lowercase 4-digit hex vid and pid`() {
        val key = DeviceKeyFormatter.usbKey(
            vendorId = 0x1234,
            productId = 0x00AB,
            productName = "  Moondrop Dawn Pro ",
        )
        assertEquals("usb:1234:00ab:Moondrop Dawn Pro", key)
    }

    @Test
    fun `formats wired, bluetooth, and speaker keys`() {
        assertEquals("wired:analog", DeviceKeyFormatter.wiredKey())
        assertEquals("speaker:builtin", DeviceKeyFormatter.speakerKey())
        assertEquals("bt:Sony WH-1000XM5", DeviceKeyFormatter.btKey("Sony WH-1000XM5"))
    }
}
