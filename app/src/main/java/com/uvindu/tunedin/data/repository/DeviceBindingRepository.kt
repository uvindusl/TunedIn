package com.uvindu.tunedin.data.repository

import com.uvindu.tunedin.data.db.dao.DeviceBindingDao
import com.uvindu.tunedin.data.db.mapper.toDomain
import com.uvindu.tunedin.data.db.mapper.toEntity
import com.uvindu.tunedin.domain.model.DeviceBinding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DeviceBindingRepository(private val deviceBindingDao: DeviceBindingDao) {

    fun observeAllBindings(): Flow<List<DeviceBinding>> =
        deviceBindingDao.observeAllBindings().map { list -> list.map { it.toDomain() } }

    suspend fun getBinding(deviceKey: String): DeviceBinding? =
        deviceBindingDao.getBinding(deviceKey)?.toDomain()

    suspend fun saveBinding(binding: DeviceBinding) {
        deviceBindingDao.upsertBinding(
            binding.copy(lastUsedAt = System.currentTimeMillis()).toEntity(),
        )
    }

    suspend fun deleteBinding(deviceKey: String) {
        deviceBindingDao.deleteBinding(deviceKey)
    }
}
