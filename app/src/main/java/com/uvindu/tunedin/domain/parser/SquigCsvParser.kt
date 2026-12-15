package com.uvindu.tunedin.domain.parser

import com.uvindu.tunedin.domain.model.FrPoint

object SquigCsvParser {

    /**
     * Parses 2-column frequency response data (comma, tab, or semicolon separated),
     * such as Hangout.Audio / Squiglink `frequency,raw` exports.
     */
    fun parse(text: String): List<FrPoint> {
        val points = mutableListOf<FrPoint>()

        text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("*") }
            .forEach { line ->
                val parts = line.split(',', '\t', ';').map { it.trim() }
                if (parts.size < 2) return@forEach

                val freq = parts[0].toDoubleOrNull() ?: return@forEach
                val db = parts[1].toDoubleOrNull() ?: return@forEach
                if (freq > 0.0) {
                    points += FrPoint(freqHz = freq, db = db)
                }
            }

        return points.sortedBy { it.freqHz }.distinctBy { it.freqHz }
    }
}
