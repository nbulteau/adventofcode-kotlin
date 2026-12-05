package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day03Test {
    private val day = Day03(2019, 3)
    private val test = """
R98,U47,R26,D63,R33,U87,L62,D20,R33,U53,R51
U98,R91,D20,R16,D67,R40,U7,R15,U6,R7
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(135, day.partOne(test))
    }

    @Test
    fun partTwo() {
        assertEquals(410, day.partTwo(test))
    }
}
