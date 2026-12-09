package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText

fun main() {
    val data = readFileDirectlyAsText("/year2026/day09/data.txt")
    val day = Day09(2026, 9)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day09(year: Int, day: Int, title: String = "Peaceful Parlor") : AdventOfCodeDay(year, day, title) {

    // Each tile is either an obstruction, a damaged trace with six possible shapes, or an intact trace with a known shape.
    private enum class Direction(val dx: Int, val dy: Int) {
        UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

        val opposite: Direction get() = entries[(ordinal + 2) % entries.size]
    }

    // Each trace shape has a tile character, a print time cost, and a set of directions in which it connects to neighbors.
    private enum class TraceShape(val tile: Char, val cost: Int, vararg directions: Direction) {
        VERTICAL('|', 2, Direction.UP, Direction.DOWN),
        HORIZONTAL('-', 3, Direction.LEFT, Direction.RIGHT),
        SOUTH_EAST('F', 5, Direction.DOWN, Direction.RIGHT),
        SOUTH_WEST('7', 7, Direction.DOWN, Direction.LEFT),
        NORTH_EAST('L', 11, Direction.UP, Direction.RIGHT),
        NORTH_WEST('J', 13, Direction.UP, Direction.LEFT);

        val connections = directions.toSet()

        // Shift 1 left by the shape's enum position (ordinal), giving each shape a distinct bit:
        // 1, 2, 4, 8, 16, or 32. Combining these bits represents a tile's possible shapes.
        // for example, VERTICAL (000001) or SOUTH_EAST (000100) gives the domain 000101 (5).
        // To test membership, use bitwise AND: 000101 and 000100 is 000100, so SOUTH_EAST
        // is present; 000101 and 000010 is zero, so HORIZONTAL is absent.
        // To remove SOUTH_EAST, AND the domain with the inverse of its bit:
        // 000101 and 111011 = 000001, leaving only VERTICAL (shown here using six bits).
        // To add SOUTH_EAST back, use bitwise OR: 000001 or 000100 = 000101.
        // A domain has exactly one shape when Integer.bitCount(domain) == 1:
        // bitCount(000100) is 1, whereas bitCount(000101) is 2 and bitCount(0) is 0.
        // More generally, Integer.bitCount(domain) counts the possible shapes: for example,
        // 010101 has three set bits, so Integer.bitCount(0b010101) returns 3.
        // A domain is empty when domain == 0: for example, removing the only shape from
        // 000100 gives 000000. On the board, zero also represents an obstruction.
        // The bitmask containing all shapes is (1 << entries.size) - 1.
        val bit: Int get() = 1 shl ordinal
    }

    /**
     * Deduce the shapes that are forced by local constraints:
     * 1. Start each damaged tile with all six possible shapes and each intact tile with its known shape.
     * 2. Remove shapes that cannot agree with a neighboring tile, an obstruction, or the board edge.
     * 3. Repeat whenever a domain changes, until no further shape can be eliminated.
     * 4. Sum the print times of tiles whose domain contains exactly one shape.
     *
     * This part uses local deductions only; it does not require the traces to form a single loop.
     */
    fun partOne(data: String): Long {
        val board = Board(data)
        // Propagate the initial constraints before calculating the print time.
        board.propagate(initial = board.active.toList())

        return board.printTime()
    }

    /**
     * Complete the board using the same domains and propagation as part one:
     * 1. Apply all immediate local deductions.
     * 2. Pick an unresolved tile with the fewest possible shapes, and try each shape in turn.
     * 3. Propagate that choice; reject contradictions and closed loops that leave tiles outside.
     * 4. Backtrack on failure, restoring the domains changed by the attempt, and try another shape.
     *
     * Once every tile has a shape, compatible neighbors form closed loops: each tile has exactly
     * two connections. Rejecting a loop that omits tiles therefore ensures the result is one circuit.
     */
    fun partTwo(data: String): Long {
        val board = Board(data)
        // Propagate the initial constraints before searching for a solution.
        board.propagate(initial = board.active.toList())
        // The search will fail if the board has no valid closed circuit.
        require(value = board.solve()) { "The mainboard has no valid closed circuit" }

        return board.printTime()
    }

    /**
     * A domain is a bit set of possible shapes, with one bit per TraceShape. A singleton bit means
     * a known shape, all six bits mean an initially damaged tile, and zero represents an obstruction.
     * Grid positions are flattened to row * width + column.
     */
    private class Board(data: String) {

        private val rows = data.lineSequence().filter(String::isNotBlank).toList()
        private val width = rows.first().length
        private val height = rows.size
        private val domains = IntArray(width * height) { index ->
            when (val tile = rows[index / width][index % width]) {
                '#' -> 0
                // A damaged tile can be any of the six shapes; an intact tile has a known shape.
                '.' -> (1 shl TraceShape.entries.size) - 1
                else -> TraceShape.entries.single { it.tile == tile }.bit
            }
        }
        val active = domains.indices.filter { domains[it] != 0 }

        // Cache adjacent non-obstructed tiles; -1 represents either an obstruction or the board edge.
        private val neighbors = Array(domains.size) { index ->
            IntArray(Direction.entries.size) { d ->
                val direction = Direction.entries[d]
                val x = index % width + direction.dx
                val y = index / width + direction.dy
                // If the neighbor is out of bounds or an obstruction, return -1; otherwise return its index.
                if (x in 0 until width && y in 0 until height && domains[y * width + x] != 0) {
                    y * width + x
                } else {
                    -1
                }
            }
        }

        // connecting[d] contains the bits for shapes that have a connection in direction d.
        private val connecting = IntArray(Direction.entries.size) { d ->
            TraceShape.entries.filter { Direction.entries[d] in it.connections }
                .fold(initial = 0) { mask, shape -> mask or shape.bit }
        }

        // Save old domains so a failed search branch can undo its changes without copying the board.
        private val trail = mutableListOf<Pair<Int, Int>>()

        private fun update(index: Int, domain: Int) {
            if (domains[index] != domain) {
                trail.add(index to domains[index])
                domains[index] = domain
            }
        }

        /**
         * Remove shapes unsupported by neighboring domains. For each shared edge, both tiles must
         * either connect to each other or both leave the edge unconnected. If the neighbor can only
         * do one of those, discard shapes that do the other. An absent neighbor cannot connect.
         *
         * Propagate changes with a BFS-style work queue: process tiles in FIFO order and enqueue their neighbors
         * whenever a domain shrinks.
         * Unlike a standard BFS, a tile can be queued again after processing because a later change may constrain it further.
         * Stop when the queue is empty, or return false as soon as a tile has no possible shape.
         */
        fun propagate(initial: List<Int>): Boolean {
            val queue = ArrayDeque<Int>()
            val queued = BooleanArray(domains.size)

            fun enqueue(index: Int) {
                if (!queued[index]) {
                    queue.addLast(index)
                    queued[index] = true
                }
            }

            initial.forEach(::enqueue)

            while (queue.isNotEmpty()) {
                val index = queue.removeFirst()
                queued[index] = false
                var domain = domains[index]
                for (direction in Direction.entries) {
                    val neighbor = neighbors[index][direction.ordinal]
                    val neighborDomain = if (neighbor < 0) 0 else domains[neighbor]
                    val oppositeConnections = connecting[direction.opposite.ordinal]
                    val canConnect = neighborDomain and oppositeConnections != 0
                    val canDisconnect = neighbor < 0 || neighborDomain and oppositeConnections.inv() != 0
                    if (!canConnect) domain = domain and connecting[direction.ordinal].inv()
                    if (!canDisconnect) domain = domain and connecting[direction.ordinal]
                }
                if (domain == 0) return false
                if (domain != domains[index]) {
                    update(index, domain)
                    for (neighbor in neighbors[index]) if (neighbor >= 0) enqueue(neighbor)
                }
            }
            return true
        }

        /**
         * Follow connections present in every shape of a tile's domain. A closed path of forced
         * connections cannot later reach another tile: each tile on it already has two connections.
         * Reject such a loop when it contains fewer tiles than the entire board.
         */
        private fun hasPrematureLoop(): Boolean {
            val visited = BooleanArray(domains.size)
            for (start in active) {
                if (visited[start]) continue
                var current = start
                var previous = -1
                var count = 0
                while (current >= 0 && !visited[current]) {
                    visited[current] = true
                    count++
                    val domain = domains[current]
                    val forced =
                        Direction.entries.filter { direction -> domain and connecting[direction.ordinal].inv() == 0 }
                    if (forced.size != 2) break
                    val next = forced.map { neighbors[current][it.ordinal] }.firstOrNull { it != previous } ?: break
                    previous = current
                    current = next
                }
                if (previous >= 0 && current == start && count < active.size) return true
            }
            return false
        }

        // Search the remaining domains, undoing every failed choice and its propagated changes.
        fun solve(): Boolean {
            if (hasPrematureLoop()) return false
            // Trying the most constrained tile first tends to expose contradictions earlier.
            val index = active.filter { Integer.bitCount(domains[it]) > 1 }
                .minByOrNull { Integer.bitCount(domains[it]) }
                ?: return true
            val options = domains[index]
            for (shape in TraceShape.entries) {
                if (options and shape.bit == 0) continue
                // The mark separates this branch's changes from the state established by its parent.
                val mark = trail.size
                update(index, shape.bit)

                if (propagate(listOf(index) + neighbors[index].filter { it >= 0 }) && solve()) return true

                // Undo the changes made by this branch.
                while (trail.size > mark) {
                    val (changed, oldDomain) = trail.removeAt(trail.lastIndex)
                    domains[changed] = oldDomain
                }
            }
            return false
        }

        // Unresolved tiles contribute nothing; the position factor is 1 + row + 1000 * column.
        fun printTime(): Long = active.sumOf { index ->
            val shape = TraceShape.entries.singleOrNull { domains[index] == it.bit }
            if (shape == null) {
                0L
            } else {
                shape.cost * (1L + index / width + 1000L * (index % width))
            }
        }
    }
}
