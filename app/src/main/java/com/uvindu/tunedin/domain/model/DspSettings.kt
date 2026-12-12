package com.uvindu.tunedin.domain.model

enum class EnvironmentMode {
    QUIET,
    BUS,
    PLANE,
}

data class DspSettings(
    val bypass: Boolean = false,
    val crossfeedEnabled: Boolean = true,
    val stereoWidth: Float = 1.0f,
    val environmentMode: EnvironmentMode = EnvironmentMode.QUIET,
    val loudnessCompEnabled: Boolean = false,
    val leftTrimDb: Float = 0.0f,
    val rightTrimDb: Float = 0.0f,
)
