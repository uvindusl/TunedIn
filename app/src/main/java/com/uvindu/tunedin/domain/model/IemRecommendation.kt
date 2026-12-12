package com.uvindu.tunedin.domain.model

data class TrackProfile(
    val title: String,
    val artist: String? = null,
    val genre: String? = null,
    val bassEnergy: Float? = null,
    val midEnergy: Float? = null,
    val trebleEnergy: Float? = null,
)

data class IemRecommendation(
    val iem: IemProfile,
    val suggestedPreset: Preset? = null,
    val reason: String,
    val score: Float,
)
