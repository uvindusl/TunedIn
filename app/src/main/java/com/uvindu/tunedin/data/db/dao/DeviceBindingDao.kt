package com.uvindu.tunedin.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.uvindu.tunedin.data.db.entity.DeviceBindingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceBindingDao {
    @Query("SELECT * FROM device_binding ORDER BY last_used_at DESC")
    fun observeAllBindings(): Flow<List<DeviceBindingEntity>>

    @Query("SELECT * FROM device_binding WHERE device_key = :deviceKey")
    suspend fun getBinding(deviceKey: String): DeviceBindingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBinding(binding: DeviceBindingEntity)

    @Query("DELETE FROM device_binding WHERE device_key = :deviceKey")
    suspend fun deleteBinding(deviceKey: String)
}
