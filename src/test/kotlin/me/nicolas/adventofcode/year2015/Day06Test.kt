package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day06Test {
    private val day = Day06(2015, 6, "Probably a Fire Hazard")

    @Test
    fun partOneExamples() {
        assertEquals(1_000_000, day.partOne("turn on 0,0 through 999,999"))
        assertEquals(1_000, day.partOne("toggle 0,0 through 999,0"))
        val instructions = """
            turn on 0,0 through 999,999
            toggle 0,0 through 999,0
            turn off 499,499 through 500,500
        """.trimIndent()
        assertEquals(998_996, day.partOne(instructions))
    }

    @Test
    fun partTwoExamples() {
        assertEquals(1, day.partTwo("turn on 0,0 through 0,0"))
        assertEquals(2_000_000, day.partTwo("toggle 0,0 through 999,999"))
        assertEquals(0, day.partTwo("turn off 499,499 through 500,500"))
    }
}
