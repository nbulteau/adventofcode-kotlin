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

class Day01(year: Int, day: Int, title: String = "Dusty Shed") : AdventOfCodeDay(year, day, title) {

    fun partOne(data: String): Int {
        val sortedIdsByOccurrences = buildIdsList(data).entries.sortedByDescending { entry -> entry.value }

        return sortedIdsByOccurrences[0].key * sortedIdsByOccurrences[1].key * sortedIdsByOccurrences[2].key
    }

    fun partTwo(data: String): Int {
        val sortedIdsByOccurrences = buildIdsList(data).entries.sortedBy { entry -> entry.value }

        return sortedIdsByOccurrences[0].key * sortedIdsByOccurrences[1].key * sortedIdsByOccurrences[2].key
    }

    private fun buildIdsList(data: String): Map<Int, Int> {
        val ids = data.lineSequence()
            .map { line -> line.trim() }
            .filter { line -> line.isNotEmpty() }
            .map { line -> line.toInt() }
            .toList()

       return ids.groupingBy { it }.eachCount()
    }
}
