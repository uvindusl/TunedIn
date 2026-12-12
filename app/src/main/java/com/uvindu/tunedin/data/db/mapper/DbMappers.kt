package com.uvindu.tunedin.data.db.mapper

import com.uvindu.tunedin.data.db.entity.DeviceBindingEntity
import com.uvindu.tunedin.data.db.entity.EqFilterEntity
import com.uvindu.tunedin.data.db.entity.FrPointEntity
import com.uvindu.tunedin.data.db.entity.IemProfileEntity
import com.uvindu.tunedin.data.db.entity.MeasurementEntity
import com.uvindu.tunedin.data.db.entity.MeasurementWithPoints
import com.uvindu.tunedin.data.db.entity.PresetEntity
import com.uvindu.tunedin.data.db.entity.PresetWithFilters
import com.uvindu.tunedin.data.db.entity.TargetCurveEntity
import com.uvindu.tunedin.data.db.entity.TargetCurveWithPoints
import com.uvindu.tunedin.data.db.entity.TargetPointEntity
import com.uvindu.tunedin.domain.model.DeviceBinding
import com.uvindu.tunedin.domain.model.EqFilter
import com.uvindu.tunedin.domain.model.FrPoint
import com.uvindu.tunedin.domain.model.IemProfile
import com.uvindu.tunedin.domain.model.Measurement
import com.uvindu.tunedin.domain.model.Preset
import com.uvindu.tunedin.domain.model.TargetCurve

fun IemProfileEntity.toDomain(): IemProfile = IemProfile(
    id = id,
    brand = brand,
    model = model,
    slug = slug,
    formFactor = formFactor,
    variant = variant,
    switches = switches,
    driverConfig = driverConfig,
    impedanceOhm = impedanceOhm,
    sensitivityDb = sensitivityDb,
    connector = connector,
    isOwned = isOwned,
    isCustom = isCustom,
    source = source,
    sourceUrl = sourceUrl,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun IemProfile.toEntity(): IemProfileEntity = IemProfileEntity(
    id = id,
    brand = brand,
    model = model,
    slug = slug,
    formFactor = formFactor,
    variant = variant,
    switches = switches,
    driverConfig = driverConfig,
    impedanceOhm = impedanceOhm,
    sensitivityDb = sensitivityDb,
    connector = connector,
    isOwned = isOwned,
    isCustom = isCustom,
    source = source,
    sourceUrl = sourceUrl,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun MeasurementWithPoints.toDomain(): Measurement = Measurement(
    id = measurement.id,
    iemId = measurement.iemId,
    kind = measurement.kind,
    source = measurement.source,
    rig = measurement.rig,
    normalizedHz = measurement.normalizedHz,
    points = points.sortedBy { it.freqHz }.map { FrPoint(it.freqHz, it.db) },
)

fun Measurement.toEntity(): MeasurementEntity = MeasurementEntity(
    id = id,
    iemId = iemId,
    kind = kind,
    source = source,
    rig = rig,
    normalizedHz = normalizedHz,
)

fun FrPoint.toEntity(measurementId: Long): FrPointEntity = FrPointEntity(
    measurementId = measurementId,
    freqHz = freqHz,
    db = db,
)

fun TargetCurveWithPoints.toDomain(): TargetCurve = TargetCurve(
    id = target.id,
    name = target.name,
    kind = target.kind,
    rig = target.rig,
    isBuiltin = target.isBuiltin,
    points = points.sortedBy { it.freqHz }.map { FrPoint(it.freqHz, it.db) },
)

fun TargetCurve.toEntity(): TargetCurveEntity = TargetCurveEntity(
    id = id,
    name = name,
    kind = kind,
    rig = rig,
    isBuiltin = isBuiltin,
)

fun FrPoint.toTargetPointEntity(targetId: Long): TargetPointEntity = TargetPointEntity(
    targetId = targetId,
    freqHz = freqHz,
    db = db,
)

fun PresetWithFilters.toDomain(): Preset = Preset(
    id = preset.id,
    iemId = preset.iemId,
    name = preset.name,
    preampDb = preset.preampDb,
    origin = preset.origin,
    targetId = preset.targetId,
    isBuiltin = preset.isBuiltin,
    filters = filters.sortedBy { it.idx }.map { it.toDomain() },
    createdAt = preset.createdAt,
    updatedAt = preset.updatedAt,
)

fun Preset.toEntity(): PresetEntity = PresetEntity(
    id = id,
    iemId = iemId,
    name = name,
    preampDb = preampDb,
    origin = origin,
    targetId = targetId,
    isBuiltin = isBuiltin,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun EqFilterEntity.toDomain(): EqFilter = EqFilter(
    id = id,
    presetId = presetId,
    index = idx,
    enabled = enabled,
    type = type,
    freqHz = freqHz,
    gainDb = gainDb,
    q = q,
    channel = channel,
)

fun EqFilter.toEntity(presetId: Long = this.presetId): EqFilterEntity = EqFilterEntity(
    id = id,
    presetId = presetId,
    idx = index,
    enabled = enabled,
    type = type,
    freqHz = freqHz,
    gainDb = gainDb,
    q = q,
    channel = channel,
)

fun DeviceBindingEntity.toDomain(): DeviceBinding = DeviceBinding(
    deviceKey = deviceKey,
    deviceLabel = deviceLabel,
    deviceType = deviceType,
    iemId = iemId,
    presetId = presetId,
    autoApply = autoApply,
    lastUsedAt = lastUsedAt,
)

fun DeviceBinding.toEntity(): DeviceBindingEntity = DeviceBindingEntity(
    deviceKey = deviceKey,
    deviceLabel = deviceLabel,
    deviceType = deviceType,
    iemId = iemId,
    presetId = presetId,
    autoApply = autoApply,
    lastUsedAt = lastUsedAt,
)
