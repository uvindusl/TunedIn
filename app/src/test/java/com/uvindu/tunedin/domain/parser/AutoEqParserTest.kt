package com.uvindu.tunedin.domain.parser

import com.uvindu.tunedin.domain.model.FilterType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoEqParserTest {

    @Test
    fun `parses preamp and standard AutoEQ filters`() {
        val input = """
            Preamp: -6.2 dB
            Filter 1: ON PK Fc 105 Hz Gain 5.5 dB Q 0.70
            Filter 2: ON LSC Fc 105 Hz Gain 2.0 dB Q 0.70
            Filter 3: OFF HSC Fc 8000 Hz Gain -1.5 dB Q 1.10
            Filter 4: ON LPQ Fc 16000 Hz Q 0.707
        """.trimIndent()

        val result = AutoEqParser.parse(input)

        assertEquals(-6.2, result.preampDb, 1e-6)
        assertEquals(4, result.filters.size)

        assertTrue(result.filters[0].enabled)
        assertEquals(FilterType.PEAK, result.filters[0].type)
        assertEquals(105.0, result.filters[0].freqHz, 1e-6)
        assertEquals(5.5, result.filters[0].gainDb, 1e-6)
        assertEquals(0.70, result.filters[0].q, 1e-6)

        assertEquals(FilterType.LOW_SHELF, result.filters[1].type)

        assertFalse(result.filters[2].enabled)
        assertEquals(FilterType.HIGH_SHELF, result.filters[2].type)
        assertEquals(-1.5, result.filters[2].gainDb, 1e-6)

        assertEquals(FilterType.LOW_PASS, result.filters[3].type)
        assertEquals(0.0, result.filters[3].gainDb, 1e-6)
    }
}
