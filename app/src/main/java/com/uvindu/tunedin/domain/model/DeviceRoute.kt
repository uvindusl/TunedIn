package com.uvindu.tunedin.domain.model

enum class DeviceType {
    USB_DAC,
    WIRED_35MM,
    BLUETOOTH,
    SPEAKER,
}

data class DeviceRoute(
    val deviceKey: String,
    val label: String,
    val type: DeviceType,
)
