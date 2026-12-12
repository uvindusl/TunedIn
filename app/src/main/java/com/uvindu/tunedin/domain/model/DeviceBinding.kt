package com.uvindu.tunedin.domain.model

data class DeviceBinding(
    val deviceKey: String,
    val deviceLabel: String,
    val deviceType: DeviceType,
    val iemId: Long?,
    val presetId: Long?,
    val autoApply: Boolean = true,
    val lastUsedAt: Long = System.currentTimeMillis(),
)
