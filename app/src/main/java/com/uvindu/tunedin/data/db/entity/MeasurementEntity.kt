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
    tableName = "measurement",
    foreignKeys = [
        ForeignKey(
            entity = IemProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["iem_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["iem_id"]),
        Index(value = ["iem_id", "source", "rig"], unique = true),
    ],
)
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "iem_id") val iemId: Long,
    val kind: String,
    val source: String,
    val rig: RigType,
    @ColumnInfo(name = "normalized_hz") val normalizedHz: Double = 1000.0,
)

@Entity(
    tableName = "fr_point",
    primaryKeys = ["measurement_id", "freq_hz"],
    foreignKeys = [
        ForeignKey(
            entity = MeasurementEntity::class,
            parentColumns = ["id"],
            childColumns = ["measurement_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FrPointEntity(
    @ColumnInfo(name = "measurement_id") val measurementId: Long,
    @ColumnInfo(name = "freq_hz") val freqHz: Double,
    val db: Double,
)

data class MeasurementWithPoints(
    @Embedded val measurement: MeasurementEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "measurement_id",
    )
    val points: List<FrPointEntity>,
)
