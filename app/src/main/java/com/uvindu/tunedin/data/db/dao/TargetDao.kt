package com.uvindu.tunedin.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.uvindu.tunedin.data.db.entity.TargetCurveEntity
import com.uvindu.tunedin.data.db.entity.TargetCurveWithPoints
import com.uvindu.tunedin.data.db.entity.TargetPointEntity
import com.uvindu.tunedin.domain.model.RigType
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetDao {
    @Transaction
    @Query("SELECT * FROM target_curve ORDER BY name ASC")
    fun observeAllTargets(): Flow<List<TargetCurveWithPoints>>

    @Transaction
    @Query("SELECT * FROM target_curve WHERE rig = :rig ORDER BY name ASC")
    fun observeTargetsForRig(rig: RigType): Flow<List<TargetCurveWithPoints>>

    @Transaction
    @Query("SELECT * FROM target_curve WHERE id = :id")
    suspend fun getTargetById(id: Long): TargetCurveWithPoints?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTarget(target: TargetCurveEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTargetPoints(points: List<TargetPointEntity>)

    @Transaction
    suspend fun saveTargetWithPoints(
        target: TargetCurveEntity,
        points: List<TargetPointEntity>,
    ): Long {
        val id = upsertTarget(target)
        if (points.isNotEmpty()) {
            insertTargetPoints(points.map { it.copy(targetId = id) })
        }
        return id
    }
}
