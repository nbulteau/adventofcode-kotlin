package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.*
import java.util.*

fun main() {
    val data = readFileDirectlyAsText("/year2026/day10/data.txt")
    val day = Day10(2026, 10)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day10(year: Int, day: Int, title: String = "Icy Expanse") : AdventOfCodeDay(year, day, title) {

    /** A shortest-path tree represented by distances and predecessor edge references. */
    private data class ShortestPath(
        val distance: IntArray,
        val previousNode: IntArray,
        val previousEdge: IntArray,
    )

    /** Residual edge; its reverse has the negated cost. */
    private data class Edge(val to: Int, val reverse: Int, var capacity: Int, val cost: Int)

    // Split the input into regions and parse each one as a character grid.
    private fun parseData(data: String): List<SimpleGrid<Char>> = data
        .trim()
        .split(Regex(pattern = "\\R\\s*\\R"))
        .filter(predicate = String::isNotBlank)
        .map { region ->
            val rows = region.lines().map(transform = String::trim)

            SimpleGrid.of(rows.joinToString(separator = "\n"))
        }

    /** Return the product of the minimum instruction counts for all regions. */
    fun partOne(data: String): Long = parseData(data)
        .fold(initial = 1L) { product, region -> product * minimumInstructions(grid = region) }

    /** Multiply the minimum broadcast instruction count for every region. */
    fun partTwo(data: String): Long = parseData(data)
        .fold(initial = 1L) { product, region -> product * minimumBroadcastInstructions(grid = region) }

    /**
     * Find a minimum-cost set of robot routes to distinct shelters. Each traversable grid cell
     * has capacity one, so two routes cannot use the same path or shelter tile. A move between
     * neighboring cells costs one instruction; starting on a tile and entering a shelter cost 0.
     */
    private fun minimumInstructions(grid: SimpleGrid<Char>): Long {
        val traversable = grid.points.filter { grid[it] != '#' }
        val robots = grid.findAll('@')
        val shelters = grid.findAll('S')
        require(robots.isNotEmpty()) { "A region must contain at least one robot" }
        require(robots.size == shelters.size) { "Each robot must have a shelter" }

        val cellIndex = traversable.withIndex().associate { (index, point) -> point to index }
        val source = traversable.size * 2
        val sink = source + 1
        val network = MinCostFlow(vertexCount = sink + 1)

        // Splitting each cell into an entrance and exit enforces its single-robot capacity.
        traversable.forEachIndexed { index, point ->
            val entrance = index * 2
            val exit = entrance + 1
            network.addEdge(from = entrance, to = exit, capacity = 1, cost = 0)

            // A robot may step to any adjacent traversable cell for one instruction.
            point.cardinalNeighbors()
                .mapNotNull(cellIndex::get)
                .forEach { neighbor -> network.addEdge(from = exit, to = neighbor * 2, capacity = 1, cost = 1) }

            if (point in shelters) {
                network.addEdge(from = exit, to = sink, capacity = 1, cost = 0)
            }
        }

        // The source supplies one unit for each robot at its initial cell.
        robots.forEach { robot ->
            network.addEdge(from = source, to = cellIndex.getValue(key = robot) * 2, capacity = 1, cost = 0)
        }

        return network.minimumCost(source, sink, units = robots.size)
    }

    /**
     * Find the shortest sequence of group-wide instructions that places every robot in a shelter.
     * Unlike part one, a move changes all robot positions at once, so the search state must contain
     * the complete configuration rather than a route for one robot.
     */
    private fun minimumBroadcastInstructions(grid: SimpleGrid<Char>): Int {
        val traversable = grid.points.filter { grid[it] != '#' }
        val cellIndex = traversable.withIndex().associate { (index, point) -> point to index }
        val robotPositions = grid.findAll('@').map(cellIndex::getValue).sorted().toIntArray()
        val shelterPositions = grid.findAll('S').map(cellIndex::getValue).toSet()
        require(robotPositions.isNotEmpty()) { "A region must contain at least one robot" }
        require(robotPositions.size == shelterPositions.size) { "Each robot must have a shelter" }

        // The directions match Point.cardinalNeighbors(): up, left, right, then down.
        val neighbors = Array(traversable.size) { index ->
            traversable[index].cardinalNeighbors().map { neighbor -> cellIndex[neighbor] ?: -1 }.toIntArray()
        }
        val leadingCells = Array(4) { direction ->
            traversable.indices.sortedBy { cell ->
                val point = traversable[cell]
                when (direction) {
                    0 -> point.y       // up: smaller y is ahead
                    1 -> point.x       // left: smaller x is ahead
                    2 -> -point.x      // right: larger x is ahead
                    else -> -point.y   // down: larger y is ahead
                }
            }.toIntArray()
        }
        val soloDistances = distancesToShelter(neighbors, shelterPositions)

        // Encode each sorted configuration as one UTF-16 character per cell index. This is
        // substantially smaller than retaining a List<Int> for every visited configuration.
        val start = encodeState(robotPositions)
        val bestSteps = HashMap<String, Int>()
        val queue = PriorityQueue<SearchEntry>(compareBy<SearchEntry> { it.estimate }.thenBy { it.steps })
        bestSteps[start] = 0
        queue.add(SearchEntry(start, steps = 0, estimate = broadcastHeuristic(robotPositions, soloDistances)))

        while (queue.isNotEmpty()) {
            val current = queue.remove()
            // Ignore stale queue entries if a shorter route to this configuration was found later.
            if (bestSteps[current.state] != current.steps) continue
            val positions = decodeState(current.state)
            if (positions.all { it in shelterPositions }) return current.steps

            // A* prioritizes states by steps already used plus a lower bound on steps remaining.
            repeat(4) { direction ->
                val nextPositions = moveRobots(positions, direction, neighbors, leadingCells)
                if (!nextPositions.contentEquals(positions)) {
                    val nextState = encodeState(nextPositions)
                    val nextSteps = current.steps + 1
                    if (nextSteps < (bestSteps[nextState] ?: Int.MAX_VALUE)) {
                        bestSteps[nextState] = nextSteps
                        val estimate = nextSteps + broadcastHeuristic(nextPositions, soloDistances)
                        queue.add(SearchEntry(nextState, nextSteps, estimate))
                    }
                }
            }
        }

        error("No broadcast instruction sequence can move all robots to shelters")
    }

    /** Reverse BFS computes each cell's shortest solo route to any shelter. */
    private fun distancesToShelter(neighbors: Array<IntArray>, shelters: Set<Int>): IntArray {
        val reverseEdges = Array(neighbors.size) { mutableListOf<Int>() }
        neighbors.forEachIndexed { cell, destinations ->
            destinations.forEach { destination ->
                // A solo robot stays in place when a wall blocks its instructed move.
                reverseEdges[if (destination < 0) cell else destination].add(cell)
            }
        }

        val distance = IntArray(neighbors.size) { Int.MAX_VALUE }
        val queue = ArrayDeque<Int>()
        shelters.forEach { shelter ->
            distance[shelter] = 0
            queue.addLast(shelter)
        }
        while (queue.isNotEmpty()) {
            val destination = queue.removeFirst()
            reverseEdges[destination].forEach { previous ->
                if (distance[previous] == Int.MAX_VALUE) {
                    distance[previous] = distance[destination] + 1
                    queue.addLast(previous)
                }
            }
        }
        return distance
    }

    /**
     * The farthest robot's solo distance is a lower bound. The average is also a lower bound:
     * one broadcast can reduce each robot's distance by at most one, so the sum drops by at most
     * the number of robots per instruction. Collisions can only make the real solution longer.
     */
    private fun broadcastHeuristic(positions: IntArray, soloDistances: IntArray): Int {
        var maximum = 0
        var sum = 0
        positions.forEach { position ->
            val distance = soloDistances[position]
            maximum = maxOf(maximum, distance)
            sum += distance
        }
        val average = (sum + positions.size - 1) / positions.size
        return maxOf(maximum, average)
    }

    private fun encodeState(positions: IntArray): String = buildString(positions.size) {
        positions.forEach { append(it.toChar()) }
    }

    private fun decodeState(state: String): IntArray = IntArray(state.length) { state[it].code }

    /**
     * Apply one direction to every robot. A robot can follow another robot that moves away in
     * this same instruction, but it cannot enter a tile occupied by a robot that stays put.
     * Evaluating robots from the leading edge backward determines which occupied destinations
     * become free, while ensuring no two robots end up on the same tile.
     */
    private fun moveRobots(
        positions: IntArray,
        direction: Int,
        neighbors: Array<IntArray>,
        leadingCells: Array<IntArray>,
    ): IntArray {
        val occupantAt = IntArray(neighbors.size) { -1 }
        positions.forEachIndexed { robot, position -> occupantAt[position] = robot }
        val canMove = BooleanArray(positions.size)

        // A robot can move if its destination is unoccupied or occupied by a robot that can move.
        leadingCells[direction].forEach { cell ->
            val robot = occupantAt[cell]
            if (robot >= 0) {
                val destination = neighbors[cell][direction]
                if (destination >= 0) {
                    val blockingRobot = occupantAt[destination]
                    canMove[robot] = blockingRobot == -1 || canMove[blockingRobot]
                }
            }
        }

        // All moves use the same direction, so the translation cannot make two robots converge.
        return IntArray(positions.size) { robot ->
            if (canMove[robot]) neighbors[positions[robot]][direction] else positions[robot]
        }.also { it.sort() }
    }

    private data class SearchEntry(val state: String, val steps: Int, val estimate: Int)

    /** Successive shortest augmenting paths find a minimum-cost flow for all robots. */
    private class MinCostFlow(vertexCount: Int) {
        private val graph = Array(size = vertexCount) { mutableListOf<Edge>() }

        /** Add a usable edge and its initially disabled reverse edge to the residual graph. */
        fun addEdge(from: Int, to: Int, capacity: Int, cost: Int) {
            val forward = Edge(to, reverse = graph[to].size, capacity = capacity, cost = cost)
            val reverse = Edge(to = from, reverse = graph[from].size, capacity = 0, cost = -cost)
            graph[from].add(forward)
            graph[to].add(reverse)
        }

        /** Find and reserve one cheapest source-to-sink path per requested unit of flow. */
        fun minimumCost(source: Int, sink: Int, units: Int): Long {
            var totalCost = 0L
            repeat(times = units) {
                val path = shortestPath(source)
                require(path.distance[sink] != Int.MAX_VALUE) {
                    "Not all robots can reach separate shelters"
                }
                totalCost += path.distance[sink]
                reservePath(source, sink, path)
            }

            return totalCost
        }

        /**
         * SPFA (Shortest Path Faster Algorithm) is a queue-based Bellman-Ford. Unlike BFS, it
         * minimizes total edge cost rather than edge count, and it supports negative costs. Those
         * negative reverse edges let a later path undo and improve an earlier route. SPFA relaxes
         * an edge whenever it finds a cheaper distance, then queues the destination so its outgoing
         * edges can be reconsidered. The residual graph has no reachable negative-cost cycle after
         * each shortest-path augmentation, so this process finds a finite shortest path.
         */
        private fun shortestPath(source: Int): ShortestPath {

            val distance = IntArray(graph.size) { Int.MAX_VALUE }
            val previousNode = IntArray(graph.size) { -1 }
            val previousEdge = IntArray(graph.size) { -1 }
            // Track queue membership to avoid adding a node more than once at a time.
            val queued = BooleanArray(graph.size)
            val queue = ArrayDeque<Int>()
            distance[source] = 0
            queue.addLast(source)
            queued[source] = true

            while (queue.isNotEmpty()) {
                val node = queue.removeFirst()
                queued[node] = false
                graph[node].forEachIndexed { edgeIndex, edge ->
                    // A saturated edge has no remaining capacity and cannot carry more flow.
                    if (edge.capacity == 0) return@forEachIndexed
                    val candidate = distance[node] + edge.cost
                    if (candidate < distance[edge.to]) {
                        distance[edge.to] = candidate
                        previousNode[edge.to] = node
                        previousEdge[edge.to] = edgeIndex
                        if (!queued[edge.to]) {
                            queue.addLast(edge.to)
                            queued[edge.to] = true
                        }
                    }
                }
            }
            return ShortestPath(distance, previousNode, previousEdge)
        }

        /** Reserve the selected route and enable reverse edges for future rerouting. */
        private fun reservePath(source: Int, sink: Int, path: ShortestPath) {
            var node = sink
            while (node != source) {
                val from = path.previousNode[node]
                val edge = graph[from][path.previousEdge[node]]
                edge.capacity--
                graph[node][edge.reverse].capacity++
                node = from
            }
        }
    }

}
