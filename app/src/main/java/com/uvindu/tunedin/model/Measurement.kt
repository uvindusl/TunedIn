package com.uvindu.tunedin.model

data class Measurement(
    val id: Int,
    val iemId: Int,
    val kind: String,
    val source: String,
    val rig: RigType,
    val normalizedHz: Double = 1000.0,
    val points: List<FrPoint> = emptyList()
)
