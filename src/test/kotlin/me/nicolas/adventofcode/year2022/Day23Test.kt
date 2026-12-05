package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day23Test {
    private val test = """
....#..
..###.#
#...#.#
.#...##
#.###..
##.#.##
.#..#..
    """.trimIndent()
    private val day = Day23(2022, 23, "Unstable Diffusion", test.lines())

    @Test
    fun partOne() {
        assertEquals(110, day.partOne())
    }

    @Test
    fun partTwo() {
        assertEquals(20, day.partTwo())
    }
}
