package com.uvindu.tunedin.model

data class TargetCurve(
    val id: Int,
    val name: String,
    val kind: String,
    val rig: RigType,
    val isBuiltin: String,
    val point: List<FrPoint>
)
