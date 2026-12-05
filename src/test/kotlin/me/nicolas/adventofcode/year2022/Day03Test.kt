package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day03Test {
    private val day = Day03(2022, 3, "Rucksack Reorganization")
    private val test = """
vJrwpWtwJgWrhcsFMMfFFhFp
jqHRNqRjqzjGDLGLrsFMfFZSrLrFZsSL
PmmdzqPrVvPwwTWBwg
wMqvLMZHhHMvwLHjbvcjnnSBnvTQFn
ttgJtRGJQctTZtZT
CrZsJsPPZsGzwwsLwLmpwMDw
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(157, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(70, day.partTwo(test.lines()))
    }
}
