package com.uvindu.tunedin.data.repository

import com.uvindu.tunedin.data.db.dao.PresetDao
import com.uvindu.tunedin.data.db.mapper.toDomain
import com.uvindu.tunedin.data.db.mapper.toEntity
import com.uvindu.tunedin.domain.model.Preset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PresetRepository(private val presetDao: PresetDao) {

    fun observePresetsForIem(iemId: Long): Flow<List<Preset>> =
        presetDao.observePresetsForIem(iemId).map { list -> list.map { it.toDomain() } }

    suspend fun getPreset(presetId: Long): Preset? =
        presetDao.getPresetWithFilters(presetId)?.toDomain()

    suspend fun savePreset(preset: Preset): Long {
        val now = System.currentTimeMillis()
        val updated = preset.copy(updatedAt = now)
        return presetDao.savePresetWithFilters(
            preset = updated.toEntity(),
            filters = updated.filters.map { it.toEntity(updated.id) },
        )
    }

    suspend fun deletePreset(presetId: Long) {
        presetDao.deletePreset(presetId)
    }
}
