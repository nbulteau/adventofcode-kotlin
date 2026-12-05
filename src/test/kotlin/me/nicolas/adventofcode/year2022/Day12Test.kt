package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day12Test {
    private val day = Day12(2022, 12, "Hill Climbing Algorithm")
    private val test = """
Sabqponm
abcryxxl
accszExk
acctuvwj
abdefghi
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(31, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(29, day.partTwo(test.lines()))
    }
}
