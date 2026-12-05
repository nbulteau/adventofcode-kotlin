package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day05/data.txt")
    val day = Day05(2026, 5)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day05(year: Int, day: Int, title: String = "Rhythmic Factory") : AdventOfCodeDay(year, day, title) {

    /**
     * Part One: Sum the distinct values reachable with at most three button presses.
     *
     * Expand the set of values one press at a time, retaining all earlier values
     * so results reached in fewer than three presses are included.
     */
    fun partOne(data: String): Long {
        val buttons = parseButtons(data)
        val reachable = mutableSetOf(0L)
        var currentValues = setOf(0L)

        // Expand the values reachable at each press, retaining earlier results for "at most" three presses.
        repeat(3) {
            currentValues = currentValues.flatMapTo(mutableSetOf()) { value ->
                buttons.map { button -> button(value) }
            }
            // A set prevents counting a value more than once, even if several button sequences produce it.
            reachable += currentValues
        }

        return reachable.sum()
    }

    /**
     * Part Two: Sum all distinct values reachable while the display stays at four digits or fewer.
     *
     * Explore reachable values with a queue. A button result above 9999 is ignored,
     * and each valid value is queued only once to ensure the search terminates.
     */
    fun partTwo(data: String): Long {
        val buttons = parseButtons(data)
        val reachable = mutableSetOf(0L)
        val pendingValues = ArrayDeque<Long>()
        pendingValues.addLast(0L)

        // Explore each reachable display value once; the four-digit limit makes this a finite search.
        while (pendingValues.isNotEmpty()) {
            val value = pendingValues.removeFirst()
            for (button in buttons) {
                val nextValue = button(value)
                // A button that would exceed four digits has no effect on the display.
                if (nextValue > 9999L) continue
                if (reachable.add(nextValue)) {
                    pendingValues.addLast(nextValue)
                }
            }
        }

        return reachable.sum()
    }

    private fun parseButtons(data: String): List<(Long) -> Long> {
        // Extract bracketed button labels and verify that no other input is present.
        val buttonPattern = Regex("""\[([^\]]+)]""")
        val matches = buttonPattern.findAll(data).toList()
        var previousEnd = 0

        val buttons = matches.map { match ->
            require(data.substring(previousEnd, match.range.first).isBlank()) {
                "Unexpected input between buttons"
            }
            previousEnd = match.range.last + 1
            parseButton(match.groupValues[1])
        }

        require(data.substring(previousEnd).isBlank()) { "Unexpected input after buttons" }

        return buttons
    }

    // Convert a button label into the operation it applies to the displayed number.
    private fun parseButton(button: String): (Long) -> Long = when {
        button == "oct" -> { value: Long -> value.toString(8).toLong() }
        button == "bksp" -> { value: Long -> value / 10 }
        button.startsWith("*") -> run {
            val factor = button.drop(1).toLongOrNull()
                ?: throw IllegalArgumentException("Invalid multiplication button: [$button]")
            val operation: (Long) -> Long = { value -> value * factor }
            operation
        }
        button.startsWith("/") -> run {
            val divisor = button.drop(1).toLongOrNull()
                ?.takeIf { it > 0 }
                ?: throw IllegalArgumentException("Invalid division button: [$button]")
            val operation: (Long) -> Long = { value -> value / divisor }
            operation
        }
        "->" in button -> run {
            val (from, to) = button.split("->", limit = 2)

            // Replacement operates on the decimal digits currently shown on the screen.
            val operation: (Long) -> Long = { value ->
                value.toString().replace(from, to).toLong()
            }
            operation
        }
        button.all(Char::isDigit) -> run {
            val appendedDigits = button.toLongOrNull()
                ?: throw IllegalArgumentException("Invalid append button: [$button]")

            val operation: (Long) -> Long = { value ->
                // The initial zero is replaced, rather than kept as a leading digit.
                if (value == 0L) appendedDigits
                else (value.toString() + button).toLong()
            }
            operation
        }
        else -> throw IllegalArgumentException("Invalid button: [$button]")
    }
}
