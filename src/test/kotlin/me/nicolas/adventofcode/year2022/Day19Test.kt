package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day19Test {
    private val test = """
Blueprint 1: Each ore robot costs 4 ore. Each clay robot costs 2 ore. Each obsidian robot costs 3 ore and 14 clay. Each geode robot costs 2 ore and 7 obsidian.
Blueprint 2: Each ore robot costs 2 ore. Each clay robot costs 3 ore. Each obsidian robot costs 3 ore and 8 clay. Each geode robot costs 3 ore and 12 obsidian.
    """.trimIndent()
    private val day = Day19(2022, 19, "Not Enough Minerals", test.lines())

    @Test
    fun partOne() {
        assertEquals(33, day.partOne(24))
    }

    @Test
    fun partTwo() {
        assertEquals(108, day.partTwo(24))
    }
}
