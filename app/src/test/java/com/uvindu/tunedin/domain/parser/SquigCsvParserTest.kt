package com.uvindu.tunedin.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Test

class SquigCsvParserTest {

    @Test
    fun `parses hangout audio frequency raw csv and skips header`() {
        val csv = """
            frequency,raw
            20.0, -4.2
            1000.0, 0.0
            500.0, -1.5
            # comment line
            20000.0, -12.3
        """.trimIndent()

        val points = SquigCsvParser.parse(csv)

        assertEquals(4, points.size)
        assertEquals(20.0, points[0].freqHz, 1e-6)
        assertEquals(-4.2, points[0].db, 1e-6)
        assertEquals(500.0, points[1].freqHz, 1e-6)
        assertEquals(1000.0, points[2].freqHz, 1e-6)
        assertEquals(20000.0, points[3].freqHz, 1e-6)
    }
}
