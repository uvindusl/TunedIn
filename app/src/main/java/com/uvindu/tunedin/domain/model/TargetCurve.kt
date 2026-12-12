package com.uvindu.tunedin.domain.model

data class TargetCurve(
    val id: Long = 0,
    val name: String,
    val kind: String,
    val rig: RigType,
    val isBuiltin: Boolean = false,
    val points: List<FrPoint> = emptyList(),
)
