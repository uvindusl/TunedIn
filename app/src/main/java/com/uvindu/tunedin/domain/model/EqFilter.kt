package com.uvindu.tunedin.domain.model

enum class FilterType {
    PEAK,
    LOW_SHELF,
    HIGH_SHELF,
    LOW_PASS,
    HIGH_PASS,
    NOTCH,
    ALL_PASS,
}

enum class FilterChannel {
    BOTH,
    LEFT,
    RIGHT,
}

data class EqFilter(
    val id: Long = 0,
    val presetId: Long = 0,
    val index: Int,
    val enabled: Boolean = true,
    val type: FilterType = FilterType.PEAK,
    val freqHz: Double,
    val gainDb: Double = 0.0,
    val q: Double = 1.0,
    val channel: FilterChannel = FilterChannel.BOTH,
)
