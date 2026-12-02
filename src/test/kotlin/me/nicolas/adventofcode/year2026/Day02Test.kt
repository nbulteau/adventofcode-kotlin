package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Day02Test {
    private val day = Day02(2026, 2)

    @Test
    fun partOne1() {
        val test = "obbvb"
        assertEquals(16, day.partOne(test))
    }

    @Test
    fun partOne2() {
        val test = "roygbv"
        assertEquals(11, day.partOne(test))
    }

    @Test
    fun partOne3() {
        val test = "vbgyor"
        assertEquals(30, day.partOne(test))
    }

    @Test
    fun partOne4() {
        val test = "vvvvvv"
        assertEquals(35, day.partOne(test))
    }

    @Test
    fun partTwo1() {
        val test = "rybryb"
        assertEquals(32, day.partTwo(test))
    }

    @Test
    fun partTwoExamples() {
        assertEquals(33, day.partTwo("vrvbvg"))
        assertEquals(55, day.partTwo("groovyyoyo"))
        assertEquals(103, day.partTwo("roygbvroygbvroygbv"))
    }

    @Test
    fun surroundingWhitespaceIsIgnored() {
        assertEquals(16, day.partOne(" \nobbvb\r\n"))
        assertEquals(32, day.partTwo(" \nrybryb\r\n"))
    }

    @Test
    fun invalidInstructionsAreRejected() {
        for (input in listOf("roxb", "ro\nb")) {
            assertFailsWith<IllegalArgumentException> { day.partOne(input) }
            assertFailsWith<IllegalArgumentException> { day.partTwo(input) }
        }
    }

    @Test
    fun partTwoOptimisedExamples() {
        assertEquals(32, day.partTwoOptimised("rybryb"))
        assertEquals(33, day.partTwoOptimised("vrvbvg"))
        assertEquals(55, day.partTwoOptimised("groovyyoyo"))
        assertEquals(103, day.partTwoOptimised("roygbvroygbvroygbv"))
        assertEquals(35, day.partTwoOptimised("vvvvvv"))
        assertEquals(0, day.partTwoOptimised(" \n"))
        assertEquals(32, day.partTwoOptimised(" \nrybryb\r\n"))
    }

    @Test
    fun partTwoOptimisedMatchesPartTwoForAllSmallColorCounts() {
        for (combination in 0 until 729) {
            var remaining = combination
            val instructions = buildString {
                for (color in "roygbv") {
                    repeat(remaining % 3) { append(color) }
                    remaining /= 3
                }
            }
            assertEquals(day.partTwo(instructions), day.partTwoOptimised(instructions), instructions)
        }
    }

    @Test
    fun partTwoOptimisedRejectsInvalidInstructions() {
        for (input in listOf("roxb", "ro\nb")) {
            assertFailsWith<NoSuchElementException> { day.partTwoOptimised(input) }
        }
    }
}