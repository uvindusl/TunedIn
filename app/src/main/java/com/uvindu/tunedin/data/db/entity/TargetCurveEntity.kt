package com.uvindu.tunedin.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.uvindu.tunedin.domain.model.RigType

@Entity(
    tableName = "target_curve",
    indices = [Index(value = ["name"], unique = true)],
)
data class TargetCurveEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: String,
    val rig: RigType = RigType.IEC_711,
    @ColumnInfo(name = "is_builtin") val isBuiltin: Boolean = false,
)

@Entity(
    tableName = "target_point",
    primaryKeys = ["target_id", "freq_hz"],
    foreignKeys = [
        ForeignKey(
            entity = TargetCurveEntity::class,
            parentColumns = ["id"],
            childColumns = ["target_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class TargetPointEntity(
    @ColumnInfo(name = "target_id") val targetId: Long,
    @ColumnInfo(name = "freq_hz") val freqHz: Double,
    val db: Double,
)

data class TargetCurveWithPoints(
    @Embedded val target: TargetCurveEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "target_id",
    )
    val points: List<TargetPointEntity>,
)
