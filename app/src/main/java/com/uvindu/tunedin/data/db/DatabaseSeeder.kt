package com.uvindu.tunedin.data.db

import com.uvindu.tunedin.data.repository.IemRepository
import com.uvindu.tunedin.data.repository.PresetRepository
import com.uvindu.tunedin.data.repository.TargetRepository
import com.uvindu.tunedin.domain.model.EqFilter
import com.uvindu.tunedin.domain.model.FilterType
import com.uvindu.tunedin.domain.model.FrPoint
import com.uvindu.tunedin.domain.model.IemProfile
import com.uvindu.tunedin.domain.model.Preset
import com.uvindu.tunedin.domain.model.PresetOrigin
import com.uvindu.tunedin.domain.model.RigType
import com.uvindu.tunedin.domain.model.TargetCurve
import kotlinx.coroutines.flow.first

class DatabaseSeeder(
    private val iemRepository: IemRepository,
    private val targetRepository: TargetRepository,
    private val presetRepository: PresetRepository,
) {
    suspend fun seedIfEmpty() {
        val existingTargets = targetRepository.observeAllTargets().first()
        if (existingTargets.isEmpty()) {
            seedDefaultTargets()
        }

        val existingIems = iemRepository.observeAllIems().first()
        if (existingIems.isEmpty()) {
            seedStarterIems()
        }
    }

    private suspend fun seedDefaultTargets() {
        targetRepository.saveTarget(
            TargetCurve(
                name = "Harman IE 2019",
                kind = "Harman",
                rig = RigType.IEC_711,
                isBuiltin = true,
                points = listOf(
                    FrPoint(20.0, 7.0),
                    FrPoint(50.0, 6.5),
                    FrPoint(100.0, 4.5),
                    FrPoint(200.0, 1.5),
                    FrPoint(500.0, 0.0),
                    FrPoint(1000.0, 0.0),
                    FrPoint(2000.0, 5.5),
                    FrPoint(3000.0, 9.0),
                    FrPoint(5000.0, 6.5),
                    FrPoint(8000.0, 3.0),
                    FrPoint(10000.0, 0.0),
                    FrPoint(16000.0, -5.0),
                ),
            ),
        )

        targetRepository.saveTarget(
            TargetCurve(
                name = "JM-1 / PopAvg-DF (5128)",
                kind = "5128 DF",
                rig = RigType.BK_5128,
                isBuiltin = true,
                points = listOf(
                    FrPoint(20.0, 6.5),
                    FrPoint(50.0, 6.0),
                    FrPoint(100.0, 4.0),
                    FrPoint(200.0, 1.2),
                    FrPoint(500.0, 0.0),
                    FrPoint(1000.0, 0.0),
                    FrPoint(2000.0, 4.5),
                    FrPoint(3000.0, 8.2),
                    FrPoint(5000.0, 6.0),
                    FrPoint(8000.0, 4.0),
                    FrPoint(10000.0, 1.5),
                    FrPoint(16000.0, -4.0),
                ),
            ),
        )
    }

    private suspend fun seedStarterIems() {
        val chu3Id = iemRepository.saveIem(
            IemProfile(
                brand = "Moondrop",
                model = "Chu III",
                slug = "moondrop-chu-iii",
                driverConfig = "1DD",
                connector = "0.78mm 2-pin",
                isOwned = true,
                isCustom = true,
                source = "Hangout.Audio",
                sourceUrl = "https://graph.hangout.audio/iem/5128/?share=Chu_3",
                notes = "Import B&K 5128 FR CSV or ParametricEQ.txt from Hangout.Audio.",
            ),
        )

        presetRepository.savePreset(
            Preset(
                iemId = chu3Id,
                name = "Balanced Warmth",
                preampDb = -2.5,
                origin = PresetOrigin.BUILTIN,
                isBuiltin = true,
                filters = listOf(
                    EqFilter(index = 0, type = FilterType.LOW_SHELF, freqHz = 105.0, gainDb = 2.0, q = 0.71),
                    EqFilter(index = 1, type = FilterType.PEAK, freqHz = 6000.0, gainDb = -1.5, q = 2.0),
                ),
            ),
        )

        val castorId = iemRepository.saveIem(
            IemProfile(
                brand = "KZ",
                model = "Castor",
                slug = "kz-castor-on-on-off-off",
                variant = "Standard",
                switches = "on-on-off-off",
                driverConfig = "2DD",
                connector = "QDC 2-pin",
                isOwned = true,
                isCustom = false,
                source = "AutoEQ",
                notes = "4-switch DIP model; switch state changes bass response.",
            ),
        )

        presetRepository.savePreset(
            Preset(
                iemId = castorId,
                name = "Harman Clean",
                preampDb = -3.0,
                origin = PresetOrigin.BUILTIN,
                isBuiltin = true,
                filters = listOf(
                    EqFilter(index = 0, type = FilterType.LOW_SHELF, freqHz = 105.0, gainDb = 2.5, q = 0.71),
                    EqFilter(index = 1, type = FilterType.PEAK, freqHz = 3000.0, gainDb = -1.5, q = 1.4),
                ),
            ),
        )
    }
}
