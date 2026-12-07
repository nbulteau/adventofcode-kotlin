package me.nicolas.adventofcode.year2026

import me.nicolas.adventofcode.utils.*

fun main() {
    val data = readFileDirectlyAsText("/year2026/day06/data.txt")
    val day = Day06(2026, 6)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartOne { day.partOneBis(data) }

    prettyPrintPartTwo { day.partTwo(data) }
    prettyPrintPartTwo { day.partTwoBis(data) }
}

class Day06(year: Int, day: Int, title: String = "Obscured Airfield") : AdventOfCodeDay(year, day, title) {

    /**
     * In a square with an odd number of lights per side, the center is
     * the unique light at distance side from both adjacent corners.
     *
     * A---o---B     side = 2; distance(A, C) = distance(B, C) = 2
     * |   |   |
     * o---C---o     C = (side / 2, side / 2)
     * |   |   |
     * o---o---o
     */
    fun partOneBis(data: String): Int {
        val graph = buildGridOfLights(data)

        val corners = graph.filterValues { it.size == 2 }.keys
        require(corners.size == 4) { "Expected four corner lights, found ${corners.size}" }

        val fromFirst = distances(graph, corners.first())

        // Adjacent corners are side steps away; the opposite corner is 2 * side away.
        val adjacent = corners.filter { it != corners.first() }.minBy { fromFirst.getValue(it) }
        val side = fromFirst.getValue(adjacent)
        val fromAdjacent = distances(graph, adjacent)

        return graph.keys.single { fromFirst[it] == side && fromAdjacent[it] == side }
    }

    /**
     * Recover coordinates from Manhattan distances, then align them with the anchors.
     *
     * 1. Find the four corners (each has two neighbours). Choose O arbitrarily;
     *    its two closest corners are X and Y, each at distance side. The opposite
     *    corner is at distance 2 * side. These choices define a temporary frame.
     * 2. Run breadth-first search from O, X and Y. Since each wire has length 1,
     *    the resulting shortest-path distances d0, dx and dy are Manhattan distances.
     *    For any light P in that frame:
     *
     * O (0, 0) ------ X (side, 0)
     * |               |
     * |    P (x, y)   |   d0 = x + y
     * |               |   dx = (side - x) + y
     * Y (0, side) ----o   dy = x + (side - y)
     *
     * Thus x = (d0 - dx + side) / 2 and y = (d0 - dy + side) / 2.
     * For example, with side = 4, d0 = 3, dx = 5 and dy = 3:
     * x = (3 - 5 + 4) / 2 = 1; y = (3 - 3 + 4) / 2 = 2.
     *
     * 3. Recover the temporary coordinates of lights 1, 2, 3 and the target.
     *    The frame's orientation and origin are arbitrary, so try all eight
     *    combinations of axis swap and axis signs (rotations and reflections).
     * 4. For each orientation, translate light 1 onto its given coordinates.
     *    Keep the orientation only if lights 2 and 3 also match their given
     *    coordinates, then apply the same transformation to the target.
     *    Exactly one orientation must match the calibration.
     */
    fun partTwoBis(
        data: String,
        targetLightId: Int = 2026,
        calibration: Map<Int, Pair<Int, Int>> = mapOf(1 to (47 to 30), 2 to (29 to 59), 3 to (56 to 35)),
    ): Pair<Int, Int> {
        val graph = buildGridOfLights(data)
        
        val corners = graph.filterValues { it.size == 2 }.keys
        require(corners.size == 4) { "Expected four corner lights, found ${corners.size}" }

        val origin = corners.first()
        val d0 = distances(graph, origin)
        val adjacent = corners.filter { it != origin }.sortedBy { d0.getValue(it) }.take(2)
        val side = d0.getValue(adjacent.first())
        require(d0.getValue(adjacent.last()) == side) { "The corner distances do not describe a square grid" }
        val dx = distances(graph, adjacent[0])
        val dy = distances(graph, adjacent[1])
        // With corners (0, 0), (side, 0), (0, side):
        // d0 = x + y, dx = side - x + y, dy = x + side - y.
        // Subtracting these equations gives x = (d0 - dx + side) / 2, likewise for y.
        fun position(id: Int): Pair<Int, Int> {
            require(id in graph) { "Light $id is not in the grid" }
            return (d0.getValue(id) - dx.getValue(id) + side) / 2 to
                (d0.getValue(id) - dy.getValue(id) + side) / 2
        }

        val anchors = listOf(1, 2, 3)
        val matches = mutableListOf<Pair<Int, Int>>()
        // Try the eight rotations/reflections, translating each to put light 1 at its anchor.
        // Lights 2 and 3 select the orientation; apply it to the target.
        for (swap in listOf(false, true)) {
            for (sx in listOf(-1, 1)) {
                for (sy in listOf(-1, 1)) {
                    fun orient(point: Pair<Int, Int>): Pair<Int, Int> =
                        if (swap) sx * point.second to sy * point.first else sx * point.first to sy * point.second

                    val first = orient(position(1))
                    val reference = calibration[1] ?: throw IllegalArgumentException("Missing coordinates for calibration light 1")

                    fun aligned(id: Int): Pair<Int, Int> {
                        val point = orient(position(id))
                        return point.first + reference.first - first.first to point.second + reference.second - first.second
                    }

                    if (anchors.all { id ->
                            aligned(id) == (calibration[id] ?: throw IllegalArgumentException("Missing coordinates for calibration light $id"))
                        }) matches.add(aligned(targetLightId))
                }
            }
        }
        require(matches.size == 1) { "Expected one grid orientation matching the calibration, found ${matches.size}" }

        return matches.single()
    }

    // Breadth-first search gives shortest distances because each wire has length 1.
    private fun distances(graph: Map<Int, Set<Int>>, start: Int): Map<Int, Int> {
        val distance = mutableMapOf(start to 0)
        val queue = ArrayDeque<Int>()
        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in graph.getValue(current)) {
                if (next !in distance) {
                    distance[next] = distance.getValue(current) + 1
                    queue.add(next)
                }
            }
        }

        return distance
    }

    /**
     * Finds the light with the smallest maximum shortest-path distance to the
     * four corners, which identifies the center of the grid.
     *
     *   A---o---B      In this 3x3 grid, the center C is 2 steps from
     *   |   |   |      each corner: max(distance(A, C), ..., distance(E, C)) = 2.
     *   o---C---o      Every other light is farther from at least one corner.
     *   |   |   |
     *   D---o---E
     */
    fun partOne(data: String): Int {
        val gridOfLights = buildGridOfLights(data)

        val corners = gridOfLights.filterValues { connectedLights -> connectedLights.size == 2 }.keys

        // Ensure that we have exactly four corner lights
        require(corners.size == 4) { "Expected four corner lights, found ${corners.size}" }

        // Calculate the shortest path distances from each corner light to all other lights in the grid
        val distancesFromCorners = corners.map { corner ->
            findShortestPath(
                startPoint = corner, // Start from the corner light
                endFunction = { false }, // We want to calculate distances to all lights, so we don't have a specific end point
                neighbours = { gridOfLights[it].orEmpty() }, // Get the connected lights for the current light
                cost = { _, _ -> 1 }, // Each connection has a uniform cost of 1
            ).let { search -> gridOfLights.keys.associateWith(search::getScore) }
        }

        // Find the light that has the minimum of the maximum distances from all corners
        return gridOfLights.keys.minByOrNull { lightId ->
            // For each light, find the maximum distance from all corners and then take the minimum of those maximum distances
            distancesFromCorners.maxOf { distances -> distances.getValue(lightId) }
        } ?: throw IllegalArgumentException("No lights found")
    }

    // Build a graph representation of the lights and their connections from the input data
    private fun buildGridOfLights(data: String): MutableMap<Int, MutableSet<Int>> {
        val connections = mutableMapOf<Int, MutableSet<Int>>()

        data.lineSequence()
            .filter { line -> line.isNotBlank() }
            .forEach { line ->
                // Each line is expected to be in the format "lightId-connectedLightId1,connectedLightId2,..."
                val (lightId, connectedLights) = line.split("-", limit = 2)
                    .takeIf { it.size == 2 }
                    ?.let { it[0].toInt() to it[1] }
                    ?: throw IllegalArgumentException("Invalid instruction: $line")

                // Split the connected lights by comma and add the connections in both directions
                connectedLights.split(",").forEach { connectedLight ->
                    val connectedLightId = connectedLight.toInt()
                    connections.getOrPut(lightId) { mutableSetOf() }.add(connectedLightId)
                    connections.getOrPut(connectedLightId) { mutableSetOf() }.add(lightId)
                }
            }

        return connections
    }

    /**
     * Reconstructs coordinates from distances to the corners, then aligns the
     * grid with the three calibrated lights to find the target coordinate.
     *
     *               y=20   y=21   y=22
     * x=10            4 ─── 9 ─── 2
     *                 │     │     │
     * x=11            1 ─── 6 ─── 5
     *                 │     │     │
     * x=12            3 ─── 8 ─── 7
     *
     */
    fun partTwo(
        data: String,
        targetLightId: Int = 2026,
        calibration: Map<Int, Pair<Int, Int>> = mapOf(
            1 to (47 to 30),
            2 to (29 to 59),
            3 to (56 to 35),
        ),
    ): Pair<Int, Int> {
        val gridOfLights = buildGridOfLights(data)

        val corners = gridOfLights.filterValues { it.size == 2 }.keys.toList()

        // Ensure that we have exactly four corner lights
        require(corners.size == 4) { "Expected four corner lights, found ${corners.size}" }

        // Ensure that the calibration lights are present in the grid
        val calibrationIds = listOf(1, 2, 3)
        val calibrationPoints = calibrationIds.associateWith { lightId ->
            calibration[lightId] ?: throw IllegalArgumentException("Missing coordinates for calibration light $lightId")
        }

        require(targetLightId in gridOfLights) { "Target light $targetLightId is not in the grid" }
        require(calibrationIds.all { it in gridOfLights }) { "A calibration light is not in the grid" }

        // Calculate the shortest path distances from a given light to all other lights
        fun distancesFrom(startLightId: Int): Map<Int, Int> =
            findShortestPath(
                startPoint = startLightId, // Start from the given light
                endFunction = { false }, // We want to calculate distances to all lights, so we don't have a specific end point
                neighbours = { gridOfLights[it].orEmpty() }, // Get the connected lights for the current light
                cost = { _, _ -> 1 }, // Each connection has a uniform cost of 1
            ).let { search -> gridOfLights.keys.associateWith(search::getScore) }

        // Use the first corner as the origin and calculate distances from it
        val origin = corners.first()
        val distancesFromOrigin = distancesFrom(origin)
        val oppositeCorner = corners
            .filter { it != origin }
            .maxBy { distancesFromOrigin.getValue(it) }
        val adjacentCorners = corners.filter { it != origin && it != oppositeCorner }
        val xCorner = adjacentCorners[0]
        val yCorner = adjacentCorners[1]
        val sideLength = distancesFromOrigin.getValue(xCorner)

        require(
            distancesFromOrigin.getValue(yCorner) == sideLength &&
                    distancesFromOrigin.getValue(oppositeCorner) == sideLength * 2
        ) {
            "The corner distances do not describe a square grid"
        }

        val distancesFromXCorner = distancesFrom(xCorner)
        val distancesFromYCorner = distancesFrom(yCorner)
        val gridCoordinates = gridOfLights.keys.associateWith { lightId ->
            val distanceFromOrigin = distancesFromOrigin.getValue(lightId)
            val xNumerator = distanceFromOrigin - distancesFromXCorner.getValue(lightId) + sideLength
            val yNumerator = distanceFromOrigin - distancesFromYCorner.getValue(lightId) + sideLength
            require(xNumerator % 2 == 0 && yNumerator % 2 == 0) {
                "Could not derive grid coordinates for light $lightId"
            }
            (xNumerator / 2) to (yNumerator / 2)
        }

        val orientationMatches = mutableListOf<(Pair<Int, Int>) -> Pair<Int, Int>>()
        for (swapAxes in listOf(false, true)) {
            for (xSign in listOf(-1, 1)) {
                for (ySign in listOf(-1, 1)) {
                    fun orient(point: Pair<Int, Int>): Pair<Int, Int> {
                        val (x, y) = point
                        return if (swapAxes) xSign * y to ySign * x
                        else xSign * x to ySign * y
                    }

                    val firstAnchor = calibrationIds.first()
                    val unshiftedAnchor = orient(gridCoordinates.getValue(firstAnchor))
                    val offset = calibrationPoints.getValue(firstAnchor).let { (x, y) ->
                        (x - unshiftedAnchor.first) to (y - unshiftedAnchor.second)
                    }

                    fun align(point: Pair<Int, Int>): Pair<Int, Int> {
                        val oriented = orient(point)
                        return (oriented.first + offset.first) to (oriented.second + offset.second)
                    }

                    if (calibrationIds.all { lightId ->
                            align(gridCoordinates.getValue(lightId)) == calibrationPoints.getValue(lightId)
                        }
                    ) {
                        orientationMatches += ::align
                    }
                }
            }
        }

        require(orientationMatches.size == 1) {
            "Expected one grid orientation matching the calibration, found ${orientationMatches.size}"
        }
        return orientationMatches.single()(gridCoordinates.getValue(targetLightId))
    }
}
