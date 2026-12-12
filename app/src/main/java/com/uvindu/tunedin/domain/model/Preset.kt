package com.uvindu.tunedin.domain.model

enum class PresetOrigin {
    AUTOEQ,
    MANUAL,
    IMPORTED,
    BUILTIN,
}

data class Preset(
    val id: Long = 0,
    val iemId: Long,
    val name: String,
    val preampDb: Double = 0.0,
    val origin: PresetOrigin = PresetOrigin.MANUAL,
    val targetId: Long? = null,
    val isBuiltin: Boolean = false,
    val filters: List<EqFilter> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
