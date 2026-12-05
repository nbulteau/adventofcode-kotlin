package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day04Test {
    private val day = Day04(2015, 4, "The Ideal Stocking Stuffer")

    @Test
    fun partOneExamples() {
        assertEquals(609043, day.partOne("abcdef"))
        assertEquals(1048970, day.partOne("pqrstuv"))
    }
}
