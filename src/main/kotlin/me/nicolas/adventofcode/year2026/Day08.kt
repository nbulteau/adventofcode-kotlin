package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day08/data.txt")
    val day = Day08(2026, 8)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day08(year: Int, day: Int, title: String = "Day 8") : AdventOfCodeDay(year, day, title) {
    /** Part One: Puzzle-specific behavior has not been implemented yet. */
    fun partOne(data: String): Any = TODO("Implement part one")

    /** Part Two: Puzzle-specific behavior has not been implemented yet. */
    fun partTwo(data: String): Any = TODO("Implement part two")
}
