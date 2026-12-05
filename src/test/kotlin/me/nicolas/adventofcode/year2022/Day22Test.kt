package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day22Test {
    private val test = """
        ...#
        .#..
        #...
        ....
...#.......#
........#...
..#....#....
..........#.
        ...#....
        .....#..
        .#......
        ......#.

10R5L5R10L4R5L5
    """.trimIndent()
    private val boardAndPath = test.split("\n\n")
    private val day = Day22(2022, 22, "Monkey Map", boardAndPath[0], boardAndPath[1])

    @Test
    fun partOne() {
        assertEquals(6_032L, day.partOne())
    }

}
