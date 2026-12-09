package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.test.assertEquals

class Day09Test {
    private val day = Day09(2026, 9)

    @Test
    fun partOneCalculatesPrintTimeForTheSmallExample() {
        val mainboard = """
            F-7
            |#|
            L-J
        """.trimIndent()

        assertEquals(50104L, day.partOne(mainboard))
    }

    @Test
    fun partOneCalculatesPrintTimeForTheExampleWithDeductibleTraces() {
        val mainboard = """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()

        assertEquals(290521L, day.partOne(mainboard))
    }

    @Test
    fun partOneCalculatesPrintTimeForTheLargerExample() {
        val mainboard = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent()

        assertEquals(1853455L, day.partOne(mainboard))
    }

    @Test
    fun partTwoCalculatesPrintTimeForTheSmallExample() {
        val mainboard = """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()

        assertEquals(662985L, day.partTwo(mainboard))
    }

    @Test
    fun partTwoCalculatesPrintTimeForTheLargerExample() {
        val mainboard = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent()

        assertEquals(2663193L, day.partTwo(mainboard))
    }

    @Test
    fun partTwoCalculatesPrintTimeForThePuzzleInput() {
        val input = readFileDirectlyAsText("/year2026/day09/data.txt")

        assertEquals(8696750819L, day.partTwo(input))
    }
}
