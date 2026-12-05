package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day18Test {
    private val test = """
2,2,2
1,2,2
3,2,2
2,1,2
2,3,2
2,2,1
2,2,3
2,2,4
2,2,6
1,2,5
3,2,5
2,1,5
2,3,5
    """.trimIndent()
    private val day = Day18(2022, 18, "Boiling Boulders", test.lines())

    @Test
    fun partOne() {
        assertEquals(64, day.partOne())
    }

    @Test
    fun partTwo() {
        assertEquals(58, day.partTwo())
    }
}
