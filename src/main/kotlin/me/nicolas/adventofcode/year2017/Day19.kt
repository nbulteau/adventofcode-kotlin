package me.nicolas.adventofcode.year2017

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2017/day19/data.txt")
    val day = Day19()
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day19(year: Int = 2017, day: Int = 19, title: String = "Day 19") : AdventOfCodeDay(year, day, title) {
    fun partOne(data: String): Any = TODO("Implement part one")

    fun partTwo(data: String): Any = TODO("Implement part two")
}
