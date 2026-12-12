package com.uvindu.tunedin.domain.model

enum class RigType {
    IEC_711,
    BK_5128,
}

data class Measurement(
    val id: Long = 0,
    val iemId: Long,
    val kind: String,
    val source: String,
    val rig: RigType,
    val normalizedHz: Double = 1000.0,
    val points: List<FrPoint> = emptyList(),
)
