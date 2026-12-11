package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.test.Test
import kotlin.test.assertEquals

class Day11Test {
    private val day = Day11(2026, 11)

    @Test
    fun partOneFindsTheLocationInTheExample() {
        val program = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.trimIndent()

        assertEquals(3545L, day.partOne(program))
    }

    @Test
    fun partOneUsesStrictConditionsAndEvaluatesThemBeforeTheInstruction() {
        val program = """
            acc = acc + 10 if acc < 2026
            acc = 2036 - acc if acc > 2025
            acc = acc + 5 if acc > 10
            acc = acc + -3 if acc < 11
        """.trimIndent()

        assertEquals(7L, day.partOne(program))
    }

    @Test
    fun partTwoCountsEveryLocationInTheExample() {
        val program = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.trimIndent()

        assertEquals(40L, day.partTwo(program))
    }

    @Test
    fun partTwoIncludesNegativeLocationsAndSkippedConditionalInstructions() {
        val program = "acc = acc + 2036 if acc < 0"

        assertEquals(2L, day.partTwo(program))
    }

    @Test
    fun partOneIgnoresBlankLinesIncludingTheTrailingNewline() {
        val program = """
            acc = acc + 1
            acc = 2027 - acc
        """.trimIndent()

        assertEquals(0L, day.partOne(program))
    }

    @Test
    fun partTwoProcessesThePuzzleInput() {
        val input = readFileDirectlyAsText("/year2026/day11/data.txt")

        assertEquals(155439761028580L, day.partTwo(input))
    }
}
