package me.nicolas.adventofcode.year2022

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import java.util.*

fun main() {

    val data = readFileDirectlyAsText("/year2022/day05/data.txt")

    val lines = data.split("\n\n")

    val day = Day05(2022, 5, "Supply Stacks")
    prettyPrintPartOne { day.partOne(lines) }
    prettyPrintPartTwo { day.partTwo(lines) }
}

internal class Day05(year: Int, day: Int, title: String) : AdventOfCodeDay(year, day, title) {

    fun partOne(lines: List<String>): String {
        val stacksOfCrates = buildStacksOfCrates(lines)

        val moves = lines.last().split("\n")
        for (move in moves) {
            // Get all integers
            val (quantity, from, to) = "(\\d+)".toRegex().findAll(move).map { it.value.toInt() }.toList()
            repeat(quantity) {
                stacksOfCrates[to - 1].push(stacksOfCrates[from - 1].pop())
            }
        }

        return stacksOfCrates.joinToString("") { it.peek() }.filter { it.isLetter() }
    }

    fun partTwo(lines: List<String>): String {
        val stacksOfCrates = buildStacksOfCrates(lines)

        val moves = lines.last().split("\n")
        for (move in moves) {
            // Get all integers
            val (quantity, from, to) = "(\\d+)".toRegex().findAll(move).map { it.value.toInt() }.toList()
            val toPush = (1..quantity).map { stacksOfCrates[from - 1].pop() }.reversed()
            stacksOfCrates[to - 1].addAll(toPush)
        }

        return stacksOfCrates.joinToString("") { it.peek() }.filter { it.isLetter() }
    }

    private fun buildStacksOfCrates(lines: List<String>): List<Stack<String>> {
        val drawing = lines.first().split("\n")
        val stackCount = drawing.last().trim().split(Regex("\\s+")).size
        val stacks = drawing
            .reversed()
            .drop(1)
            .map { it.windowed(3, 4) }

        val stacksOfCrates = List(stackCount) { Stack<String>() }
        for (line in stacks) {
            for (index in stacksOfCrates.indices) {
                val crate = line.getOrNull(index)
                if (!crate.isNullOrBlank()) {
                    stacksOfCrates[index].push(crate)
                }
            }
        }

        return stacksOfCrates
    }
}
