package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day10/data.txt")
    val day = Day10(2026, 10)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day10(year: Int, day: Int, title: String = "Day 10") : AdventOfCodeDay(year, day, title) {
    /** Part One: Puzzle-specific behavior has not been implemented yet. */
    fun partOne(data: String): Any = TODO("Implement part one")

    /** Part Two: Puzzle-specific behavior has not been implemented yet. */
    fun partTwo(data: String): Any = TODO("Implement part two")
}
