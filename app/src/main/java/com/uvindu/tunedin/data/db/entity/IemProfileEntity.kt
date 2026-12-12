package com.uvindu.tunedin.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "iem_profile",
    indices = [Index(value = ["slug"], unique = true)],
)
data class IemProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val model: String,
    val slug: String,
    @ColumnInfo(name = "form_factor") val formFactor: String? = null,
    val variant: String? = null,
    val switches: String? = null,
    @ColumnInfo(name = "driver_config") val driverConfig: String? = null,
    @ColumnInfo(name = "impedance_ohm") val impedanceOhm: Double? = null,
    @ColumnInfo(name = "sensitivity_db") val sensitivityDb: Double? = null,
    val connector: String? = null,
    @ColumnInfo(name = "is_owned") val isOwned: Boolean = false,
    @ColumnInfo(name = "is_custom") val isCustom: Boolean = false,
    val source: String? = null,
    @ColumnInfo(name = "source_url") val sourceUrl: String? = null,
    val notes: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)
