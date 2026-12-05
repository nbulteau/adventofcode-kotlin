package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day04Test {
    private val day = Day04(2022, 4, "Camp Cleanup")
    private val test = """
2-4,6-8
2-3,4-5
5-7,7-9
2-8,3-7
6-6,4-6
2-6,4-8
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(2, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(4, day.partTwo(test.lines()))
    }
}
