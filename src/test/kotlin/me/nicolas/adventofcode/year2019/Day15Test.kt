package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day15Test {
    private val day = Day15(2019, 15)
    private val oxygen = Day15.Point(2, 3)
    private val map = """
         ##
        #..##
        #.#..#
        #.O.#
         ###
    """.trimIndent().lines().flatMapIndexed { y, row ->
        row.mapIndexedNotNull { x, cell ->
            val status = when (cell) {
                '#' -> Day15.Status.WALL
                '.' -> Day15.Status.MOVED
                'O' -> Day15.Status.OXYGEN
                else -> null
            }
            status?.let { Day15.Point(x, y) to it }
        }
    }.toMap()

    @Test
    fun shortestPathExample() {
        assertEquals(2, day.findShortestPath(map, Day15.Point(3, 2), oxygen))
    }

    @Test
    fun oxygenFillExample() {
        assertEquals(4, day.fillWithOxygen(map, oxygen))
    }
}
