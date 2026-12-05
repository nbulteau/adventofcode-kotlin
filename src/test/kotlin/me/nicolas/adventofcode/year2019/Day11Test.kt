package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day11Test {
    private val day = Day11(2019, 11)

    @Test
    fun paintedPanelsExample() {
        val program = listOf(1, 0, 0, 0, 1, 0, 1, 0, 0, 1, 1, 0, 1, 0)
            .flatMap { listOf(104, it) } + 99
        assertEquals(6, day.partOne(program.joinToString(",")))
    }
}
