package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day05Test {
    private val day = Day05(2022, 5, "Supply Stacks")
    private val test = """
    [D]
[N] [C]
[Z] [M] [P]
 1   2   3

move 1 from 2 to 1
move 3 from 1 to 3
move 2 from 2 to 1
move 1 from 1 to 2
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals("CMZ", day.partOne(test.split("\n\n")))
    }

    @Test
    fun partTwo() {
        assertEquals("MCD", day.partTwo(test.split("\n\n")))
    }
}
