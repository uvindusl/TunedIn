package com.uvindu.tunedin.data.repository

import com.uvindu.tunedin.data.db.dao.TargetDao
import com.uvindu.tunedin.data.db.mapper.toDomain
import com.uvindu.tunedin.data.db.mapper.toEntity
import com.uvindu.tunedin.data.db.mapper.toTargetPointEntity
import com.uvindu.tunedin.domain.model.RigType
import com.uvindu.tunedin.domain.model.TargetCurve
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TargetRepository(private val targetDao: TargetDao) {

    fun observeAllTargets(): Flow<List<TargetCurve>> =
        targetDao.observeAllTargets().map { list -> list.map { it.toDomain() } }

    fun observeTargetsForRig(rig: RigType): Flow<List<TargetCurve>> =
        targetDao.observeTargetsForRig(rig).map { list -> list.map { it.toDomain() } }

    suspend fun getTargetById(id: Long): TargetCurve? =
        targetDao.getTargetById(id)?.toDomain()

    suspend fun saveTarget(target: TargetCurve): Long =
        targetDao.saveTargetWithPoints(
            target = target.toEntity(),
            points = target.points.map { it.toTargetPointEntity(target.id) },
        )
}
