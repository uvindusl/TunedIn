package com.uvindu.tunedin.data.repository

import com.uvindu.tunedin.data.db.dao.IemDao
import com.uvindu.tunedin.data.db.mapper.toDomain
import com.uvindu.tunedin.data.db.mapper.toEntity
import com.uvindu.tunedin.domain.model.IemProfile
import com.uvindu.tunedin.domain.model.Measurement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class IemRepository(private val iemDao: IemDao) {

    fun observeAllIems(): Flow<List<IemProfile>> =
        iemDao.observeAllIems().map { list -> list.map { it.toDomain() } }

    fun observeOwnedIems(): Flow<List<IemProfile>> =
        iemDao.observeOwnedIems().map { list -> list.map { it.toDomain() } }

    fun searchIems(query: String): Flow<List<IemProfile>> =
        iemDao.searchIems(query).map { list -> list.map { it.toDomain() } }

    suspend fun getIemById(id: Long): IemProfile? =
        iemDao.getIemById(id)?.toDomain()

    suspend fun setOwned(id: Long, owned: Boolean) {
        iemDao.setOwned(id = id, owned = owned)
    }

    suspend fun saveIem(iem: IemProfile): Long =
        iemDao.upsertIem(iem.copy(updatedAt = System.currentTimeMillis()).toEntity())

    suspend fun deleteIem(id: Long) {
        iemDao.deleteIem(id)
    }

    fun observeMeasurements(iemId: Long): Flow<List<Measurement>> =
        iemDao.observeMeasurementsForIem(iemId).map { list -> list.map { it.toDomain() } }

    suspend fun saveMeasurement(measurement: Measurement): Long =
        iemDao.saveMeasurementWithPoints(
            measurement = measurement.toEntity(),
            points = measurement.points.map { it.toEntity(measurement.id) },
        )
}
