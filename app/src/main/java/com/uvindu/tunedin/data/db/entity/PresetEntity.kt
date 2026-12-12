package com.uvindu.tunedin.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.uvindu.tunedin.domain.model.FilterChannel
import com.uvindu.tunedin.domain.model.FilterType
import com.uvindu.tunedin.domain.model.PresetOrigin

@Entity(
    tableName = "preset",
    foreignKeys = [
        ForeignKey(
            entity = IemProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["iem_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["iem_id"])],
)
data class PresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "iem_id") val iemId: Long,
    val name: String,
    @ColumnInfo(name = "preamp_db") val preampDb: Double = 0.0,
    val origin: PresetOrigin = PresetOrigin.MANUAL,
    @ColumnInfo(name = "target_id") val targetId: Long? = null,
    @ColumnInfo(name = "is_builtin") val isBuiltin: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "eq_filter",
    foreignKeys = [
        ForeignKey(
            entity = PresetEntity::class,
            parentColumns = ["id"],
            childColumns = ["preset_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["preset_id"])],
)
data class EqFilterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "preset_id") val presetId: Long,
    val idx: Int,
    val enabled: Boolean = true,
    val type: FilterType = FilterType.PEAK,
    @ColumnInfo(name = "freq_hz") val freqHz: Double,
    @ColumnInfo(name = "gain_db") val gainDb: Double = 0.0,
    val q: Double = 1.0,
    val channel: FilterChannel = FilterChannel.BOTH,
)

data class PresetWithFilters(
    @Embedded val preset: PresetEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "preset_id",
    )
    val filters: List<EqFilterEntity>,
)
