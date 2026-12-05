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

    /**
     * Part One: Count axis-aligned squares whose four corners contain trees.
     *
     * Group trees by row, use each same-row pair as the top corners, and check
     * whether the two corresponding bottom corners also contain trees.
     */
    fun partOne(data: String): Int {
        val trees = buildTrees(data)
        // Create a set for O(1) lookups of tree coordinates
        val treeLookup = trees.toHashSet()

        // Part one counts only axis-aligned squares: their top edge is a pair of trees in the same row.
        // Grouping by row avoids testing pairs that cannot form that edge.
        val treesByRow = trees.groupBy { (_, y) -> y }
        var squares = 0

        for ((y, row) in treesByRow) {
            val columns = row.map { (x, _) -> x }

            for (left in columns.indices) {
                // For each pair of trees in the same row, check if they can form the top corners of a square
                for (right in left + 1 until columns.size) {
                    val x1 = columns[left]
                    val x2 = columns[right]
                    // A square's side length is the horizontal distance between its top corners.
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

    /**
     * Part Two: Count squares in any orientation whose four corners contain trees.
     *
     * Treat each pair of trees as a candidate side, rotate its vector by 90 degrees
     * to locate the other two corners, and count the square when both are occupied.
     */
    fun partTwo(data: String): Int {
        val trees = buildTrees(data)
        // Create a set for O(1) lookups of tree coordinates
        val treeLookup = trees.toHashSet()

        // Part two also counts tilted squares, so consider every pair of trees as a candidate edge.
        var squares = 0
        for ((x, y) in trees) {
            for ((otherX, otherY) in trees) {
                // The pair defines one side; rotating its vector 90 degrees gives the offset to the other side.
                val dx = otherX - x
                val dy = otherY - y
                // Keep one consistent edge orientation to avoid counting the same square in reverse.
                if (dx <= 0 || dy < 0) continue

                // The rotated vector locates the remaining two corners; both must contain trees.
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
