package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day17Test {
    private val test = """
>>><<><>><<<>><>>><<<>>><<<><<<>><>><<>>
    """.trimIndent()
    private val day = Day17Pouet(2022, 17, "Pyroclastic Flow", test)

    @Test
    fun partOne() {
        assertEquals(3_068L, day.partOne(2022))
    }

    @Test
    fun partTwo() {
        assertEquals(1_514_285_714_288L, day.partTwo(1_000_000_000_000L))
    }
}
