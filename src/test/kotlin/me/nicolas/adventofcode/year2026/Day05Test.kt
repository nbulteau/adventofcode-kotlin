package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day05Test {
    private val day = Day05(2026, 5, "Rhythmic Factory")

    @Test
    fun partOneSumsDistinctValuesReachableWithAtMostThreePresses() {
        val buttons = "[9] [*9] [/2] [1->9] [oct] [bksp]"

        assertEquals(4268L, day.partOne(buttons))
    }

    @Test
    fun partOneIncludesValuesProducedByRepeatedButtonPresses() {
        assertEquals(369L, day.partOne("[3]"))
    }

    @Test
    fun partOneAppliesMultiplicationAndFloorDivision() {
        assertEquals(516L, day.partOne("[3] [*2]"))
        assertEquals(399L, day.partOne("[3] [/2]"))
    }

    @Test
    fun partOneCanReplaceZeroOnTheInitialDisplay() {
        assertEquals(8L, day.partOne("[0->8]"))
    }

    @Test
    fun partTwoSumsEveryDistinctValueReachableWithFourDigitLimit() {
        val buttons = "[9] [*9] [/2] [1->9] [oct] [bksp]"

        assertEquals(35332647L, day.partTwo(buttons))
    }

    @Test
    fun partTwoIgnoresButtonsThatWouldExceedFourDigits() {
        assertEquals(0L, day.partTwo("[99999]"))
    }
}
