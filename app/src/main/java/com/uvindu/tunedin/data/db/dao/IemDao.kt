package com.uvindu.tunedin.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.uvindu.tunedin.data.db.entity.FrPointEntity
import com.uvindu.tunedin.data.db.entity.IemProfileEntity
import com.uvindu.tunedin.data.db.entity.MeasurementEntity
import com.uvindu.tunedin.data.db.entity.MeasurementWithPoints
import kotlinx.coroutines.flow.Flow

@Dao
interface IemDao {
    @Query("SELECT * FROM iem_profile ORDER BY brand ASC, model ASC")
    fun observeAllIems(): Flow<List<IemProfileEntity>>

    @Query("SELECT * FROM iem_profile WHERE is_owned = 1 ORDER BY brand ASC, model ASC")
    fun observeOwnedIems(): Flow<List<IemProfileEntity>>

    @Query(
        """
        SELECT * FROM iem_profile
        WHERE brand LIKE '%' || :query || '%' OR model LIKE '%' || :query || '%'
        ORDER BY brand ASC, model ASC
        """
    )
    fun searchIems(query: String): Flow<List<IemProfileEntity>>

    @Query("SELECT * FROM iem_profile WHERE id = :id")
    suspend fun getIemById(id: Long): IemProfileEntity?

    @Query("UPDATE iem_profile SET is_owned = :owned, updated_at = :updatedAt WHERE id = :id")
    suspend fun setOwned(id: Long, owned: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIem(iem: IemProfileEntity): Long

    @Update
    suspend fun updateIem(iem: IemProfileEntity)

    @Query("DELETE FROM iem_profile WHERE id = :id")
    suspend fun deleteIem(id: Long)

    @Transaction
    @Query("SELECT * FROM measurement WHERE iem_id = :iemId")
    fun observeMeasurementsForIem(iemId: Long): Flow<List<MeasurementWithPoints>>

    @Transaction
    @Query("SELECT * FROM measurement WHERE id = :measurementId")
    suspend fun getMeasurementWithPoints(measurementId: Long): MeasurementWithPoints?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(measurement: MeasurementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrPoints(points: List<FrPointEntity>)

    @Transaction
    suspend fun saveMeasurementWithPoints(
        measurement: MeasurementEntity,
        points: List<FrPointEntity>,
    ): Long {
        val id = upsertMeasurement(measurement)
        if (points.isNotEmpty()) {
            insertFrPoints(points.map { it.copy(measurementId = id) })
        }
        return id
    }
}
