package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.test.assertEquals

class Day06Test {
    private val day = Day06(2026, 6)

    @Test
    fun alternativeSolutionsMatchThePuzzleInput() {
        val data = readFileDirectlyAsText("/year2026/day06/data.txt")
        assertEquals(1360, day.partOneBis(data))
        assertEquals(day.partTwo(data), day.partTwoBis(data))
    }

    @Test
    fun partOneFindsTheLightInTheMiddleOfTheGrid() {
        val example = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()

        assertEquals(6, day.partOne(example))
        assertEquals(6, day.partOneBis(example))
    }

    @Test
    fun partTwoFindsTheCoordinatesOfTheExampleTargetLight() {
        val example = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()
        val calibration = mapOf(
            1 to (11 to 20),
            2 to (10 to 22),
            3 to (12 to 20),
        )

        assertEquals(
            12 to 22,
            day.partTwo(example, targetLightId = 7, calibration = calibration),
        )
        assertEquals(12 to 22, day.partTwoBis(example, targetLightId = 7, calibration = calibration))
    }

}
