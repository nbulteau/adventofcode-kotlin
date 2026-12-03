package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day03/data.txt")
    val day = Day03(2026, 3)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day03(year: Int, day: Int, title: String = "Foggy Forest") : AdventOfCodeDay(year, day, title) {

    fun partOne(data: String): Int {
        val trees = buildTrees(data)
        // Create a set for O(1) lookups of tree coordinates
        val treeLookup = trees.toHashSet()

        val treesByRow = trees.groupBy { (_, y) -> y }
        var squares = 0

        for ((y, row) in treesByRow) {
            val columns = row.map { (x, _) -> x }

            for (left in columns.indices) {
                // For each pair of trees in the same row, check if they can form the top corners of a square
                for (right in left + 1 until columns.size) {
                    val x1 = columns[left]
                    val x2 = columns[right]
                    val bottomY = y + (x2 - x1)

                    // Check if the bottom corners of the square exist
                    if ((x1 to bottomY) in treeLookup && (x2 to bottomY) in treeLookup) {
                        squares++
                    }
                }
            }
        }

        return squares
    }

    fun partTwo(data: String): Int {
        val trees = buildTrees(data)
        // Create a set for O(1) lookups of tree coordinates
        val treeLookup = trees.toHashSet()

        var squares = 0
        for ((x, y) in trees) {
            // For each tree, check if it can be the top-left corner of a square
            for ((otherX, otherY) in trees) {
                // Calculate the differences in x and y coordinates
                val dx = otherX - x
                val dy = otherY - y
                // Skip if the other tree is not to the right or below the current tree
                if (dx <= 0 || dy < 0) continue

                // Check if the other two corners of the square exist
                if ((x - dy to y + dx) in treeLookup && (otherX - dy to otherY + dx) in treeLookup) {
                    squares++
                }
            }
        }

        return squares
    }

    // Build a row-major list of tree coordinates from the input data
    private fun buildTrees(data: String): List<Pair<Int, Int>> {
        return data.lines().flatMapIndexed { y, line ->
            line.mapIndexedNotNull { x, char ->
                if (char == '#') x to y else null
            }
        }
    }
}
