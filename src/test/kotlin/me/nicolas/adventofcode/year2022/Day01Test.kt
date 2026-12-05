package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day01Test {
    private val day = Day01(2022, 1, "Calorie Counting")
    private val test = """
1000
2000
3000

4000

5000
6000

7000
8000
9000

10000
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(24_000, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(45_000, day.partTwo(test.lines()))
    }
}
