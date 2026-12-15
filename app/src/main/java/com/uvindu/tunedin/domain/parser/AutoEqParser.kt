package com.uvindu.tunedin.domain.parser

import com.uvindu.tunedin.domain.model.EqFilter
import com.uvindu.tunedin.domain.model.FilterType

data class ParsedAutoEq(
    val preampDb: Double,
    val filters: List<EqFilter>,
)

object AutoEqParser {

    private val preampRegex = Regex("""^Preamp:\s*([+-]?\d+(?:\.\d+)?)\s*dB""", RegexOption.IGNORE_CASE)
    private val filterRegex = Regex(
        """^Filter\s+\d+:\s*(ON|OFF)\s+(PK|LSC|HSC|LP|LPQ|HP|HPQ)\s+Fc\s+(\d+(?:\.\d+)?)\s*Hz(?:\s+Gain\s+([+-]?\d+(?:\.\d+)?)\s*dB)?(?:\s+Q\s+(\d+(?:\.\d+)?))?""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(text: String, presetId: Long = 0): ParsedAutoEq {
        var preampDb = 0.0
        val filters = mutableListOf<EqFilter>()

        text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .forEach { line ->
                preampRegex.find(line)?.let { match ->
                    preampDb = match.groupValues[1].toDoubleOrNull() ?: preampDb
                    return@forEach
                }

                filterRegex.find(line)?.let { match ->
                    val enabled = match.groupValues[1].equals("ON", ignoreCase = true)
                    val type = mapFilterType(match.groupValues[2])
                    val freqHz = match.groupValues[3].toDoubleOrNull() ?: return@forEach
                    val gainDb = match.groupValues[4].toDoubleOrNull() ?: 0.0
                    val q = match.groupValues[5].toDoubleOrNull() ?: 0.707

                    filters += EqFilter(
                        presetId = presetId,
                        index = filters.size,
                        enabled = enabled,
                        type = type,
                        freqHz = freqHz,
                        gainDb = gainDb,
                        q = q,
                    )
                }
            }

        return ParsedAutoEq(preampDb = preampDb, filters = filters)
    }

    private fun mapFilterType(code: String): FilterType = when (code.uppercase()) {
        "PK" -> FilterType.PEAK
        "LSC" -> FilterType.LOW_SHELF
        "HSC" -> FilterType.HIGH_SHELF
        "LP", "LPQ" -> FilterType.LOW_PASS
        "HP", "HPQ" -> FilterType.HIGH_PASS
        else -> FilterType.PEAK
    }
}
