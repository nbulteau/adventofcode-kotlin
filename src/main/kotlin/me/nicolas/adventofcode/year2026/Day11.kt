package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import java.util.TreeMap

fun main() {
    val data = readFileDirectlyAsText("/year2026/day11/data.txt")
    val day = Day11(2026, 11)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day11(year: Int, day: Int, title: String = "Sprawling Warehouse") : AdventOfCodeDay(year, day, title) {

    private companion object {
        // Both patterns capture the instruction value first, then the optional comparison and limit.
        val ADD_INSTRUCTION = Regex("""acc = acc \+ ([+-]?\d+)(?: if acc ([<>]) ([+-]?\d+))?""")
        val SUBTRACT_INSTRUCTION = Regex("""acc = ([+-]?\d+) - acc(?: if acc ([<>]) ([+-]?\d+))?""")
    }

    private enum class Operation {
        ADD,
        SUBTRACT_FROM,
    }

    private enum class Comparison {
        LESS_THAN,
        GREATER_THAN,
    }

    private data class Condition(val comparison: Comparison, val value: Long) {
        fun matches(accumulator: Long): Boolean = when (comparison) {
            Comparison.LESS_THAN -> accumulator < value
            Comparison.GREATER_THAN -> accumulator > value
        }
    }

    private data class Instruction(
        val operation: Operation,
        val value: Long,
        val condition: Condition?,
    ) {
        fun execute(accumulator: Long): Long = when (operation) {
            Operation.ADD -> accumulator + value
            Operation.SUBTRACT_FROM -> value - accumulator
        }

    }

    /** A half-open interval; null start/end represent negative/positive infinity. */
    private data class ValueRange(val start: Long?, val endExclusive: Long?)

    /** Every accumulator in this range is reached by [count] different location IDs. */
    private data class WeightedRange(val range: ValueRange, val count: Long)

    /**
     * Run the program forward from item ID 2026. For each instruction, test its condition against
     * the accumulator before executing it; a false condition leaves the accumulator unchanged.
     * The accumulator uses Long, which is sufficient for the values in the puzzle input.
     */
    fun partOne(data: String): Long {
        return parseProgram(data).fold(initial = 2026L) { accumulator, instruction ->
            if (instruction.condition?.matches(accumulator) != false) {
                instruction.execute(accumulator)
            } else {
                accumulator
            }
        }
    }

    /**
     * The explicit candidate approach starts with {2026} and walks backward through the program.
     * For each candidate output y, the executed branch proposes y - X for acc + X, or X - y for
     * X - acc. Keep that input only if it satisfies the instruction's condition (when present).
     * A conditional instruction also admits the unchanged input y when its condition is false
     * for y. Deduplicate the candidates after each reverse step, then count the starting IDs.
     * Although exact, this can double the candidate set at many steps and exhaust time and memory.
     *
     * Instead of materializing those candidates, the implementation below counts them indirectly:
     * Propagate the full set of possible starting IDs through the program as a piecewise-constant
     * distribution. Each range stores how many starting IDs currently map to every accumulator in
     * it. Conditional instructions split ranges at their threshold; applying each branch and then
     * summing overlapping output ranges counts collisions without enumerating individual IDs.
     */
    fun partTwo(data: String): Long {
        val program = parseProgram(data)
        var distribution = listOf(WeightedRange(ValueRange(start = null, endExclusive = null), count = 1))
        for (instruction in program) {
            distribution = apply(instruction, distribution)
        }

        return distribution.singleOrNull { it.range.contains(2026L) }?.count ?: 0L
    }

    private fun apply(instruction: Instruction, distribution: List<WeightedRange>): List<WeightedRange> {
        val outputs = mutableListOf<WeightedRange>()
        distribution.forEach { weightedRange ->
            val condition = instruction.condition
            if (condition == null) {
                outputs.add(weightedRange.map(instruction))
            } else {
                val (executedRange, skippedRange) = weightedRange.range.split(condition)
                executedRange?.let { outputs.add(WeightedRange(it.map(instruction), weightedRange.count)) }
                skippedRange?.let { outputs.add(WeightedRange(it, weightedRange.count)) }
            }
        }
        return combineOverlaps(outputs)
    }

    /** Split the range into values that satisfy the strict condition and those that do not. */
    private fun ValueRange.split(condition: Condition): Pair<ValueRange?, ValueRange?> {
        val boundary = when (condition.comparison) {
            Comparison.LESS_THAN -> condition.value
            Comparison.GREATER_THAN -> Math.addExact(condition.value, 1L)
        }
        val lower = ValueRange(start = null, endExclusive = boundary)
        val upper = ValueRange(start = boundary, endExclusive = null)
        val lowerPart = intersect(this, lower)
        val upperPart = intersect(this, upper)
        return if (condition.comparison == Comparison.LESS_THAN) {
            lowerPart to upperPart
        } else {
            upperPart to lowerPart
        }
    }

    private fun intersect(first: ValueRange, second: ValueRange): ValueRange? {
        val start = when {
            first.start == null -> second.start
            second.start == null -> first.start
            else -> maxOf(first.start, second.start)
        }
        val end = when {
            first.endExclusive == null -> second.endExclusive
            second.endExclusive == null -> first.endExclusive
            else -> minOf(first.endExclusive, second.endExclusive)
        }
        return if (start != null && end != null && start >= end) null else ValueRange(start, end)
    }

    /** Map a whole interval through one arithmetic instruction; both operations have slope ±1. */
    private fun ValueRange.map(instruction: Instruction): ValueRange = when (instruction.operation) {
        Operation.ADD -> ValueRange(
            start = start?.let { Math.addExact(it, instruction.value) },
            endExclusive = endExclusive?.let { Math.addExact(it, instruction.value) },
        )
        Operation.SUBTRACT_FROM -> ValueRange(
            start = endExclusive?.let { Math.addExact(Math.subtractExact(instruction.value, it), 1L) },
            endExclusive = start?.let { Math.addExact(Math.subtractExact(instruction.value, it), 1L) },
        )
    }

    private fun WeightedRange.map(instruction: Instruction): WeightedRange =
        WeightedRange(range.map(instruction), count)

    /**
     * Overlay output intervals with a sweep line. At each endpoint, update the active count so
     * overlapping ranges become disjoint ranges whose weights are the sum of their preimages.
     */
    private fun combineOverlaps(ranges: List<WeightedRange>): List<WeightedRange> {
        val changes = TreeMap<Long, Long>()
        var activeCount = 0L
        ranges.forEach { (range, count) ->
            if (range.start == null) {
                activeCount += count
            } else {
                changes.merge(range.start, count, Long::plus)
            }
            range.endExclusive?.let { end -> changes.merge(end, -count, Long::plus) }
        }

        val combined = mutableListOf<WeightedRange>()
        var previousEndpoint: Long? = null
        changes.forEach { (endpoint, change) ->
            if (activeCount > 0) {
                combined.add(WeightedRange(ValueRange(previousEndpoint, endpoint), activeCount))
            }
            activeCount += change
            previousEndpoint = endpoint
        }
        if (activeCount > 0) {
            combined.add(WeightedRange(ValueRange(previousEndpoint, null), activeCount))
        }
        return combined
    }

    private fun ValueRange.contains(value: Long): Boolean =
        (start == null || value >= start) && (endExclusive == null || value < endExclusive)

    private fun parseProgram(data: String): List<Instruction> {
        val instructions = data.lineSequence().mapIndexedNotNull { index, rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) {
                return@mapIndexedNotNull null
            }

            val match = ADD_INSTRUCTION.matchEntire(line)?.let { Operation.ADD to it }
                ?: SUBTRACT_INSTRUCTION.matchEntire(line)?.let { Operation.SUBTRACT_FROM to it }
                ?: error("Invalid instruction on line ${index + 1}: $line")

            val (operation, groups) = match
            // Group 2 is absent for an unconditional instruction; group 3 is its threshold.
            val condition = groups.groups[2]?.value?.let { comparison ->
                Condition(
                    comparison = when (comparison) {
                        "<" -> Comparison.LESS_THAN
                        ">" -> Comparison.GREATER_THAN
                        else -> error("Unsupported comparison: $comparison")
                    },
                    value = groups.groupValues[3].toLong(),
                )
            }
            Instruction(operation, groups.groupValues[1].toLong(), condition)
        }.toList()

        require(instructions.isNotEmpty()) { "Program must contain at least one instruction" }
        return instructions
    }

}
