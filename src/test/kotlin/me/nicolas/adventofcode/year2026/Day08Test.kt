package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.test.assertEquals

class Day08Test {
    private val day = Day08(2026, 8)

    @Test
    fun partOneFindsThePasswordInTheExample() {
        val example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent()

        assertEquals("dceacbed", day.partOne(example))
    }

    @Test
    fun partTwoFindsThePasswordAtTheLargeOffsetInTheExample() {
        val example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent()

        assertEquals("edebcaac", day.partTwo(example))
    }

    @Test
    fun partTwoFindsThePasswordForThePuzzleInput() {
        val input = readFileDirectlyAsText("/year2026/day08/data.txt")

        assertEquals("wpdtmcsgwpddgmwp", day.partTwo(input))
    }
}
