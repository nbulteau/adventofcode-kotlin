package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day02Test {
    private val day = Day02(2022, 2, "Rock Paper Scissors")
    private val test = """
A Y
B X
C Z
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(15, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(12, day.partTwo(test.lines()))
    }
}
