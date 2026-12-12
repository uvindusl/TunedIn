package com.uvindu.tunedin.model

import java.util.Date

// data class for the Users Iem Profile

data class IemProfile(
    val id: Int,
    val brand: String,
    val model: String,
    val slug: String,
    val formFactor: String,
    val variant: String,
    val switches: Boolean,
    val driverConfig: String,
    val impedanceOhm: String,
    val sensitivityDb: String,
    val connector: String,
    val isOwned: String,
    val isCustom: String,
    val source: String,
    val sourceUrl: String,
    val notes: String,
    val createdAt: Date,
    val updatedAt: Date
)
