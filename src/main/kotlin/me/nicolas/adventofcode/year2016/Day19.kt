package me.nicolas.adventofcode.year2016

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2016/day19/data.txt")
    val day = Day19(2016, 19)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day19(year: Int, day: Int, title: String = "Day 19") : AdventOfCodeDay(year, day, title) {
    fun partOne(data: String): Any = TODO("Implement part one")

    fun partTwo(data: String): Any = TODO("Implement part two")
}
