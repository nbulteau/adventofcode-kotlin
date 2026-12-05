package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day20Test {
    private val day = Day20(2022, 20, "Grove Positioning System")
    private val test = """
1
2
-3
3
-2
0
4
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(3L, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(1_623_178_306L, day.partTwo(test.lines()))
    }
}
