package com.uvindu.tunedin.domain.model

// data class for the Users Iem Profile
data class IemProfile(
    val id: Long = 0,
    val brand: String,
    val model: String,
    val slug: String,
    val formFactor: String? = null,
    val variant: String? = null,
    val switches: String? = null, // need to save the iem switch state
    val driverConfig: String? = null,
    val impedanceOhm: Double? = null,
    val sensitivityDb: Double? = null,
    val connector: String? = null,
    val isOwned: Boolean = false,
    val isCustom: Boolean = false,
    val source: String? = null,
    val sourceUrl: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
