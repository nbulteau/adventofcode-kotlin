package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day05Test {
    private val day = Day05(2019, 5)
    private val test = """
3,0,4,0,99
    """.trimIndent()

    @Test
    fun partOneRunsTheDiagnosticProgram() {
        assertEquals(1L, day.partOne(test.split(",").map(String::toLong)))
    }

    @Test
    fun partTwoRunsTheDiagnosticProgram() {
        assertEquals(5L, day.partTwo(test.split(",").map(String::toLong)))
    }
}
