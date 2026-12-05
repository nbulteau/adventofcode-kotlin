package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day04/data.txt")
    val day = Day04(2026, 4)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day04(year: Int, day: Int, title: String = "Perilous Pier") : AdventOfCodeDay(year, day, title) {


    /**
     * Part One: Sum the shortest instruction length that can produce each barcode.
     *
     * For every non-empty input line, test instruction lengths from shortest to longest
     * and add the first length that is compatible with the barcode.
     */
    fun partOne(data: String): Int {
        var result = 0

        for (line in data.lines()) {
            val barcode = line.trim()
            if (barcode.isEmpty()) continue

            // Find the minimum instruction length that can print the barcode
            result += (1..barcode.length).first { instructionLength ->
                barcode.canBePrintedWith(instructionLength)
            }
        }

        return result
    }

    /**
     * Part Two: Find the shortest instruction length for the barcode formed by all input lines.
     *
     * Join the non-empty lines, then find the smallest repeating instruction length
     * that can produce the combined barcode.
     */
    fun partTwo(data: String): Int {
        val oneBarcode = data.lines()
            .map { line -> line.trim() }
            .filter { line -> line.isNotEmpty() }
            .joinToString(separator = "")

        val result = (1..oneBarcode.length).first { instructionLength ->
            oneBarcode.canBePrintedWith(instructionLength)
        }

        return result
    }

    // Check if a barcode can be printed with a given instruction length
    private fun String.canBePrintedWith(instructionLength: Int): Boolean {
        // '?' marks positions with no known color constraint; any color can be chosen there.
        val instruction = CharArray(instructionLength) { '?' }

        for (index in indices) {
            val color = this[index]
            if (color == '?') continue

            // Determine the position in the instruction sequence for this color
            val instructionIndex = index % instructionLength

            // If the instruction already has a color at this position, it must match the current color; otherwise, we can set it.
            if (instruction[instructionIndex] != '?' && instruction[instructionIndex] != color) {
                return false
            }
            instruction[instructionIndex] = color
        }

        return true
    }
}
