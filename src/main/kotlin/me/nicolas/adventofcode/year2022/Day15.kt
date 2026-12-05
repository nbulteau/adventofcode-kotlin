package me.nicolas.adventofcode.year2022

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.math.abs

fun main() {
    val data = readFileDirectlyAsText("/year2022/day15/data.txt")

    val inputs = data.split("\n")

    val day = Day15(2022, 15, "Beacon Exclusion Zone")
    prettyPrintPartOne { day.partOne(inputs) }
    prettyPrintPartTwo { day.partTwo(inputs) }
}

internal class Day15(year: Int, day: Int, title: String) : AdventOfCodeDay(year, day, title) {

    fun partOne(inputs: List<String>, y: Int = 2_000_000): Int {
        val row = mutableMapOf<Int, Char>()
        val sensors = build(inputs)

        sensors.forEach { (sensor, beacon) ->
            val distance = sensor.manhattanDistance(beacon).toInt()
            for (x in sensor.first - distance..sensor.first + distance) {
                if (sensor.manhattanDistance(Pair(x, y)) <= distance) {
                    row[x] = '#'
                }
            }
        }
        sensors.filter { (sensor, _) -> sensor.second == y }.forEach { (sensor, _) -> row[sensor.first] = 'S' }
        sensors.filter { (_, beacon) -> beacon.second == y }.forEach { (_, beacon) -> row[beacon.first] = 'B' }

        return row.count { it.value == '#' }
    }

    /**
     * sensor at 8,7
     * beacon at 2,10
     * distance = 9
     * x = 8 -> diff = 9 -> Range = ]-2, 16]
     *
     *        0123456789012345678
     *   07 .#########S#########........
     *   08 ..#################.........
     *   09 ...###############..........
     *   10 ....B############...........
     *
     */
    fun partTwo(inputs: List<String>, maxCoordinate: Int = 4_000_000): Long {
        val sensors = build(inputs)

        for (x in 0..maxCoordinate) {
            val ranges = mutableListOf<Pair<Long, Long>>()
            sensors.forEach { (sensor, beacon) ->
                val distance = sensor.manhattanDistance(beacon)
                val diff = distance - abs(x - sensor.first)
                if (diff >= 0) {
                    val start = maxOf(0L, sensor.second - diff)
                    val end = minOf(maxCoordinate.toLong(), sensor.second + diff)
                    if (start <= end) {
                        ranges.add(Pair(start, end))
                    }
                }
            }

            ranges.sortBy { it.first }

            var nextAvailableY = 0L
            for (range in ranges) {
                if (range.first > nextAvailableY) {
                    return x * 4_000_000L + nextAvailableY
                }
                nextAvailableY = maxOf(nextAvailableY, range.second + 1)
                if (nextAvailableY > maxCoordinate) {
                    break
                }
            }
            if (nextAvailableY <= maxCoordinate) {
                return x * 4_000_000L + nextAvailableY
            }
        }

        return 0L
    }

    private fun build(inputs: List<String>): List<Pair<Pair<Int, Int>, Pair<Int, Int>>> {
        val regex = Regex("Sensor at x=([-\\d]+), y=([-\\d]+): closest beacon is at x=([-\\d]+), y=([-\\d]+)")
        return inputs.map { line ->
            val (sx, sy, bx, by) = regex.matchEntire(line)!!.groupValues.drop(1).map { it.toInt() }
            Pair(Pair(sx, sy), Pair(bx, by))
        }
    }

    private fun Pair<Int, Int>.manhattanDistance(other: Pair<Int, Int>): Long =
        abs(this.first - other.first).toLong() + abs(this.second - other.second).toLong()
}
