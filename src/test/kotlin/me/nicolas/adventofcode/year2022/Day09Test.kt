package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day09Test {
    private val day = Day09(2022, 9, "Rope Bridge")
    private val test = """
R 5
U 8
L 8
D 3
R 17
D 10
L 25
U 20
    """.trimIndent()

    @Test
    fun countsPositionsVisitedByBothRopeLengths() {
        assertEquals(88, day.solve(test.lines(), 2))
        assertEquals(36, day.solve(test.lines(), 10))
    }
}
