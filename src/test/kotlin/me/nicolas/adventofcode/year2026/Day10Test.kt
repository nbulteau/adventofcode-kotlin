package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day10Test {
    private val day = Day10(2026, 10, "Icy Expanse")

    private val firstRegion = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################
    """.trimIndent()

    private val secondRegion = """
        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################
    """.trimIndent()

    private val thirdRegion = """
        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent()

    @Test
    fun partOneFindsTheMinimumForTheFirstRegion() {
        assertEquals(28L, day.partOne(firstRegion))
    }

    @Test
    fun partOneFindsTheMinimumForTheSecondRegion() {
        assertEquals(36L, day.partOne(secondRegion))
    }

    @Test
    fun partOneFindsTheMinimumForTheThirdRegion() {
        assertEquals(48L, day.partOne(thirdRegion))
    }

    @Test
    fun partOneMultipliesTheMinimaOfRegionsSeparatedByBlankLines() {
        val example = listOf(firstRegion, secondRegion, thirdRegion).joinToString("\n\n")

        assertEquals(48384L, day.partOne(example))
    }

    @Test
    fun partOneUsesDistinctSheltersEvenWhenRobotsShareTheSameClosestShelter() {
        val region = """
            ########
            #S..@@S#
            ########
        """.trimIndent()

        assertEquals(4L, day.partOne(region))
    }

    @Test
    fun partTwoFindsTheMinimumForTheFirstRegion() {
        assertEquals(21L, day.partTwo(firstRegion))
    }

    @Test
    fun partTwoFindsTheMinimumForTheSecondRegion() {
        assertEquals(16L, day.partTwo(secondRegion))
    }

    @Test
    fun partTwoFindsTheMinimumForTheThirdRegion() {
        assertEquals(34L, day.partTwo(thirdRegion))
    }

    @Test
    fun partTwoMultipliesTheMinimaOfRegionsSeparatedByBlankLines() {
        val example = listOf(firstRegion, secondRegion, thirdRegion).joinToString("\n\n")

        assertEquals(11424L, day.partTwo(example))
    }
}
