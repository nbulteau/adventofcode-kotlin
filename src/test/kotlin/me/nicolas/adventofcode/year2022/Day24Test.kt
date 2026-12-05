package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day24Test {
    private val test = """
#.######
#>>.<^<#
#.<..<<#
#>v.><>#
#<^v^^>#
######.#
    """.trimIndent()
    private val day = Day24(2022, 24, "Blizzard Basin", test.lines())

    @Test
    fun partOne() {
        assertEquals(18, day.partOne())
    }

    @Test
    fun partTwo() {
        assertEquals(54, day.partTwo())
    }
}
