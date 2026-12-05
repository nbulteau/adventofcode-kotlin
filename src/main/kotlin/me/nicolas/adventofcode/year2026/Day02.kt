package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day02/data.txt")
    val day = Day02(2026, 2)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
    prettyPrintPartTwo { day.partTwoOptimised(data) }
}

class Day02(year: Int, day: Int, title: String = "Fulminating Farmland") : AdventOfCodeDay(year, day, title) {

    private val colorOrder = "roygbv"
    private val colorIndices = colorOrder.withIndex().associate { (index, color) -> color to index }

    private fun distance(from: Int, to: Int): Int = (to - from + colorOrder.length - 1) % colorOrder.length + 1

    /**
     * Part One: Sum the distance traveled while following the color instructions.
     *
     * Start at red and add the forward distance around the color cycle for each next color.
     */
    fun partOne(data: String): Int {
        val instructions = data.trim()

        var totalDistance = 0
        var currentColorIndex = colorIndices.getValue('r')
        for (nextColor in instructions) {
            val nextColorIndex = colorIndices.getValue(nextColor)
            totalDistance += distance(currentColorIndex, nextColorIndex)
            currentColorIndex = nextColorIndex
        }

        return totalDistance
    }

    /**
     * Part Two: Reorder the instructions to travel as far as possible at each step.
     *
     * Repeatedly choose the remaining color farthest ahead from the current color,
     * adding that distance before moving to the selected color.
     */
    fun partTwo(data: String): Int {
        val instructions = data.trim()

        val remainingInstructions = instructions.groupingBy { char -> char }.eachCount().toMutableMap()
        var currentColorIndex = colorIndices.getValue('r')
        var totalDistance = 0

        repeat(instructions.length) {
            var nextColor: Char? = null
            var greatestDistance = Int.MIN_VALUE
            for ((color, count) in remainingInstructions) {
                if (count == 0) continue

                val colorIndex = colorIndices.getValue(color)
                val candidateDistance = distance(currentColorIndex, colorIndex)
                if (candidateDistance > greatestDistance) {
                    nextColor = color
                    greatestDistance = candidateDistance
                }
            }

            val selectedColor = checkNotNull(nextColor)
            val selectedColorIndex = colorIndices.getValue(selectedColor)
            totalDistance += greatestDistance
            // Decrement the count of remaining instructions for the selected color
            remainingInstructions[selectedColor] = remainingInstructions.getValue(selectedColor) - 1
            currentColorIndex = selectedColorIndex
        }

        return totalDistance
    }

    /**
     * Part Two: Compute the same greedy route using color counts instead of individual instructions.
     *
     * Once a color is selected, every additional occurrence of it adds one full cycle
     * to the distance, so its contribution can be calculated in one step.
     */
    fun partTwoOptimised(data: String): Int {
        val counts = IntArray(colorOrder.length)
        for (color in data.trim()) {
            counts[colorIndices.getValue(color)]++
        }

        var currentColorIndex = colorIndices.getValue('r')
        var totalDistance = 0
        // After red, the furthest remaining color is the preceding one in the cycle.
        for (offset in colorOrder.indices) {
            val colorIndex = (colorOrder.length - offset) % colorOrder.length
            val count = counts[colorIndex]
            if (count == 0) continue

            totalDistance += distance(currentColorIndex, colorIndex) + (count - 1) * colorOrder.length
            currentColorIndex = colorIndex
        }

        return totalDistance
    }
}
