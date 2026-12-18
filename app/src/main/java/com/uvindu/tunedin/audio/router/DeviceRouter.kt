package com.uvindu.tunedin.audio.router

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import com.uvindu.tunedin.domain.model.DeviceRoute
import com.uvindu.tunedin.domain.model.DeviceType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors connected audio output routes (USB-C DAC, 3.5 mm wired, Bluetooth, built-in speaker)
 * and derives stable deviceKeys for profile binding. Supports fake routes for emulator testing.
 */
class DeviceRouter(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager

    private val _routes = MutableStateFlow<List<DeviceRoute>>(emptyList())
    val routes: StateFlow<List<DeviceRoute>> = _routes.asStateFlow()

    private val _activeRoute = MutableStateFlow<DeviceRoute?>(null)
    val activeRoute: StateFlow<DeviceRoute?> = _activeRoute.asStateFlow()

    private var fakeRoutesOverride: List<DeviceRoute>? = null
    private var manualSelectedKey: String? = null
    private val keyToDeviceInfo = mutableMapOf<String, AudioDeviceInfo>()

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
            refreshRoutes()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            refreshRoutes()
        }
    }

    init {
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
        refreshRoutes()
    }

    fun release() {
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
    }

    fun refreshRoutes() {
        val fake = fakeRoutesOverride
        if (fake != null) {
            _routes.value = fake
            updateActiveRoute(fake)
            return
        }

        val usbDevices = usbManager?.deviceList?.values?.toList().orEmpty()
        val outputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val discovered = linkedMapOf<String, DeviceRoute>()
        keyToDeviceInfo.clear()

        for (info in outputDevices) {
            val route = mapAudioDevice(info, usbDevices) ?: continue
            if (!discovered.containsKey(route.deviceKey)) {
                discovered[route.deviceKey] = route
                keyToDeviceInfo[route.deviceKey] = info
            }
        }

        val routeList = discovered.values.sortedBy { routePriority(it.type) }
        _routes.value = routeList
        updateActiveRoute(routeList)
    }

    fun selectRoute(deviceKey: String) {
        manualSelectedKey = deviceKey
        val match = _routes.value.firstOrNull { it.deviceKey == deviceKey }
        if (match != null) {
            _activeRoute.value = match
        }
    }

    /**
     * Injects simulated routes (e.g. a USB-C DAC on an emulator) or pass null to restore real hardware detection.
     */
    fun setFakeRoutes(fakeRoutes: List<DeviceRoute>?) {
        fakeRoutesOverride = fakeRoutes
        refreshRoutes()
    }

    fun findAudioDeviceInfo(deviceKey: String): AudioDeviceInfo? = keyToDeviceInfo[deviceKey]

    private fun updateActiveRoute(routeList: List<DeviceRoute>) {
        val manual = manualSelectedKey?.let { key -> routeList.firstOrNull { it.deviceKey == key } }
        _activeRoute.value = manual ?: routeList.minByOrNull { routePriority(it.type) }
    }

    private fun mapAudioDevice(info: AudioDeviceInfo, usbDevices: List<UsbDevice>): DeviceRoute? {
        val productName = info.productName?.toString()?.trim().orEmpty()
        return when (info.type) {
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_USB_DEVICE -> {
                val matchedUsb = findMatchingUsbDevice(productName, usbDevices)
                val vid = matchedUsb?.vendorId ?: 0
                val pid = matchedUsb?.productId ?: 0
                val label = productName.ifEmpty { matchedUsb?.productName ?: "USB-C DAC" }
                DeviceRoute(
                    deviceKey = DeviceKeyFormatter.usbKey(vid, pid, label),
                    label = label,
                    type = DeviceType.USB_DAC,
                )
            }

            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> DeviceRoute(
                deviceKey = DeviceKeyFormatter.wiredKey(),
                label = "3.5 mm Wired",
                type = DeviceType.WIRED_35MM,
            )

            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLE_HEADSET -> {
                val label = productName.ifEmpty { "Bluetooth Audio" }
                DeviceRoute(
                    deviceKey = DeviceKeyFormatter.btKey(label),
                    label = label,
                    type = DeviceType.BLUETOOTH,
                )
            }

            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> DeviceRoute(
                deviceKey = DeviceKeyFormatter.speakerKey(),
                label = "Built-in Speaker",
                type = DeviceType.SPEAKER,
            )

            else -> null
        }
    }

    private fun findMatchingUsbDevice(audioProductName: String, usbDevices: List<UsbDevice>): UsbDevice? {
        if (usbDevices.isEmpty()) return null
        if (audioProductName.isNotEmpty()) {
            usbDevices.firstOrNull {
                it.productName?.contains(audioProductName, ignoreCase = true) == true
            }?.let { return it }
        }
        return if (usbDevices.size == 1) usbDevices.first() else null
    }

    private fun routePriority(type: DeviceType): Int = when (type) {
        DeviceType.USB_DAC -> 0
        DeviceType.WIRED_35MM -> 1
        DeviceType.BLUETOOTH -> 2
        DeviceType.SPEAKER -> 3
    }
}
