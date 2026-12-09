package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.*

fun main() {
    val data = readFileDirectlyAsText("/year2026/day09/data.txt")
    val day = Day09(2026, 9)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day09(year: Int, day: Int, title: String = "Peaceful Parlor") : AdventOfCodeDay(year, day, title) {

    // Represents the four cardinal directions and their corresponding row and column offsets.
    private enum class Direction(val rowOffset: Int, val columnOffset: Int) {
        UP(-1, 0),
        RIGHT(0, 1),
        DOWN(1, 0),
        LEFT(0, -1);

        fun opposite(): Direction = entries[(ordinal + 2) % entries.size]

        fun offset(): Point = Point(columnOffset, rowOffset)
    }

    // Represents the possible trace shapes and their connections to neighboring tiles.
    private enum class TraceShape(val connections: Set<Direction>) {
        VERTICAL(setOf(Direction.UP, Direction.DOWN)),
        HORIZONTAL(setOf(Direction.LEFT, Direction.RIGHT)),
        NORTH_EAST(setOf(Direction.UP, Direction.RIGHT)),
        NORTH_WEST(setOf(Direction.UP, Direction.LEFT)),
        SOUTH_EAST(setOf(Direction.DOWN, Direction.RIGHT)),
        SOUTH_WEST(setOf(Direction.DOWN, Direction.LEFT));

        fun connects(direction: Direction): Boolean = direction in connections

        companion object {
            fun from(tile: Char): TraceShape = when (tile) {
                '|' -> VERTICAL
                '-' -> HORIZONTAL
                'L' -> NORTH_EAST
                'J' -> NORTH_WEST
                'F' -> SOUTH_EAST
                '7' -> SOUTH_WEST
                else -> throw IllegalArgumentException("Not a trace shape: $tile")
            }
        }
    }

    /**
     * Resolves each tile's possible trace shapes by repeatedly removing shapes incompatible with their
     * neighbors, then calculates the print time from the shapes that remain uniquely determined.
     */
    fun partOne(data: String): Long {

        val (board, domains) = buildBoard(data)

        // Constraint propagation: repeatedly filter each tile's domain to only include shapes compatible with their neighbors
        var changed: Boolean
        do {
            changed = false
            for (row in board.rows) {
                for (column in board.columns) {
                    val point = Point(column, row)
                    val currentDomain = domains[point]
                    if (currentDomain.isEmpty()) continue

                    // Filter the current domain to only include shapes that are compatible with their neighbors
                    val compatibleShapes = currentDomain.filter { shape ->
                        Direction.entries.all { direction ->
                            val neighbor = point + direction.offset()
                            val connects = shape.connects(direction)

                            // Check if the neighbor is out of bounds
                            if (neighbor !in board) {
                                !connects
                            } else {
                                val neighborDomain = domains[neighbor]
                                // or has an empty domain
                                if (neighborDomain.isEmpty()) {
                                    !connects
                                } else {
                                    // and if so, the current shape must not connect in that direction
                                    neighborDomain.any { neighborShape ->
                                        neighborShape.connects(direction.opposite()) == connects
                                    }
                                }
                            }
                        }
                    }.toSet()

                    // If the compatible shapes are fewer than the current domain, update the domain and mark as changed
                    if (compatibleShapes.size != currentDomain.size) {
                        currentDomain.retainAll(compatibleShapes)
                        changed = true
                    }
                }
            }
        } while (changed)

        return this.processPrintTime(domains)
    }

    /**
     * Finds the single closed circuit through the non-obstructed tiles and calculates its print time.
     *
     * Model each non-obstructed tile as a graph vertex and each orthogonal adjacency as an edge.
     * Fixed traces determine selected or rejected edges; every vertex must end with exactly two selected edges.
     * Propagate these degree constraints, then use backtracking to decide remaining edges, undoing each failed branch.
     * Reject any completed cycle that does not contain every vertex.
     *
     * Finally, infer each tile's shape from its selected edges and sum its weighted print time.
     */
    fun partTwo(data: String): Long {

        val rows = data.lineSequence()
            .filter(predicate = String::isNotBlank)
            .map(transform = String::toList)
            .toList()

        val height = rows.size
        val width = rows.first().size
        val points = ArrayList<Point>()
        val pointIndices = Array(height) { IntArray(width) { -1 } }
        for (row in 0 until height) {
            for (column in 0 until width) {
                if (rows[row][column] != '#') {
                    pointIndices[row][column] = points.size
                    points.add(Point(column, row))
                }
            }
        }

        // Represents an edge between two points and the direction from the first point to the second.
        data class Edge(val first: Int, val second: Int, val directionFromFirst: Direction)

        // Build the graph of edges between non-obstructed tiles, tracking incident edges and edge indices for each point and direction.
        val edges = mutableListOf<Edge>()
        // incidentEdges[pointIndex] = list of edge indices incident to that point
        val incidentEdges = Array(points.size) { mutableListOf<Int>() }
        // edgeByPointAndDirection[pointIndex][direction.ordinal] = edge index of the edge in that direction, or -1 if no edge exists
        val edgeByPointAndDirection = Array(points.size) { IntArray(Direction.entries.size) { -1 } }

        // For each point, check its right and down neighbors to create edges, ensuring they are within bounds and not obstructed.
        for ((index, point) in points.withIndex()) {
            for (direction in listOf(Direction.RIGHT, Direction.DOWN)) {
                val neighborPoint = point + direction.offset()
                // Skip if the neighbor is out of bounds or obstructed
                if (neighborPoint.x !in 0 until width || neighborPoint.y !in 0 until height) continue
                val neighborIndex = pointIndices[neighborPoint.y][neighborPoint.x]
                // Skip if the neighbor is obstructed
                if (neighborIndex < 0) continue

                val edgeIndex = edges.size
                edges.add(Edge(index, neighborIndex, direction))
                incidentEdges[index].add(edgeIndex)
                incidentEdges[neighborIndex].add(edgeIndex)
                edgeByPointAndDirection[index][direction.ordinal] = edgeIndex
                edgeByPointAndDirection[neighborIndex][direction.opposite().ordinal] = edgeIndex
            }
        }

        val edgeStates = ByteArray(edges.size)
        val selectedDegrees = IntArray(points.size)
        // States are 1 (trace connection), -1 (no connection), and 0 (not decided yet).
        // The trail records assignments so a failed search branch can undo only its own changes.
        val trail = mutableListOf<Int>()

        // Assigns a state (selected or rejected) to an edge and propagates the constraints to its incident points.
        fun assign(edgeIndex: Int, selected: Boolean, queue: ArrayDeque<Int>): Boolean {
            val newState: Byte = if (selected) 1 else -1
            val oldState = edgeStates[edgeIndex]
            // Repeating the same decision is harmless; contradicting an earlier decision invalidates this branch.
            if (oldState == newState) return true
            if (oldState != 0.toByte()) return false

            edgeStates[edgeIndex] = newState
            trail.add(edgeIndex)
            val edge = edges[edgeIndex]
            if (selected) {
                selectedDegrees[edge.first]++
                selectedDegrees[edge.second]++
            }
            queue.add(edge.first)
            queue.add(edge.second)

            // Once a selected component closes into a cycle, it cannot connect to any other tile
            // without exceeding degree two. Reject it unless it already contains the entire board.
            if (selected &&
                selectedDegrees[edge.first] == 2 &&
                selectedDegrees[edge.second] == 2
            ) {
                val visited = BooleanArray(points.size)
                val component = ArrayDeque<Int>()
                component.add(edge.first)
                visited[edge.first] = true
                var vertexCount = 0
                var edgeCount = 0
                // Count selected edges and vertices in this component; a closed degree-two component has E == V.
                while (component.isNotEmpty()) {
                    val vertex = component.removeFirst()
                    vertexCount++
                    for (connectedEdgeIndex in incidentEdges[vertex]) {
                        if (edgeStates[connectedEdgeIndex] != 1.toByte()) continue
                        edgeCount++
                        val connectedEdge = edges[connectedEdgeIndex]
                        val neighbor = if (connectedEdge.first == vertex) {
                            connectedEdge.second
                        } else {
                            connectedEdge.first
                        }
                        if (!visited[neighbor]) {
                            visited[neighbor] = true
                            component.add(neighbor)
                        }
                    }
                }
                if (edgeCount / 2 == vertexCount && vertexCount != points.size) return false
            }
            return true
        }

        /**
         * Enforces the degree-two rule at each affected tile. If all remaining edges are needed
         * to reach degree two, select them; if degree two is already reached, reject them.
         */
        fun propagate(queue: ArrayDeque<Int>): Boolean {
            while (queue.isNotEmpty()) {
                val pointIndex = queue.removeFirst()
                var undecidedCount = 0
                for (edgeIndex in incidentEdges[pointIndex]) {
                    when (edgeStates[edgeIndex]) {
                        1.toByte() -> Unit
                        0.toByte() -> undecidedCount++
                    }
                }

                val selectedCount = selectedDegrees[pointIndex]
                // The tile is impossible if it already has too many connections or cannot reach two.
                if (selectedCount > 2 || selectedCount + undecidedCount < 2) return false
                val mustSelectAllUndecided = selectedCount + undecidedCount == 2
                val mustRejectAllUndecided = selectedCount == 2
                if (mustSelectAllUndecided || mustRejectAllUndecided) {
                    for (edgeIndex in incidentEdges[pointIndex]) {
                        if (edgeStates[edgeIndex] == 0.toByte() &&
                            !assign(edgeIndex, mustSelectAllUndecided, queue)
                        ) {
                            return false
                        }
                    }
                }
            }
            return true
        }

        val initialQueue = ArrayDeque<Int>()
        // Known shapes fix all four edge states; doing this up front lets propagation constrain damaged tiles.
        for ((pointIndex, point) in points.withIndex()) {
            val tile = rows[point.y][point.x]
            if (tile == '.') continue
            val shape = TraceShape.from(tile)
            // For each direction, check if the shape connects and assign the edge state accordingly, propagating constraints.
            for (direction in Direction.entries) {
                val edgeIndex = edgeByPointAndDirection[pointIndex][direction.ordinal]
                val connects = shape.connects(direction)
                if (edgeIndex < 0) {
                    require(!connects) { "Trace at $point connects outside the mainboard or to an obstruction" }
                } else if (!assign(edgeIndex, connects, initialQueue)) {
                    throw IllegalArgumentException("Incompatible fixed traces at $point")
                }
            }
        }
        for (pointIndex in points.indices) initialQueue.add(pointIndex)
        require(propagate(initialQueue)) { "The mainboard has no valid closed circuit" }

        // Backtracking search to find a valid closed circuit through the graph, ensuring each point has exactly two selected edges.
        fun search(): Boolean {
            var branchEdge = -1
            var bestOptions = Int.MAX_VALUE
            var bestPriority = Int.MIN_VALUE

            // Prefer a tile with the fewest possible ways to reach degree two, reducing unnecessary branching.
            for (pointIndex in points.indices) {
                val selectedCount = selectedDegrees[pointIndex]
                var undecidedCount = 0
                for (edgeIndex in incidentEdges[pointIndex]) {
                    if (edgeStates[edgeIndex] == 0.toByte()) undecidedCount++
                }
                val needed = 2 - selectedCount
                if (needed <= 0 || undecidedCount == 0) continue

                // Estimate the number of ways to choose the required edges at this tile.
                val options = when (needed) {
                    1 -> undecidedCount
                    undecidedCount -> 1
                    else -> undecidedCount * (undecidedCount - 1) / 2
                }
                val priority = selectedCount * 10 - undecidedCount
                if (options < bestOptions || options == bestOptions && priority > bestPriority) {
                    bestOptions = options
                    bestPriority = priority
                    branchEdge = incidentEdges[pointIndex].first { edgeStates[it] == 0.toByte() }
                }
            }

            if (branchEdge < 0) return true

            // Try both possibilities. Propagation may reject a branch immediately; otherwise recurse.
            for (selectEdge in listOf(true, false)) {
                val trailStart = trail.size
                val queue = ArrayDeque<Int>()
                if (assign(branchEdge, selectEdge, queue) && propagate(queue) && search()) return true

                // Undo assignments made since this branch began, including their degree counts.
                while (trail.size > trailStart) {
                    val edgeIndex = trail.removeAt(trail.lastIndex)
                    if (edgeStates[edgeIndex] == 1.toByte()) {
                        val edge = edges[edgeIndex]
                        selectedDegrees[edge.first]--
                        selectedDegrees[edge.second]--
                    }
                    edgeStates[edgeIndex] = 0
                }
            }
            return false
        }

        require(search()) { "The mainboard has no valid closed circuit" }

        var printTime = 0L
        for ((pointIndex, point) in points.withIndex()) {
            // A solved tile's two selected incident edges uniquely identify its trace shape.
            val connections = Direction.entries.filter { direction ->
                val edgeIndex = edgeByPointAndDirection[pointIndex][direction.ordinal]
                edgeIndex >= 0 && edgeStates[edgeIndex] == 1.toByte()
            }.toSet()
            val shape = TraceShape.entries.single { it.connections == connections }
            val basePrintTime = when (shape) {
                TraceShape.VERTICAL -> 2
                TraceShape.HORIZONTAL -> 3
                TraceShape.SOUTH_EAST -> 5
                TraceShape.SOUTH_WEST -> 7
                TraceShape.NORTH_EAST -> 11
                TraceShape.NORTH_WEST -> 13
            }
            printTime += basePrintTime * (1L + point.y + 1000L * point.x)
        }
        return printTime
    }

    /** Builds the board and initializes the domains for each point in the grid based on the board's characters. */
    private fun buildBoard(data: String): Pair<SimpleGrid<Char>, SimpleGrid<MutableSet<TraceShape>>> {
        val boardRows = data.lineSequence()
            .filter(String::isNotBlank)
            .map(String::toList)
            .toList()

        // Create a SimpleGrid from the board rows
        val board = SimpleGrid(boardRows.map { it.toTypedArray() }.toTypedArray())
        // Initialize the domains for each point in the grid based on the board's characters (possible trace shapes for each tile)
        val domains = SimpleGrid(Array(board.height) { row ->
            Array(board.width) { column ->
                when (val tile = board[Point(column, row)]) {
                    '#' -> mutableSetOf()
                    '.' -> TraceShape.entries.toMutableSet()
                    else -> mutableSetOf(TraceShape.from(tile))
                }
            }
        })

        return Pair(board, domains)
    }

    /** Processes the print time based on the resolved trace shapes in the domains. */
    private fun processPrintTime(domains: SimpleGrid<MutableSet<TraceShape>>): Long {
        var printTime = 0L
        for (row in domains.rows) {
            for (column in domains.columns) {
                val resolvedShape = domains[Point(column, row)].singleOrNull() ?: continue
                val basePrintTime = when (resolvedShape) {
                    TraceShape.VERTICAL -> 2
                    TraceShape.HORIZONTAL -> 3
                    TraceShape.SOUTH_EAST -> 5
                    TraceShape.SOUTH_WEST -> 7
                    TraceShape.NORTH_EAST -> 11
                    TraceShape.NORTH_WEST -> 13
                }
                val positionFactor = 1L + row + 1000L * column
                printTime += basePrintTime * positionFactor
            }
        }

        return printTime
    }
}
