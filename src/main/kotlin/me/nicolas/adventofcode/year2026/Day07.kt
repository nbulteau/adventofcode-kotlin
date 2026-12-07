package me.nicolas.adventofcode.year2026

import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import java.math.BigInteger

fun main() {
    val data = readFileDirectlyAsText("/year2026/day07/data.txt")
    val day = Day07(2026, 7)

    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartOne { day.partOneOptimized(data) }
    prettyPrintPartOne { day.partOneUsingZ3(data) }
    prettyPrintPartTwo { day.partTwo(data) }
    prettyPrintPartTwo { day.partTwoUsingZ3(data) }
}

class Day07(year: Int, day: Int, title: String = "Lava Flows") : AdventOfCodeDay(year, day, title) {

    private companion object {
        val absolutePattern = Regex(pattern = """([A-Z]+) is at ([+-]?\d+),([+-]?\d+)""")
        val relativePattern = Regex(pattern = """([A-Z]+) is ([+-]?\d+),([+-]?\d+) from ([A-Z]+)""")
        val midpointPattern = Regex(pattern = """([A-Z]+) is between ([A-Z]+) and ([A-Z]+)""")
    }

    // Represents a location in the 2D plane, which can be an absolute coordinate, a relative coordinate, or a midpoint between two named locations.
    internal sealed interface Location {
        // Represents an absolute coordinate in the 2D plane.
        data class Absolute(val x: Int, val y: Int) : Location

        // Represents a coordinate relative to another named location.
        data class Relative(val xOffset: Int, val yOffset: Int, val reference: String) : Location

        // Represents a coordinate that is the midpoint between two named locations.
        data class Midpoint(val first: String, val second: String) : Location
    }

    /** Part One: Puzzle-specific behavior has not been implemented yet. */
    fun partOne(data: String): Pair<Int, Int> {
        val instructions = parseInstructions(data)

        return instructions.resolveLocation("SHOVEL")
    }

    /** Part One: Puzzle-specific behavior has not been implemented yet. */
    fun partOneOptimized(data: String): Pair<Int, Int> {
        val instructions = parseInstructions(data)

        return instructions.resolveLocationOptimized("SHOVEL")
    }

    /** Part One: Solve all location instructions simultaneously with Z3. */
    fun partOneUsingZ3(data: String): Pair<Int, Int> {
        val instructions = parseInstructions(data)

        return solveLocationUsingZ3(instructions, "SHOVEL")
    }

    /** Part Two: Solve the complete location system without an external constraint solver. */
    fun partTwo(data: String): Pair<Int, Int> {
        val instructions = parseInstructions(data)

        return solveLocationWithoutZ3(instructions, "X")
    }

    /**
     * Part Two: X is never defined, and following references one name at a time cannot locate it.
     * Every instruction is a linear equation, including duplicate definitions:
     * - "N is at x,y"            => N = (x, y)
     * - "N is dx,dy from R"      => N - R = (dx, dy)
     * - "N is between A and B"   => 2N - A - B = 0
     * Solving all equations together with Z3 determines X uniquely. Real variables are used because
     * a few unrelated locations lie on half-integer coordinates, which an integer model would reject.
     */
    fun partTwoUsingZ3(data: String): Pair<Int, Int> {
        val instructions = parseInstructions(data)

        return solveLocationUsingZ3(instructions, "X")
    }

    // Exact fractions avoid losing information when midpoint coordinates are not integers.
    private data class Rational(
        val numerator: BigInteger,
        val denominator: BigInteger,
    ) {
        // Cross-multiplication keeps arithmetic exact without converting coordinates to floating point.
        // Add fractions using a common denominator.
        operator fun plus(other: Rational) =
            of(numerator * other.denominator + other.numerator * denominator, denominator * other.denominator)

        // Subtract fractions using a common denominator.
        operator fun minus(other: Rational) =
            of(numerator * other.denominator - other.numerator * denominator, denominator * other.denominator)

        // Multiply the numerators and denominators, then reduce the result.
        operator fun times(other: Rational) = of(numerator * other.numerator, denominator * other.denominator)

        // Divide by multiplying by the reciprocal; of() rejects division by zero.
        operator fun div(other: Rational) = of(numerator * other.denominator, denominator * other.numerator)

        // Negate a fraction without changing its denominator.
        operator fun unaryMinus() = of(-numerator, denominator)

        companion object {
            val ZERO = of(BigInteger.ZERO)
            val ONE = of(BigInteger.ONE)

            // Convert an integer to a fraction with denominator one.
            fun of(value: Int) = of(BigInteger.valueOf(value.toLong()))

            // Store an arbitrary-precision integer as a fraction.
            private fun of(value: BigInteger) = Rational(value, BigInteger.ONE)

            // Keep fractions reduced with a positive denominator so equality is numeric equality.
            private fun of(numerator: BigInteger, denominator: BigInteger): Rational {
                require(denominator != BigInteger.ZERO) { "A rational denominator cannot be zero" }
                if (numerator == BigInteger.ZERO) return ZERO
                val sign = if (denominator.signum() < 0) BigInteger.valueOf(-1) else BigInteger.ONE
                val divisor = numerator.gcd(denominator)
                return Rational(numerator / divisor * sign, denominator.abs() / divisor)
            }
        }
    }

    private data class LinearRow(
        // Sparse coefficients: column index -> coefficient of that location's coordinate.
        val coefficients: MutableMap<Int, Rational>,
        // The equation represented by this row is sum(coefficients * variables) = value.
        var value: Rational,
    )

    private data class LinearExpression(
        // A pivot location is represented as constant + sum(freeCoefficients * free variables).
        val constant: Rational,
        val freeCoefficients: Map<Int, Rational>,
    )

    // Convert each instruction into equations, then use exact Gaussian elimination independently
    // on x and y. A target is determined only if its expression has no free-variable terms.
    private fun solveLocationWithoutZ3(
        instructions: Map<String, List<Location>>,
        target: String,
    ): Pair<Int, Int> {
        val names = buildSet {
            instructions.forEach { (name, definitions) ->
                add(name)
                definitions.forEach { location ->
                    when (location) {
                        is Location.Absolute -> Unit
                        is Location.Relative -> add(location.reference)
                        is Location.Midpoint -> {
                            add(location.first)
                            add(location.second)
                        }
                    }
                }
            }
        }.sorted()
        // A stable index for each name lets equations store coefficients sparsely by integer key.
        val indices = names.withIndex().associate { it.value to it.index }

        // Build a sparse equation system for one coordinate axis.
        fun solveAxis(coordinate: (Location) -> Int): Int {
            val rows = mutableListOf<LinearRow>()

            // Add a coefficient for a location, combining it with any existing coefficient in this row.
            fun addCoefficient(coefficients: MutableMap<Int, Rational>, name: String, value: Rational) {
                val index = indices.getValue(name)
                val updated = (coefficients[index] ?: Rational.ZERO) + value
                if (updated == Rational.ZERO) coefficients.remove(index) else coefficients[index] = updated
            }

            // Convert each instruction into a linear equation row for the current axis.
            instructions.forEach { (name, definitions) ->
                definitions.forEach { location ->
                    val coefficients = mutableMapOf<Int, Rational>()
                    when (location) {
                        // N = coordinate.
                        is Location.Absolute -> addCoefficient(coefficients, name, Rational.ONE)
                        // N = R + offset, rearranged as N - R = offset.
                        is Location.Relative -> {
                            addCoefficient(coefficients, name, Rational.ONE)
                            addCoefficient(coefficients, location.reference, Rational.of(-1))
                        }
                        // N = (A + B) / 2, rearranged to avoid fractional coefficients.
                        is Location.Midpoint -> {
                            addCoefficient(coefficients, name, Rational.of(2))
                            addCoefficient(coefficients, location.first, Rational.of(-1))
                            addCoefficient(coefficients, location.second, Rational.of(-1))
                        }
                    }
                    val value = when (location) {
                        is Location.Absolute -> coordinate(location)
                        is Location.Relative -> coordinate(location)
                        is Location.Midpoint -> 0
                    }
                    rows += LinearRow(coefficients, Rational.of(value))
                }
            }

            // Forward elimination removes existing pivot terms until a row gets a new pivot or
            // reduces to 0 = 0 (redundant) / 0 = nonzero (inconsistent).
            val pivotRows = mutableMapOf<Int, LinearRow>()
            rows.forEach { row ->
                while (row.coefficients.isNotEmpty()) {
                    val pivot = row.coefficients.keys.minOrNull()!!
                    val existing = pivotRows[pivot]
                    if (existing != null) {
                        // Subtract a multiple of the normalized pivot row to cancel this coefficient.
                        val factor = row.coefficients.getValue(pivot)
                        existing.coefficients.forEach { (column, coefficient) ->
                            val updated = (row.coefficients[column] ?: Rational.ZERO) - factor * coefficient
                            if (updated == Rational.ZERO) row.coefficients.remove(column)
                            else row.coefficients[column] = updated
                        }
                        row.value -= factor * existing.value
                    } else {
                        // Normalize the new pivot coefficient to one for simpler later elimination.
                        val factor = row.coefficients.getValue(pivot)
                        row.coefficients.keys.toList().forEach { column ->
                            row.coefficients[column] = row.coefficients.getValue(column) / factor
                        }
                        row.value /= factor
                        pivotRows[pivot] = row
                        break
                    }
                }
                check(row.coefficients.isNotEmpty() || row.value == Rational.ZERO) {
                    "The location instructions are inconsistent"
                }
            }

            // Back-substitute in descending pivot order so right-side pivot variables are already
            // expressed as constants plus any free variables.
            val expressions = mutableMapOf<Int, LinearExpression>()
            pivotRows.keys.sortedDescending().forEach { pivot ->
                val row = pivotRows.getValue(pivot)
                var constant = row.value
                val freeCoefficients = mutableMapOf<Int, Rational>()
                row.coefficients.filterKeys { it != pivot }.forEach { (column, coefficient) ->
                    val known = expressions[column]
                    if (known == null) {
                        freeCoefficients[column] = -coefficient
                    } else {
                        constant -= coefficient * known.constant
                        known.freeCoefficients.forEach { (freeColumn, freeCoefficient) ->
                            val updated =
                                (freeCoefficients[freeColumn] ?: Rational.ZERO) - coefficient * freeCoefficient
                            if (updated == Rational.ZERO) freeCoefficients.remove(freeColumn)
                            else freeCoefficients[freeColumn] = updated
                        }
                    }
                }
                expressions[pivot] = LinearExpression(constant, freeCoefficients)
            }

            val targetIndex = indices[target] ?: throw IllegalStateException("$target is never referenced")
            val result = expressions[targetIndex]
                ?: throw IllegalStateException("The location of $target is not uniquely determined")
            // A remaining free-variable term means multiple valid solutions place the target differently.
            check(result.freeCoefficients.isEmpty()) {
                "The location of $target is not uniquely determined"
            }
            // This API returns integer coordinates even though intermediate locations may be fractional.
            check(result.constant.denominator == BigInteger.ONE) {
                "$target is not on integer coordinates"
            }
            return result.constant.numerator.intValueExact()
        }

        // The equations for x and y have identical coefficients but different absolute values and offsets.
        return solveAxis { location ->
            when (location) {
                is Location.Absolute -> location.x
                is Location.Relative -> location.xOffset
                is Location.Midpoint -> 0
            }
        } to solveAxis { location ->
            when (location) {
                is Location.Absolute -> location.y
                is Location.Relative -> location.yOffset
                is Location.Midpoint -> 0
            }
        }
    }

    // Solve both axes in one Z3 solver and ensure the target's coordinate pair is unique.
    private fun solveLocationUsingZ3(
        instructions: Map<String, List<Location>>,
        target: String,
    ): Pair<Int, Int> = Context().use { context ->
        // Reuse the same pair of Z3 variables whenever an instruction references a location.
        val variables = mutableMapOf<String, Pair<RealExpr, RealExpr>>()

        // Create the x/y variables on first use and return the cached pair thereafter.
        fun variable(name: String) = variables.getOrPut(name) {
            context.mkRealConst("${name}_x") to context.mkRealConst("${name}_y")
        }

        // Encode integer constants as exact Z3 real numerals.
        fun value(number: Int) = context.mkReal(number)

        // Convert each instruction into equations, then use Z3 to solve them simultaneously.
        // Z3 uses real variables because a few unrelated locations lie on half-integer coordinates,
        // which an integer model would reject.
        val solver = context.mkSolver()
        instructions.forEach { (name, definitions) ->
            val (currentX, currentY) = variable(name)
            definitions.forEach { location ->
                when (location) {
                    is Location.Absolute -> {
                        solver.add(context.mkEq(currentX, value(location.x)))
                        solver.add(context.mkEq(currentY, value(location.y)))
                    }

                    is Location.Relative -> {
                        val (referenceX, referenceY) = variable(location.reference)
                        solver.add(
                            context.mkEq(
                                currentX,
                                context.mkAdd(referenceX, value(location.xOffset)),
                            ),
                        )
                        solver.add(
                            context.mkEq(
                                currentY,
                                context.mkAdd(referenceY, value(location.yOffset)),
                            ),
                        )
                    }

                    is Location.Midpoint -> {
                        val (firstX, firstY) = variable(location.first)
                        val (secondX, secondY) = variable(location.second)
                        solver.add(
                            context.mkEq(
                                context.mkMul(value(2), currentX),
                                context.mkAdd(firstX, secondX),
                            ),
                        )
                        solver.add(
                            context.mkEq(
                                context.mkMul(value(2), currentY),
                                context.mkAdd(firstY, secondY),
                            ),
                        )
                    }
                }
            }
        }

        check(solver.check() == Status.SATISFIABLE) { "The location instructions are inconsistent" }
        val (targetX, targetY) = variables[target] ?: throw IllegalStateException("$target is never referenced")

        // Read a model coordinate and reject fractional answers because the API returns integer pairs.
        fun integerValue(expression: RealExpr): Int {
            val solution = solver.model.evaluate(expression, false) as RatNum
            check(solution.denominator.int == 1) { "$target is not on integer coordinates" }
            return solution.numerator.int
        }

        val result = integerValue(targetX) to integerValue(targetY)

        // Exclude the current coordinate pair; any remaining model would prove it is not unique.
        solver.add(
            context.mkNot(
                context.mkAnd(
                    context.mkEq(targetX, value(result.first)),
                    context.mkEq(targetY, value(result.second)),
                ),
            ),
        )
        check(solver.check() == Status.UNSATISFIABLE) { "The location of $target is not uniquely determined" }

        result
    }

    // Resolve the coordinates of a named location using plain recursion (memoized, cycle-safe).
    // Same semantics as resolveLocationOptimized, but each dependency consumes a JVM stack frame,
    // so very long dependency chains may cause a StackOverflowError.
    private fun Map<String, List<Location>>.resolveLocation(name: String): Pair<Int, Int> {
        val resolved = mutableMapOf<String, Pair<Int, Int>>()
        val inProgress = mutableSetOf<String>()

        fun resolve(current: String): Pair<Int, Int>? {
            resolved[current]?.let { return it }
            if (!inProgress.add(current)) return null // cycle

            var result: Pair<Int, Int>? = null
            for (location in this[current].orEmpty()) {
                result = when (location) {
                    is Location.Absolute -> {
                        location.x to location.y
                    }

                    is Location.Relative -> {
                        // Use the plain recursive function to resolve the reference, which may consume a stack frame.
                        resolve(location.reference)?.let { (x, y) ->
                            (x + location.xOffset) to (y + location.yOffset)
                        }
                    }

                    is Location.Midpoint -> {
                        val first = resolve(location.first)
                        val second = first?.let { resolve(location.second) }
                        if (first != null && second != null) {
                            (first.first + second.first) / 2 to (first.second + second.second) / 2
                        } else null
                    }
                }
                if (result != null) break
            }

            inProgress.remove(current)
            // Only cache successes: a failure may be caused by a cycle through an ancestor still in progress.
            if (result != null) {
                resolved[current] = result
            }
            return result
        }

        return resolve(name) ?: throw IllegalStateException("Unable to resolve location of $name")
    }

    // Resolve the coordinates of a named location by following its dependencies (memoized, cycle-safe).
    // When a name has several definitions, the first one that can be fully resolved is used.
    private fun Map<String, List<Location>>.resolveLocationOptimized(name: String): Pair<Int, Int> =
        resolveLocationOptimizedOrNull(name)
            ?: throw IllegalStateException("Unable to resolve location of $name")

    private fun Map<String, List<Location>>.resolveLocationOptimizedOrNull(name: String): Pair<Int, Int>? {
        val resolved = mutableMapOf<String, Pair<Int, Int>?>()
        val inProgress = mutableSetOf<String>()

        // Recursive function to resolve a location, handling cycles and memoization.
        // DeepRecursiveFunction is used instead of a plain recursive function because dependency chains
        // in the real input can be very long, which could overflow the JVM call stack.
        // It keeps its frames on the heap (via coroutine continuations), so recursion depth is only
        // limited by available memory.
        // - The lambda receives the argument (`current`) and returns the result.
        // - Recursive calls must use `callRecursive(arg)` (not `resolve(arg)`), otherwise the heap-based
        //   mechanism is bypassed and the regular stack is used again.
        // - `return@DeepRecursiveFunction` exits the current invocation early with a value.
        // - The function is started with `resolve(name)` (operator invoke) from non-recursive code.
        val resolve = DeepRecursiveFunction<String, Pair<Int, Int>?> { current ->
            if (current in resolved) return@DeepRecursiveFunction resolved[current]
            if (!inProgress.add(current)) return@DeepRecursiveFunction null // cycle

            var result: Pair<Int, Int>? = null
            for (location in this@resolveLocationOptimizedOrNull[current].orEmpty()) {
                result = when (location) {
                    is Location.Absolute -> location.x to location.y

                    is Location.Relative -> callRecursive(location.reference)?.let { (x, y) ->
                        (x + location.xOffset) to (y + location.yOffset)
                    }

                    is Location.Midpoint -> {
                        val first = callRecursive(location.first)
                        val second = first?.let { callRecursive(location.second) }
                        if (first != null && second != null) {
                            (first.first + second.first) / 2 to (first.second + second.second) / 2
                        } else null
                    }
                }
                if (result != null) break
            }

            inProgress.remove(current)
            // Only cache successes: a failure may be caused by a cycle through an ancestor still in progress.
            if (result != null) resolved[current] = result
            result
        }

        return resolve(name)
    }

    // Parse the input data into a map of location names to their corresponding Location objects.
    internal fun parseInstructions(data: String): Map<String, List<Location>> {
        val locations = mutableMapOf<String, MutableList<Location>>()

        data.lineSequence().forEachIndexed { index, rawLine ->
            val line = rawLine.trim()
            if (line.isNotEmpty()) {
                val absolute = absolutePattern.matchEntire(input = line)
                val relative = relativePattern.matchEntire(input = line)
                val midpoint = midpointPattern.matchEntire(input = line)

                val (name, location) = when {
                    absolute != null -> {
                        val (name, x, y) = absolute.destructured
                        name to Location.Absolute(x.toInt(), y.toInt())
                    }

                    relative != null -> {
                        val (name, x, y, reference) = relative.destructured
                        name to Location.Relative(xOffset = x.toInt(), yOffset = y.toInt(), reference = reference)
                    }

                    midpoint != null -> {
                        val (name, first, second) = midpoint.destructured
                        name to Location.Midpoint(first, second)
                    }

                    else -> throw IllegalArgumentException("Invalid instruction on line ${index + 1}: $line")
                }
                locations.getOrPut(key = name) { mutableListOf() }.add(location)
            }
        }
        return locations
    }
}
