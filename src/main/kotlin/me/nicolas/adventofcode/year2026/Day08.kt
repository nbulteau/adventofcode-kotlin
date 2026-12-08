package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day08/data.txt")
    val day = Day08(2026, 8)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartOne { day.partOneBis(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day08(year: Int, day: Int, title: String = "Word Pass ") : AdventOfCodeDay(year, day, title) {

    private companion object {
        const val PART_TWO_OFFSET = 100_000_000_000_000L
    }

    /**
     * Builds each successive string by appending the reversed range specified
     * by that step, stopping once the requested password range is available.
     */
    fun partOne(data: String): String {
        val (seed, passwordStart, passwordLength) = parseData(data)
        val passwordEnd = passwordStart + passwordLength - 1

        val extendedSeed = StringBuilder(seed)

        var step = 1
        while (extendedSeed.length.toLong() < passwordEnd) {
            val startIndex = step - 1
            val endIndex = startIndex + step

            for (index in endIndex - 1 downTo startIndex) {
                extendedSeed.append(extendedSeed[index])
            }
            step++
        }

        return extendedSeed.substring((passwordStart - 1).toInt(), passwordEnd.toInt())
    }

    fun partOneBis(data: String): String {
        val (seed, passwordStart, passwordLength) = parseData(data)

        return buildString(passwordLength) {
            repeat(times = passwordLength) { offset ->
                // The input uses one-based positions; characterAt uses zero-based indices.
                append(characterAt(seed, passwordStart - 1 + offset))
            }
        }
    }

    /**
     * Applies the additional start offset, then retrieves only the requested
     * characters. Random access avoids materializing the enormous extended string.
     */
    fun partTwo(data: String): String {
        val (seed, passwordStart, passwordLength) = parseData(data)
        val actualPasswordStart = passwordStart + PART_TWO_OFFSET

        return buildString(capacity = passwordLength) {
            repeat(times = passwordLength) { offset ->
                // The input uses one-based positions; characterAt uses zero-based indices.
                append(characterAt(seed, index = actualPasswordStart - 1 + offset))
            }
        }
    }

    // Parses the input data into a seed string, a password start index, and a password length.
    private fun parseData(data: String): Triple<String, Long, Int> {
        val parameters = mutableMapOf<String, String>()
        data.lineSequence()
            .filter { line -> line.isNotBlank() }
            .forEach { line ->
                val (name, value) = line.split(":", limit = 2)
                    .takeIf { parts -> parts.size == 2 }
                    ?.map(String::trim)
                    ?: throw IllegalArgumentException("Invalid parameter: $line")

                parameters[name] = value
            }

        val seed = parameters["Seed"]
            ?.takeIf { seedPart -> seedPart.matches(Regex("[A-Za-z]+")) }
            ?: throw IllegalArgumentException("Seed must contain only letters")
        val passwordStart = parameters["Password start"]?.toLongOrNull()
            ?.takeIf { it > 0 }
            ?: throw IllegalArgumentException("Password start must be a positive integer")
        val passwordLength = parameters["Password length"]?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?: throw IllegalArgumentException("Password length must be a positive integer")

        return Triple(seed, passwordStart, passwordLength)
    }


    /**
     * Traces a character back through reversed copies until it reaches the seed.
     * The index is zero-based in the extended string.
     * For example, with seed "abcde", index 59 traces back to 9, then 3 ("d"):
     * - Index 59 was added at step 10: lengthAfter(9) = 50 and lengthAfter(10) = 60.
     *   Its offset in the appended block is 59 - 50 = 9, so its source index is
     *   2 * 10 - 2 - 9 = 9.
     * - Index 9 was added at step 3: lengthAfter(2) = 8 and lengthAfter(3) = 11.
     *   Its offset is 9 - 8 = 1, so its source index is 2 * 3 - 2 - 1 = 3.
     * - Index 3 is in the seed, where seed[3] = 'd'.
     *
     */
    private fun characterAt(seed: String, index: Long): Char {
        if (index < seed.length) return seed[index.toInt()]

        /**
         * Calculates the extended string's length after n steps:
         * seed.length + 1 + 2 + ... + n = seed.length + n * (n + 1) / 2.
         * The calculation can overflow Long for sufficiently large step counts.
         */
        fun lengthAfter(steps: Long): Long {
            // Divide the even factor before multiplying to reduce the risk of overflow.
            val first = steps
            val second = steps + 1
            val left = if (first % 2 == 0L) first / 2 else first
            val right = if (first % 2 == 0L) second else second / 2
            val addedLength = left * right

            return seed.length + addedLength
        }

        // Double the upper bound until the extended string contains the index.
        var upperBound = 1L
        while (lengthAfter(steps = upperBound) <= index) {
            upperBound *= 2
        }

        // Binary search for the first step containing the index: a string of length L has indices 0 through L - 1,
        // so its length must be strictly greater.
        var lowerBound = 0L
        while (lowerBound < upperBound) {
            val middle = lowerBound + (upperBound - lowerBound) / 2
            // lengthAfter(middle) is the length of the string after middle steps, so its last index is lengthAfter(middle) - 1.
            if (lengthAfter(steps = middle) > index) {
                upperBound = middle
            } else {
                lowerBound = middle + 1
            }
        }

        val step = lowerBound
        val previousLength = lengthAfter(steps = step - 1)

        // Step n copies indices n - 1 through 2n - 2 in reverse order.
        // The appended block starts at previousLength, and its first character
        // comes from index 2n - 2. Subtract the block offset to find the source.
        val offsetInAppendedText = index - previousLength
        val sourceIndex = 2 * step - 2 - offsetInAppendedText

        // The source may itself have been copied in an earlier step.
        return characterAt(seed, sourceIndex)
    }
}