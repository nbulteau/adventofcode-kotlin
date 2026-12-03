package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day03Test {
    private val day = Day03(2026, 3)

    @Test
    fun partOneMapsWithOneSquare() {
        val maps = listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """.trimIndent(),
            """
                .#..#
                .....
                .....
                .#..#
                .....
            """.trimIndent(),
            """
                .....
                .....
                .##..
                .##..
                .....
            """.trimIndent(),
            """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """.trimIndent(),
        )
        for (map in maps) {
            assertEquals(1, day.partOne(map), map)
        }
    }

    @Test
    fun partOneMapsWithTwoSquares() {
        val maps = listOf(
            """
                #..#
                .##.
                .##.
                #..#
            """.trimIndent(),
            """
                #...#
                .....
                ..#.#
                .....
                #.#.#
            """.trimIndent(),
            """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
            """.trimIndent(),
            """
                .##..
                .##.#
                .....
                #.##.
                ..##.
            """.trimIndent(),
        )
        for (map in maps) {
            assertEquals(2, day.partOne(map), map)
        }
    }

    @Test
    fun partOneOverlappingSquares() {
        val map = """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent()
        assertEquals(5, day.partOne(map))
    }

    @Test
    fun partOneFullyForestedGrid() {
        val map = """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent()
        assertEquals(30, day.partOne(map))
    }

    @Test
    fun partTwoMapsWithOneSquare() {
        val maps = listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """.trimIndent(),
            """
                .#...
                ....#
                .....
                #....
                ...#.
            """.trimIndent(),
            """
                ..#..
                .....
                #...#
                .....
                ..#..
            """.trimIndent(),
            """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
            """.trimIndent(),
        )
        for (map in maps) {
            assertEquals(1, day.partTwo(map), map)
        }
    }

    @Test
    fun partTwoMapsWithSixSquares() {
        val maps = listOf(
            """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
            """.trimIndent(),
            """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
            """.trimIndent(),
        )
        for (map in maps) {
            assertEquals(6, day.partTwo(map), map)
        }
    }

    @Test
    fun partTwoIncludesRotatedSquares() {
        val map = """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()
        assertEquals(5, day.partTwo(map))
    }

    @Test
    fun partTwoFullyForestedGrid() {
        val map = """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent()
        assertEquals(196, day.partTwo(map))
    }

    @Test
    fun partTwoWithoutSquares() {
        assertEquals(0, day.partTwo(""))
        assertEquals(0, day.partTwo("#..\n...\n..#"))
    }
}