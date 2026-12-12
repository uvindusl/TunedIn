package com.uvindu.tunedin.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.uvindu.tunedin.data.db.entity.EqFilterEntity
import com.uvindu.tunedin.data.db.entity.PresetEntity
import com.uvindu.tunedin.data.db.entity.PresetWithFilters
import kotlinx.coroutines.flow.Flow

@Dao
interface PresetDao {
    @Transaction
    @Query("SELECT * FROM preset WHERE iem_id = :iemId ORDER BY updated_at DESC")
    fun observePresetsForIem(iemId: Long): Flow<List<PresetWithFilters>>

    @Transaction
    @Query("SELECT * FROM preset WHERE id = :presetId")
    suspend fun getPresetWithFilters(presetId: Long): PresetWithFilters?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreset(preset: PresetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFilters(filters: List<EqFilterEntity>)

    @Query("DELETE FROM eq_filter WHERE preset_id = :presetId")
    suspend fun deleteFiltersForPreset(presetId: Long)

    @Query("DELETE FROM preset WHERE id = :presetId")
    suspend fun deletePreset(presetId: Long)

    @Transaction
    suspend fun savePresetWithFilters(
        preset: PresetEntity,
        filters: List<EqFilterEntity>,
    ): Long {
        val id = upsertPreset(preset)
        deleteFiltersForPreset(id)
        if (filters.isNotEmpty()) {
            insertFilters(filters.map { it.copy(presetId = id) })
        }
        return id
    }
}
