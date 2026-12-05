package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day03Test {
    private val day = Day03(2015, 3, "Perfectly Spherical Houses in a Vacuum")

    @Test
    fun partOneExamples() {
        assertEquals(2, day.partOne(">"))
        assertEquals(4, day.partOne("^>v<"))
        assertEquals(2, day.partOne("^v^v^v^v^v"))
    }

    @Test
    fun partTwoExamples() {
        assertEquals(3, day.partTwo("^v"))
        assertEquals(3, day.partTwo("^>v<"))
        assertEquals(11, day.partTwo("^v^v^v^v^v"))
    }
}
