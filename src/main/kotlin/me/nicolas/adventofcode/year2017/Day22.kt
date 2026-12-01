package me.nicolas.adventofcode.year2017

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2017/day22/data.txt")
    val day = Day22()
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day22(year: Int = 2017, day: Int = 22, title: String = "Day 22") : AdventOfCodeDay(year, day, title) {
    fun partOne(data: String): Any = TODO("Implement part one")

    fun partTwo(data: String): Any = TODO("Implement part two")
}
