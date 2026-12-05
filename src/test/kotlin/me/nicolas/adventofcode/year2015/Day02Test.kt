package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day02Test {
    private val day = Day02(2015, 2)

    @Test
    fun partOneExamples() {
        assertEquals(58, day.partOne("2x3x4"))
        assertEquals(43, day.partOne("1x1x10"))
        assertEquals(101, day.partOne("2x3x4\n1x1x10"))
    }

    @Test
    fun partTwoExamples() {
        assertEquals(34, day.partTwo("2x3x4"))
        assertEquals(14, day.partTwo("1x1x10"))
        assertEquals(48, day.partTwo("2x3x4\n1x1x10"))
    }
}
