package com.uvindu.tunedin.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.uvindu.tunedin.domain.model.DeviceType

@Entity(tableName = "device_binding")
data class DeviceBindingEntity(
    @PrimaryKey
    @ColumnInfo(name = "device_key")
    val deviceKey: String,
    @ColumnInfo(name = "device_label") val deviceLabel: String,
    @ColumnInfo(name = "device_type") val deviceType: DeviceType,
    @ColumnInfo(name = "iem_id") val iemId: Long?,
    @ColumnInfo(name = "preset_id") val presetId: Long?,
    @ColumnInfo(name = "auto_apply") val autoApply: Boolean = true,
    @ColumnInfo(name = "last_used_at") val lastUsedAt: Long = System.currentTimeMillis(),
)
