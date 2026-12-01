package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day01/data.txt")
    val day = Day01(2026, 1)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day01(year: Int, day: Int, title: String = "Day 1") : AdventOfCodeDay(year, day, title) {
    fun partOne(data: String): Any = TODO("Implement part one")

    fun partTwo(data: String): Any = TODO("Implement part two")
}
