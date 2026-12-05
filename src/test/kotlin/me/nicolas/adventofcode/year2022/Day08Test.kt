package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day08Test {
    private val day = Day08(2022, 8, "Treetop Tree House")
    private val test = """
30373
25512
65332
33549
35390
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(21, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(8, day.partTwo(test.lines()))
    }
}
