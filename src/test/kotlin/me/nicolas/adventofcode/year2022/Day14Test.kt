package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day14Test {
    private val day = Day14(2022, 14, "Regolith Reservoir")
    private val test = """
498,4 -> 498,6 -> 496,6
503,4 -> 502,4 -> 502,9 -> 494,9
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(24, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(93, day.partTwo(test.lines()))
    }
}
